package com.lotus.system.service;

import java.util.List;
import com.lotus.common.core.domain.AjaxResult;
import com.lotus.system.domain.Voucher;

/**
 * 优惠券Service接口
 * 
 * @author hy
 * @date 2026-03-27
 */
public interface IVoucherService
{
    /**
     * 查询优惠券
     * 
     * @param voucherId 优惠券主键
     * @return 优惠券
     */
    public Voucher selectVoucherByVoucherId(Long voucherId);

    /**
     * 查询优惠券列表
     * 
     * @param voucher 优惠券
     * @return 优惠券集合
     */
    public List<Voucher> selectVoucherList(Voucher voucher);

    /**
     * 新增优惠券
     * 
     * @param voucher 优惠券
     * @return 结果
     */
    public int insertVoucher(Voucher voucher);

    /**
     * 修改优惠券
     * 
     * @param voucher 优惠券
     * @return 结果
     */
    public int updateVoucher(Voucher voucher);

    /**
     * 批量删除优惠券
     * 
     * @param voucherIds 需要删除的优惠券主键集合
     * @return 结果
     */
    public int deleteVoucherByVoucherIds(Long[] voucherIds);

    /**
     * 删除优惠券信息
     * 
     * @param voucherId 优惠券主键
     * @return 结果
     */
    public int deleteVoucherByVoucherId(Long voucherId);

    /**
     * 新增秒杀券（写入 voucher + seckill_voucher）
     *
     * @param voucher 优惠券及秒杀扩展信息
     * @return 结果
     */
    public int addSeckillVoucher(Voucher voucher);

    /**
     * 秒杀抢购
     *
     * @param voucherId 优惠券ID
     * @return 结果
     */
    public AjaxResult seckillVoucher(Long voucherId);

    /**
     * 统计指定时间范围内订单数量
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 订单数量
     */
    public long countOrders(String startTime, String endTime);

    /**
     * 统计指定时间范围内已支付订单数量
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 订单数量
     */
    public long countPaidOrders(String startTime, String endTime);

    /**
     * 统计指定时间范围内订单总金额
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 总金额
     */
    public double sumOrderAmount(String startTime, String endTime);

    /**
     * 获取订单高峰时段
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 高峰时段
     */
    public String getPeakHour(String startTime, String endTime);
}
