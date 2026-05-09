package com.lotus.system.service.impl;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import javax.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.connection.stream.Consumer;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.connection.stream.ReadOffset;
import org.springframework.data.redis.connection.stream.RecordId;
import org.springframework.data.redis.connection.stream.StreamOffset;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

/**
 * 秒杀Redis操作封装服务
 * 
 * @author lotus
 */
@Service
public class SeckillRedisService {

    private static final Logger log = LoggerFactory.getLogger(SeckillRedisService.class);

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * Lua脚本执行器
     */
    private DefaultRedisScript<Long> seckillScript;

    /**
     * 库存Key前缀
     */
    public static final String STOCK_KEY_PREFIX = "seckill:stock:";

    /**
     * 已购买用户Set前缀
     */
    public static final String USER_KEY_PREFIX = "seckill:users:";

    /**
     * 秒杀消息队列Stream
     */
    public static final String SECKILL_STREAM_KEY = "seckill:stream";

    /**
     * 消费者组名称
     */
    public static final String CONSUMER_GROUP_NAME = "seckill_group";

    /**
     * 消费者名称（用于分布式环境区分）
     */
    public static final String CONSUMER_NAME = "consumer_" + UUID.randomUUID().toString().substring(0, 8);

    /**
     * 秒杀结果常量
     */
    public static final int SECKILL_SUCCESS = 0;
    public static final int SECKILL_STOCK_EMPTY = 1;
    public static final int SECKILL_DUPLICATE = 2;
    public static final int SECKILL_NOT_START = 3;
    public static final int SECKILL_ENDED = 4;
    public static final int SECKILL_ERROR = 5;

    /**
     * 初始化Lua脚本
     */
    @PostConstruct
    public void init() {
        seckillScript = new DefaultRedisScript<Long>();
        seckillScript.setResultType(Long.class);
        seckillScript.setScriptText(loadLuaScript("lua/seckill.lua"));
        log.info("秒杀Lua脚本加载完成");
    }

    /**
     * 加载Lua脚本文件
     * 
     * @param path 脚本路径
     * @return 脚本内容
     */
    private String loadLuaScript(String path) {
        try (InputStream is = new ClassPathResource(path).getInputStream()) {
            byte[] bytes = new byte[is.available()];
            is.read(bytes);
            return new String(bytes, StandardCharsets.UTF_8);
        } catch (IOException e) {
            log.error("加载Lua脚本失败: {}", path, e);
            throw new RuntimeException("加载Lua脚本失败", e);
        }
    }

    /**
     * 执行秒杀Lua脚本
     * 
     * @param voucherId 优惠券ID
     * @param userId 用户ID
     * @param currentTime 当前时间戳（毫秒）
     * @param beginTime 秒杀开始时间（毫秒）
     * @param endTime 秒杀结束时间（毫秒）
     * @param messageId 消息ID（用于幂等性）
     * @return 秒杀结果
     */
    public int executeSeckill(Long voucherId, Long userId, long currentTime, 
                              long beginTime, long endTime, String messageId) {
        try {
            String stockKey = STOCK_KEY_PREFIX + voucherId;
            String userKey = USER_KEY_PREFIX + voucherId;

            List<String> keys = new ArrayList<String>();
            keys.add(stockKey);
            keys.add(userKey);
            keys.add(SECKILL_STREAM_KEY);

            List<Object> args = new ArrayList<Object>();
            args.add(userId.toString());
            args.add(voucherId.toString());
            args.add(String.valueOf(currentTime));
            args.add(String.valueOf(beginTime));
            args.add(String.valueOf(endTime));
            args.add(messageId);

            Long result = redisTemplate.execute(seckillScript, keys, args);
            return result != null ? result.intValue() : SECKILL_ERROR;
        } catch (Exception e) {
            log.error("执行秒杀Lua脚本失败: voucherId={}, userId={}", voucherId, userId, e);
            return SECKILL_ERROR;
        }
    }

    /**
     * 初始化库存到Redis
     * 
     * @param voucherId 优惠券ID
     * @param stock 库存数量
     */
    public void initStock(Long voucherId, Long stock) {
        String key = STOCK_KEY_PREFIX + voucherId;
        redisTemplate.opsForValue().set(key, stock);
        log.info("初始化库存: voucherId={}, stock={}", voucherId, stock);
    }

    /**
     * 获取当前库存
     * 
     * @param voucherId 优惠券ID
     * @return 库存数量
     */
    public Long getStock(Long voucherId) {
        String key = STOCK_KEY_PREFIX + voucherId;
        Object result = redisTemplate.opsForValue().get(key);
        return result != null ? Long.parseLong(result.toString()) : 0L;
    }

    /**
     * 检查用户是否已购买
     * 
     * @param voucherId 优惠券ID
     * @param userId 用户ID
     * @return 是否已购买
     */
    public boolean hasPurchased(Long voucherId, Long userId) {
        String key = USER_KEY_PREFIX + voucherId;
        return Boolean.TRUE.equals(redisTemplate.opsForSet().isMember(key, userId.toString()));
    }

    /**
     * 添加已购买用户
     * 
     * @param voucherId 优惠券ID
     * @param userId 用户ID
     */
    public void addPurchasedUser(Long voucherId, Long userId) {
        String key = USER_KEY_PREFIX + voucherId;
        redisTemplate.opsForSet().add(key, userId.toString());
    }

