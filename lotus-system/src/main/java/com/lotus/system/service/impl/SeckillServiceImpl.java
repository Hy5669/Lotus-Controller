package com.lotus.system.service.impl;

import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.lotus.system.domain.SeckillVoucher;
import com.lotus.system.domain.VoucherOrder;
import com.lotus.system.mapper.SeckillVoucherMapper;
import com.lotus.system.mapper.VoucherOrderMapper;
import com.lotus.system.service.ISeckillService;

/**
 * 秒杀服务实现类
 * 
 * @author lotus
 */
@Service
public class SeckillServiceImpl implements ISeckillService {

    private static final Logger log = LoggerFactory.getLogger(SeckillServiceImpl.class);

    @Autowired
    private SeckillRedisService seckillRedisService;

    @Autowired
    private RedissonClient redissonClient;

    @Autowired
    private SeckillVoucherMapper seckillVoucherMapper;

    @Autowired
    private VoucherOrderMapper voucherOrderMapper;

    /**
     * 分布式锁前缀
     */
    private static final String LOCK_PREFIX = "seckill:lock:";

    /**
     * 锁超时时间（秒）
     */
    private static final long LOCK_TIMEOUT = 30;

    /**
     * 锁等待时间（秒）
     */
    private static final long LOCK_WAIT_TIME = 5;

    /**
     * 执行秒杀
     * 
     * @param voucherId 优惠券ID
     * @param userId 用户ID
     * @return 秒杀结果对象
     */
    @Override
    public ISeckillService.SeckillResult seckill(Long voucherId, Long userId) {
        // 参数校验
        if (voucherId == null || userId == null) {
            log.warn("秒杀参数无效: voucherId={}, userId={}", voucherId, userId);
            return new ISeckillService.SeckillResult(SeckillRedisService.SECKILL_ERROR, null);
        }

        // 从数据库获取秒杀信息
        SeckillVoucher seckillVoucher = seckillVoucherMapper.selectSeckillVoucherByVoucherId(voucherId);
        if (seckillVoucher == null) {
            log.warn("秒杀优惠券不存在: voucherId={}", voucherId);
            return new ISeckillService.SeckillResult(SeckillRedisService.SECKILL_ERROR, null);
        }

        // 生成消息ID（用于幂等性和任务追踪）
        String messageId = UUID.randomUUID().toString();

        // 获取当前时间和秒杀时间范围
        long currentTime = System.currentTimeMillis();
        long beginTime = seckillVoucher.getBeginTime().getTime();
        long endTime = seckillVoucher.getEndTime().getTime();

        // 执行Lua脚本
        int result = seckillRedisService.executeSeckill(
                voucherId, userId, currentTime, beginTime, endTime, messageId);

        log.info("秒杀执行结果: voucherId={}, userId={}, result={}, messageId={}", voucherId, userId, result, messageId);

        return new ISeckillService.SeckillResult(result, messageId);
    }

