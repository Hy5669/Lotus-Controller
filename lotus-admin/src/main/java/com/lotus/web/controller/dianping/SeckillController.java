package com.lotus.web.controller.dianping;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import javax.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.lotus.common.core.domain.AjaxResult;
import com.lotus.common.utils.SecurityUtils;
import com.lotus.system.domain.SeckillVoucher;
import com.lotus.system.service.ISeckillService;
import com.lotus.system.service.ISeckillVoucherService;
import com.lotus.system.service.impl.SeckillRedisService;

/**
 * 秒杀控制器
 * 
 * @author lotus
 */
@RestController
@RequestMapping("/dianping/seckill")
public class SeckillController {

    private static final Logger log = LoggerFactory.getLogger(SeckillController.class);

    @Autowired
    private ISeckillService seckillService;

    @Autowired
    private ISeckillVoucherService seckillVoucherService;

    @Autowired
    private SeckillRedisService seckillRedisService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 限流计数器Key前缀
     */
    private static final String RATE_LIMIT_KEY_PREFIX = "seckill:rate_limit:";

    /**
     * 限流时间窗口（秒）
     */
    @Value("${seckill.rate-limit.window-seconds:60}")
    private int rateLimitWindow;

    /**
     * 限流阈值（每秒最大请求数）
     */
    @Value("${seckill.rate-limit.max-requests:10}")
    private int rateLimitMaxRequests;

    /**
     * 全局限流Key
     */
    private static final String GLOBAL_RATE_LIMIT_KEY = "seckill:global_rate_limit";

    /**
     * 全局限流阈值
     */
    @Value("${seckill.rate-limit.global-max-requests:1000}")
    private int globalRateLimitMaxRequests;

    /**
     * 系统是否降级
     */
    private volatile boolean degraded = false;

    /**
     * 降级阈值（队列中待处理消息数）
     */
    @Value("${seckill.degrade.queue-threshold:10000}")
    private int degradeQueueThreshold;

    /**
     * 定时检查降级状态
     */
    @PostConstruct
    public void init() {
        // 启动定时任务检查队列长度
        new Thread(() -> {
            while (true) {
                try {
                    // 获取队列长度
                    Long queueSize = redisTemplate.opsForStream().size(SeckillRedisService.SECKILL_STREAM_KEY);
                    if (queueSize != null && queueSize > degradeQueueThreshold) {
                        degraded = true;
                        log.warn("系统进入降级状态，队列长度: {}", queueSize);
                    } else {
                        degraded = false;
                    }
                    TimeUnit.SECONDS.sleep(5);
                } catch (Exception e) {
                    log.error("检查降级状态异常", e);
                }
            }
        }, "seckill-degrade-checker").start();
    }

    /**
     * 执行秒杀
     * 
     * @param voucherId 优惠券ID
     * @return 秒杀结果
     */
    @PostMapping("/{voucherId}")
    public AjaxResult seckill(@PathVariable Long voucherId) {
        // 获取当前用户ID（这里简化处理，实际应从登录上下文获取）
        final Long userId = getCurrentUserId();

        // 参数校验
        if (voucherId == null || userId == null) {
            return AjaxResult.error("参数无效");
        }

        // 1. 检查系统降级状态（使用局部变量避免volatile竞态）
        boolean isDegraded = this.degraded;
        if (isDegraded) {
            return AjaxResult.warn("系统繁忙，请稍后重试");
        }

        // 2. 全局限流检查
        if (!checkGlobalRateLimit()) {
            return AjaxResult.warn("系统繁忙，请稍后重试");
        }

        // 3. 用户级别限流检查
        if (!checkUserRateLimit(userId)) {
            return AjaxResult.warn("您的请求过于频繁，请稍后重试");
        }

        // 4. 执行秒杀
        ISeckillService.SeckillResult seckillResult = seckillService.seckill(voucherId, userId);
        int result = seckillResult.getResultCode();
        String message = seckillService.getResultMessage(result);
        String taskId = seckillResult.getMessageId();

        // 5. 返回结果
        if (result == SeckillRedisService.SECKILL_SUCCESS) {
            Map<String, Object> data = new HashMap<>();
            data.put("message", message);
            data.put("taskId", taskId);
            data.put("tip", "您可以通过 /dianping/seckill/task/{taskId} 查询订单状态");
            return AjaxResult.success(data);
        } else {
            return AjaxResult.error(message);
        }
    }