    /**
     * 扣减库存（单独调用，用于最终一致性校验）
     * 
     * @param voucherId 优惠券ID
     * @return 扣减后的库存
     */
    public Long decreaseStock(Long voucherId) {
        String key = STOCK_KEY_PREFIX + voucherId;
        return redisTemplate.opsForValue().decrement(key);
    }

    /**
     * 创建消费者组（如果不存在）
     */
    public void createConsumerGroupIfNotExists() {
        try {
            redisTemplate.execute((RedisCallback<Object>) connection -> {
                try {
                    byte[] streamKey = SECKILL_STREAM_KEY.getBytes(StandardCharsets.UTF_8);
                    byte[] groupName = CONSUMER_GROUP_NAME.getBytes(StandardCharsets.UTF_8);
                    // Spring Data Redis 2.5.x 使用的 API - 从流的开头开始
                    connection.streamCommands().xGroupCreate(streamKey, CONSUMER_GROUP_NAME, ReadOffset.from("0-0"));
                    log.info("创建消费者组成功: {}", CONSUMER_GROUP_NAME);
                } catch (Exception e) {
                    if (!e.getMessage().contains("BUSYGROUP")) {
                        log.error("创建消费者组失败", e);
                    }
                }
                return null;
            });
        } catch (Exception e) {
            log.error("创建消费者组异常", e);
        }
    }

    /**
     * 读取消息队列中的消息
     * 
     * @param count 读取数量
     * @return 消息列表
     */
    public List<MapRecord<String, Object, Object>> readMessages(int count) {
        try {
            Consumer consumer = Consumer.from(CONSUMER_GROUP_NAME, CONSUMER_NAME);
            StreamOffset<String> offset = StreamOffset.create(SECKILL_STREAM_KEY, ReadOffset.lastConsumed());
            
            @SuppressWarnings("rawtypes")
            List records = redisTemplate.opsForStream().read(consumer, offset);
            if (records != null && !records.isEmpty()) {
                @SuppressWarnings("unchecked")
                List<MapRecord<String, Object, Object>> result = records;
                return result;
            }
            return new ArrayList<MapRecord<String, Object, Object>>();
        } catch (Exception e) {
            log.error("读取消息队列失败", e);
            return new ArrayList<MapRecord<String, Object, Object>>();
        }
    }

    /**
     * 确认消息已处理
     * 
     * @param messageId 消息ID
     */
    public void acknowledgeMessage(String messageId) {
        try {
            redisTemplate.opsForStream().acknowledge(SECKILL_STREAM_KEY, CONSUMER_GROUP_NAME, messageId);
            log.debug("确认消息: {}", messageId);
        } catch (Exception e) {
            log.error("确认消息失败: {}", messageId, e);
        }
    }

    /**
     * 获取待处理的消息（用于故障恢复）
     * 
     * @param count 读取数量
     * @return 待处理消息列表
     */
    public List<MapRecord<String, Object, Object>> getPendingMessages(int count) {
        try {
            Consumer consumer = Consumer.from(CONSUMER_GROUP_NAME, CONSUMER_NAME);
            StreamOffset<String> offset = StreamOffset.create(SECKILL_STREAM_KEY, ReadOffset.lastConsumed());
            
            @SuppressWarnings("rawtypes")
            List records = redisTemplate.opsForStream().read(consumer, offset);
            if (records != null && !records.isEmpty()) {
                @SuppressWarnings("unchecked")
                List<MapRecord<String, Object, Object>> result = records;
                return result;
            }
            return new ArrayList<MapRecord<String, Object, Object>>();
        } catch (Exception e) {
            log.error("获取待处理消息失败", e);
            return new ArrayList<MapRecord<String, Object, Object>>();
        }
    }

    /**
     * 发送消息到Stream
     * 
     * @param voucherId 优惠券ID
     * @param userId 用户ID
     * @param messageId 消息ID
     * @return 消息ID
     */
    public String sendMessage(Long voucherId, Long userId, String messageId) {
        try {
            String data = String.format(
                    "{\"userId\":\"%s\",\"voucherId\":\"%s\",\"messageId\":\"%s\",\"timestamp\":%d}",
                    userId, voucherId, messageId, System.currentTimeMillis()
            );
            Map<String, Object> map = new HashMap<String, Object>();
            map.put("data", data);
            RecordId recordId = redisTemplate.opsForStream().add(SECKILL_STREAM_KEY, map);
            return recordId != null ? recordId.getValue() : null;
        } catch (Exception e) {
            log.error("发送消息失败: voucherId={}, userId={}", voucherId, userId, e);
            return null;
        }
    }

    /**
     * 删除库存缓存
     * 
     * @param voucherId 优惠券ID
     */
    public void deleteStock(Long voucherId) {
        String key = STOCK_KEY_PREFIX + voucherId;
        redisTemplate.delete(key);
    }

    /**
     * 删除用户购买记录
     * 
     * @param voucherId 优惠券ID
     */
    public void deleteUserSet(Long voucherId) {
        String key = USER_KEY_PREFIX + voucherId;
        redisTemplate.delete(key);
    }

    /**
     * 设置库存过期时间（秒杀结束后清理）
     * 
     * @param voucherId 优惠券ID
     * @param seconds 过期时间（秒）
     */
    public void expireStock(Long voucherId, long seconds) {
        String key = STOCK_KEY_PREFIX + voucherId;
        redisTemplate.expire(key, seconds, TimeUnit.SECONDS);
    }
}