    /**
     * 创建订单（异步处理）
     * 
     * @param voucherId 优惠券ID
     * @param userId 用户ID
     * @param messageId 消息ID（用于幂等性）
     * @return 订单对象
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public VoucherOrder createOrder(Long voucherId, Long userId, String messageId) {
        // 参数校验（防御性检查）
        if (voucherId == null || userId == null) {
            log.warn("参数无效: voucherId={}, userId={}", voucherId, userId);
            return null;
        }

        // 生成锁Key（使用final确保异步线程中值不变）
        final String lockKey = LOCK_PREFIX + voucherId + ":" + userId;
        final RLock lock = redissonClient.getLock(lockKey);
        boolean lockAcquired = false;

        try {
            // 尝试获取锁
            lockAcquired = lock.tryLock(LOCK_WAIT_TIME, LOCK_TIMEOUT, TimeUnit.SECONDS);
            if (!lockAcquired) {
                log.warn("获取分布式锁失败，可能正在处理中: voucherId={}, userId={}", voucherId, userId);
                return null;
            }

            // 幂等性校验：检查订单是否已存在
            if (checkOrderExists(voucherId, userId)) {
                log.info("订单已存在（幂等性校验）: voucherId={}, userId={}", voucherId, userId);
                return null;
            }

            // 获取数据库库存进行最终校验
            SeckillVoucher seckillVoucher = seckillVoucherMapper.selectSeckillVoucherByVoucherId(voucherId);
            if (seckillVoucher == null) {
                log.warn("秒杀优惠券不存在: voucherId={}", voucherId);
                return null;
            }
            if (seckillVoucher.getStock() == null || seckillVoucher.getStock() <= 0) {
                log.warn("数据库库存不足: voucherId={}, stock={}", voucherId, seckillVoucher.getStock());
                return null;
            }

            // 创建订单
            VoucherOrder order = new VoucherOrder();
            order.setUserId(userId);
            order.setVoucherId(voucherId);
            order.setPayType(1); // 1=在线支付
            order.setStatus(1);  // 1=待支付

            // 插入订单
            voucherOrderMapper.insertVoucherOrder(order);
            log.info("创建订单成功: orderId={}, voucherId={}, userId={}", 
                    order.getOrderId(), voucherId, userId);

            // 扣减数据库库存
            int updateCount = seckillVoucherMapper.decreaseStock(voucherId);
            if (updateCount == 0) {
                log.warn("数据库库存扣减失败，可能已被其他事务处理: voucherId={}", voucherId);
                throw new RuntimeException("库存扣减失败");
            }
            log.info("数据库库存扣减成功: voucherId={}", voucherId);

            return order;

        } catch (InterruptedException e) {
            log.error("获取分布式锁被中断: voucherId={}, userId={}", voucherId, userId, e);
            Thread.currentThread().interrupt();
            return null;
        } catch (Exception e) {
            log.error("创建订单失败: voucherId={}, userId={}", voucherId, userId, e);
            throw e;
        } finally {
            // 释放锁 - 仅在成功获取锁的情况下释放
            if (lockAcquired && lock.isLocked() && lock.isHeldByCurrentThread()) {
                try {
                    lock.unlock();
                    log.debug("释放分布式锁: {}", lockKey);
                } catch (Exception e) {
                    log.error("释放分布式锁异常: {}", lockKey, e);
                }
            }
        }
    }

    /**
     * 初始化秒杀库存到Redis
     * 
     * @param voucherId 优惠券ID
     * @param stock 库存数量
     */
    @Override
    public void initSeckillStock(Long voucherId, Long stock) {
        // 清除旧数据
        seckillRedisService.deleteStock(voucherId);
        seckillRedisService.deleteUserSet(voucherId);

        // 设置库存
        seckillRedisService.initStock(voucherId, stock);

        // 创建消费者组
        seckillRedisService.createConsumerGroupIfNotExists();

        log.info("秒杀库存初始化完成: voucherId={}, stock={}", voucherId, stock);
    }

    /**
     * 获取秒杀结果描述
     * 
     * @param resultCode 结果码
     * @return 结果描述
     */
    @Override
    public String getResultMessage(int resultCode) {
        switch (resultCode) {
            case SeckillRedisService.SECKILL_SUCCESS:
                return "秒杀成功";
            case SeckillRedisService.SECKILL_STOCK_EMPTY:
                return "库存不足";
            case SeckillRedisService.SECKILL_DUPLICATE:
                return "您已购买过该优惠券";
            case SeckillRedisService.SECKILL_NOT_START:
                return "秒杀未开始";
            case SeckillRedisService.SECKILL_ENDED:
                return "秒杀已结束";
            case SeckillRedisService.SECKILL_ERROR:
            default:
                return "系统错误，请稍后重试";
        }
    }

    /**
     * 检查订单是否已存在（幂等性校验）
     * 
     * @param voucherId 优惠券ID
     * @param userId 用户ID
     * @return 是否已存在订单
     */
    @Override
    public boolean checkOrderExists(Long voucherId, Long userId) {
        return voucherOrderMapper.countByUserIdAndVoucherId(userId, voucherId) > 0;
    }
}