    /**
     * 获取秒杀状态
     * 
     * @param voucherId 优惠券ID
     * @return 秒杀状态信息
     */
    @GetMapping("/{voucherId}/status")
    public AjaxResult getStatus(@PathVariable Long voucherId) {
        // 获取秒杀信息
        SeckillVoucher seckillVoucher = seckillVoucherService.selectSeckillVoucherByVoucherId(voucherId);
        if (seckillVoucher == null) {
            return AjaxResult.error("秒杀活动不存在");
        }

        // 获取Redis库存
        Long redisStock = seckillRedisService.getStock(voucherId);

        // 判断秒杀状态
        long currentTime = System.currentTimeMillis();
        long beginTime = seckillVoucher.getBeginTime().getTime();
        long endTime = seckillVoucher.getEndTime().getTime();

        String status;
        if (currentTime < beginTime) {
            status = "未开始";
        } else if (currentTime > endTime) {
            status = "已结束";
        } else {
            status = "进行中";
        }

        Map<String, Object> data = new HashMap<>();
        data.put("voucherId", voucherId);
        data.put("status", status);
        data.put("stock", redisStock);
        data.put("beginTime", seckillVoucher.getBeginTime());
        data.put("endTime", seckillVoucher.getEndTime());
        return AjaxResult.success(data);
    }

    /**
     * 初始化秒杀库存（管理员接口）
     * 
     * @param voucherId 优惠券ID
     * @return 操作结果
     */
    @PostMapping("/{voucherId}/init")
    public AjaxResult initStock(@PathVariable Long voucherId) {
        SeckillVoucher seckillVoucher = seckillVoucherService.selectSeckillVoucherByVoucherId(voucherId);
        if (seckillVoucher == null) {
            return AjaxResult.error("秒杀活动不存在");
        }

        seckillService.initSeckillStock(voucherId, seckillVoucher.getStock());
        return AjaxResult.success("库存初始化成功");
    }

    /**
     * 查询任务状态
     * 
     * @param taskId 任务ID（消息ID）
     * @return 任务状态
     */
    @GetMapping("/task/{taskId}")
    public AjaxResult getTaskStatus(@PathVariable String taskId) {
        String taskKey = "seckill:task:" + taskId;
        
        // 获取任务状态
        Map<Object, Object> statusMap = redisTemplate.opsForHash().entries(taskKey);
        
        if (statusMap == null || statusMap.isEmpty()) {
            return AjaxResult.error("任务不存在或已过期");
        }

        Map<String, Object> data = new HashMap<>();
        data.put("taskId", taskId);
        data.put("status", statusMap.get("status"));
        data.put("timestamp", statusMap.get("timestamp"));
        data.put("error", statusMap.get("error"));
        return AjaxResult.success(data);
    }

    /**
     * 检查用户级别限流
     * 
     * @param userId 用户ID
     * @return 是否通过限流检查
     */
    private boolean checkUserRateLimit(Long userId) {
        String key = RATE_LIMIT_KEY_PREFIX + userId;
        return checkRateLimit(key, rateLimitMaxRequests, rateLimitWindow);
    }

    /**
     * 检查全局限流
     * 
     * @return 是否通过限流检查
     */
    private boolean checkGlobalRateLimit() {
        return checkRateLimit(GLOBAL_RATE_LIMIT_KEY, globalRateLimitMaxRequests, 1);
    }

    /**
     * 通用限流检查
     * 
     * @param key 限流Key
     * @param maxRequests 最大请求数
     * @param windowSeconds 时间窗口（秒）
     * @return 是否通过限流检查
     */
    private boolean checkRateLimit(String key, int maxRequests, int windowSeconds) {
        try {
            Long count = redisTemplate.opsForValue().increment(key);
            if (count == 1) {
                // 首次设置过期时间
                redisTemplate.expire(key, windowSeconds, TimeUnit.SECONDS);
            }
            return count <= maxRequests;
        } catch (Exception e) {
            log.error("限流检查异常: {}", key, e);
            // Redis异常时放行，避免影响业务
            return true;
        }
    }

    /**
     * 获取当前用户ID
     * 
     * @return 用户ID
     */
    private Long getCurrentUserId() {
        try {
            return SecurityUtils.getUserId();
        } catch (Exception e) {
            log.warn("获取当前用户ID失败，使用默认用户ID", e);
            // 如果获取失败，返回默认用户ID（用于测试）
            return 1L;
        }
    }
}
