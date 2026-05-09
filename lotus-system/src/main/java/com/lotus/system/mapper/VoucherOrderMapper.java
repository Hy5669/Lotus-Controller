package com.lotus.system.mapper;

import com.lotus.system.domain.VoucherOrder;
import org.apache.ibatis.annotations.Param;

public interface VoucherOrderMapper
{
    int insertVoucherOrder(VoucherOrder order);

    int countByUserIdAndVoucherId(@Param("userId") Long userId, @Param("voucherId") Long voucherId);

    /**
     * 统计指定时间范围内订单数量
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 订单数量
     */
    long countOrders(@Param("startTime") String startTime, @Param("endTime") String endTime);

    /**
     * 统计指定时间范围内已支付订单数量
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 订单数量
     */
    long countPaidOrders(@Param("startTime") String startTime, @Param("endTime") String endTime);

    /**
     * 统计指定时间范围内订单总金额
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 总金额
     */
    double sumOrderAmount(@Param("startTime") String startTime, @Param("endTime") String endTime);

    /**
     * 获取订单高峰时段
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 高峰时段（如 "12:00-14:00"）
     */
    String getPeakHour(@Param("startTime") String startTime, @Param("endTime") String endTime);
}
