package com.lotus.system.service.impl;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.stereotype.Component;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.lotus.system.service.ISeckillService;

/**
 * 秒杀消息消费者
 * 
 * @author lotus
 */
@Component
public class SeckillMessageConsumer {

    private static final Logger log = LoggerFactory.getLogger(SeckillMessageConsumer.class);

    @Autowired
    private SeckillRedisService seckillRedisService;

    @Autowired
    private ISeckillService seckillService;

    @Autowired
    private org.springframework.data.redis.core.RedisTemplate<String, Object> redisTemplate;

    /**
     * 消费线程池
     */
    private ExecutorService executorService;

    /**
     * 消费者运行标志
     */
    private volatile boolean running = true;

    /**
     * 每次读取消息数量
     */
    @Value("${seckill.consumer.batch-size:10}")
    private int batchSize;

    /**
     * 消费间隔时间（毫秒）
     */
    @Value("${seckill.consumer.poll-interval:100}")
    private int pollInterval;

    /**
     * 最大重试次数
     */
    @Value("${seckill.consumer.max-retry:3}")
    private int maxRetry;

    /**
     * 已处理消息Set的Key前缀
     */
    private static final String PROCESSED_MESSAGES_KEY = "seckill:processed_messages";

    /**
     * 任务状态Key前缀
     */
    private static final String TASK_STATUS_KEY_PREFIX = "seckill:task:";

    /**
     * 初始化消费者
     */
    @PostConstruct
    public void init() {
        // 创建消费者组（如果不存在）
        seckillRedisService.createConsumerGroupIfNotExists();

        // 创建固定大小的线程池
        executorService = Executors.newFixedThreadPool(
                Runtime.getRuntime().availableProcessors(),
                r -> {
                    Thread thread = new Thread(r, "seckill-consumer");
                    thread.setDaemon(true);
                    return thread;
                }
        );

        // 启动消费线程
        executorService.submit(this::consumeMessages);

        // 启动定时任务处理待确认消息（故障恢复）
        executorService.submit(this::processPendingMessages);

        log.info("秒杀消息消费者启动成功");
    }

