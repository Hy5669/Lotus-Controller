package com.lotus.system.service;

import java.util.List;
import com.lotus.system.domain.SeckillVoucher;

/**
 * 秒杀优惠券扩展Service接口
 * 
 * @author hy
 * @date 2026-03-27
 */
public interface ISeckillVoucherService
{
    /**
     * 查询秒杀优惠券扩展
     * 
     * @param voucherId 秒杀优惠券扩展主键
     * @return 秒杀优惠券扩展
     */
    public SeckillVoucher selectSeckillVoucherByVoucherId(Long voucherId);

    /**
     * 查询秒杀优惠券扩展列表
     * 
     * @param seckillVoucher 秒杀优惠券扩展
     * @return 秒杀优惠券扩展集合
     */
    public List<SeckillVoucher> selectSeckillVoucherList(SeckillVoucher seckillVoucher);

    /**
     * 新增秒杀优惠券扩展
     * 
     * @param seckillVoucher 秒杀优惠券扩展
     * @return 结果
     */
    public int insertSeckillVoucher(SeckillVoucher seckillVoucher);

    /**
     * 修改秒杀优惠券扩展
     * 
     * @param seckillVoucher 秒杀优惠券扩展
     * @return 结果
     */
    public int updateSeckillVoucher(SeckillVoucher seckillVoucher);

    /**
     * 批量删除秒杀优惠券扩展
     * 
     * @param voucherIds 需要删除的秒杀优惠券扩展主键集合
     * @return 结果
     */
    public int deleteSeckillVoucherByVoucherIds(Long[] voucherIds);

    /**
     * 删除秒杀优惠券扩展信息
     * 
     * @param voucherId 秒杀优惠券扩展主键
     * @return 结果
     */
    public int deleteSeckillVoucherByVoucherId(Long voucherId);
}
