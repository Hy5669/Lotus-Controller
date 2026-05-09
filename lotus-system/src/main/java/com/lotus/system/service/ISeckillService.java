package com.lotus.system.service;

import com.lotus.system.domain.VoucherOrder;

/**
 * 秒杀服务接口
 * 
 * @author lotus
 */
public interface ISeckillService {

    /**
     * 执行秒杀
     * 
     * @param voucherId 优惠券ID
     * @param userId 用户ID
     * @return 秒杀结果对象（包含结果码和消息ID）
     */
    SeckillResult seckill(Long voucherId, Long userId);

    /**
     * 秒杀结果封装类
     */
    class SeckillResult {
        private int resultCode;
        private String messageId;

        public SeckillResult(int resultCode, String messageId) {
            this.resultCode = resultCode;
            this.messageId = messageId;
        }

        public int getResultCode() {
            return resultCode;
        }

        public String getMessageId() {
            return messageId;
        }
    }

    /**
     * 创建订单
     * 
     * @param voucherId 优惠券ID
     * @param userId 用户ID
     * @param messageId 消息ID（用于幂等性）
     * @return 订单对象
     */
    VoucherOrder createOrder(Long voucherId, Long userId, String messageId);

    /**
     * 初始化秒杀库存
     * 
     * @param voucherId 优惠券ID
     * @param stock 库存数量
     */
    void initSeckillStock(Long voucherId, Long stock);

    /**
     * 获取秒杀结果描述
     * 
     * @param resultCode 结果码
     * @return 结果描述
     */
    String getResultMessage(int resultCode);

    /**
     * 检查订单是否已存在（幂等性校验）
     * 
     * @param voucherId 优惠券ID
     * @param userId 用户ID
     * @return 是否已存在订单
     */
    boolean checkOrderExists(Long voucherId, Long userId);
}