    /**
     * 消费消息主循环
     */
    private void consumeMessages() {
        while (running) {
            try {
                // 从Stream读取消息
                List<MapRecord<String, Object, Object>> messages = 
                        seckillRedisService.readMessages(batchSize);

                if (messages != null && !messages.isEmpty()) {
                    log.debug("读取到 {} 条消息", messages.size());

                    for (MapRecord<String, Object, Object> message : messages) {
                        processMessage(message);
                    }
                } else {
                    // 没有消息时短暂休眠
                    TimeUnit.MILLISECONDS.sleep(pollInterval);
                }
            } catch (InterruptedException e) {
                log.warn("消费线程被中断");
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                log.error("消息消费异常", e);
                // 异常时休眠更长时间，避免CPU空转
                try {
                    TimeUnit.MILLISECONDS.sleep(1000);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }

    /**
     * 处理单条消息
     * 
     * @param message 消息记录
     */
    private void processMessage(MapRecord<String, Object, Object> message) {
        String messageId = message.getId().toString();
        Map<Object, Object> value = message.getValue();
        
        // 幂等性检查：使用Redis持久化存储已处理消息ID
        Boolean isProcessed = redisTemplate.opsForSet().isMember(PROCESSED_MESSAGES_KEY, messageId);
        if (Boolean.TRUE.equals(isProcessed)) {
            log.debug("消息已处理过，跳过: {}", messageId);
            seckillRedisService.acknowledgeMessage(messageId);
            return;
        }

        try {
            // 解析消息内容
            String dataStr = String.valueOf(value.get("data"));
            if (dataStr == null || dataStr.isEmpty()) {
                log.warn("消息内容为空: {}", messageId);
                seckillRedisService.acknowledgeMessage(messageId);
                return;
            }

            JSONObject data = JSON.parseObject(dataStr);
            final Long userId = data.getLong("userId");
            final Long voucherId = data.getLong("voucherId");
            final String msgId = data.getString("messageId");

            // 生成任务状态Key（使用final变量避免线程上下文问题）
            final String taskStatusKey = TASK_STATUS_KEY_PREFIX + msgId;

            log.info("开始处理秒杀消息: messageId={}, userId={}, voucherId={}", 
                    messageId, userId, voucherId);

            // 更新任务状态为处理中
            updateTaskStatus(taskStatusKey, "PROCESSING", null);

            // 执行订单创建
            int retryCount = 0;
            boolean success = false;
            String errorMsg = null;
            
            while (retryCount < maxRetry && !success) {
                try {
                    seckillService.createOrder(voucherId, userId, msgId);
                    success = true;
                } catch (Exception e) {
                    retryCount++;
                    errorMsg = e.getMessage();
                    log.warn("创建订单失败，重试次数: {}/{}, voucherId={}, userId={}, error={}", 
                            retryCount, maxRetry, voucherId, userId, errorMsg);
                    
                    if (retryCount < maxRetry) {
                        // 更新任务状态为重试中
                        updateTaskStatus(taskStatusKey, "RETRYING", 
                                String.format("重试中: %d/%d", retryCount, maxRetry));
                        
                        // 指数退避等待
                        try {
                            TimeUnit.MILLISECONDS.sleep((long) Math.pow(2, retryCount) * 100);
                        } catch (InterruptedException ie) {
                            Thread.currentThread().interrupt();
                            break;
                        }
                    }
                }
            }

            if (success) {
                // 标记消息已处理（持久化到Redis）
                redisTemplate.opsForSet().add(PROCESSED_MESSAGES_KEY, messageId);
                // 设置过期时间（秒杀结束后清理）
                redisTemplate.expire(PROCESSED_MESSAGES_KEY, 24, TimeUnit.HOURS);
                
                // 更新任务状态为成功
                updateTaskStatus(taskStatusKey, "SUCCESS", null);
                
                // 确认消息
                seckillRedisService.acknowledgeMessage(messageId);
                log.info("消息处理成功: {}", messageId);
            } else {
                // 更新任务状态为失败
                updateTaskStatus(taskStatusKey, "FAILED", errorMsg);
                log.error("消息处理失败，已达到最大重试次数: {}, error={}", messageId, errorMsg);
                // 消息会留在pending列表中，由processPendingMessages处理
            }

        } catch (Exception e) {
            log.error("处理消息异常: {}", messageId, e);
            // 不确认消息，让它留在队列中等待重试
        }
    }

    /**
     * 更新任务状态到Redis
     * 
     * @param taskKey 任务Key
     * @param status 状态
     * @param errorMsg 错误信息
     */
    private void updateTaskStatus(String taskKey, String status, String errorMsg) {
        try {
            java.util.Map<String, Object> statusMap = new java.util.HashMap<>();
            statusMap.put("status", status);
            statusMap.put("timestamp", System.currentTimeMillis());
            if (errorMsg != null) {
                statusMap.put("error", errorMsg);
            }
            redisTemplate.opsForHash().putAll(taskKey, statusMap);
            // 设置任务状态过期时间（24小时）
            redisTemplate.expire(taskKey, 24, TimeUnit.HOURS);
        } catch (Exception e) {
            log.error("更新任务状态失败: {}", taskKey, e);
        }
    }

    /**
     * 处理待确认消息（故障恢复）
     * 定期检查pending列表中的消息并重新处理
     */
    private void processPendingMessages() {
        while (running) {
            try {
                // 每分钟检查一次pending消息
                TimeUnit.MINUTES.sleep(1);

                List<MapRecord<String, Object, Object>> pendingMessages = 
                        seckillRedisService.getPendingMessages(batchSize);

                if (pendingMessages != null && !pendingMessages.isEmpty()) {
                    log.info("发现 {} 条待处理消息", pendingMessages.size());

                    for (MapRecord<String, Object, Object> message : pendingMessages) {
                        // 检查消息是否已经处理过
                        String messageId = message.getId().toString();
                        Boolean isProcessed = redisTemplate.opsForSet().isMember(PROCESSED_MESSAGES_KEY, messageId);
                        if (!Boolean.TRUE.equals(isProcessed)) {
                            processMessage(message);
                        }
                    }
                }
            } catch (InterruptedException e) {
                log.warn("待处理消息检查线程被中断");
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                log.error("检查待处理消息异常", e);
            }
        }
    }

    /**
     * 销毁资源
     */
    @PreDestroy
    public void destroy() {
        running = false;
        
        if (executorService != null) {
            executorService.shutdown();
            try {
                if (!executorService.awaitTermination(30, TimeUnit.SECONDS)) {
                    executorService.shutdownNow();
                }
            } catch (InterruptedException e) {
                executorService.shutdownNow();
            }
        }
        
        log.info("秒杀消息消费者已停止");
    }
}
