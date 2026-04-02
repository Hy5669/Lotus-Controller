package com.lotus.system.mapper;

import java.util.List;
import com.lotus.system.domain.Voucher;

/**
 * 优惠券Mapper接口
 * 
 * @author hy
 * @date 2026-03-27
 */
public interface VoucherMapper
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
     * 删除优惠券
     * 
     * @param voucherId 优惠券主键
     * @return 结果
     */
    public int deleteVoucherByVoucherId(Long voucherId);

    /**
     * 批量删除优惠券
     * 
     * @param voucherIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteVoucherByVoucherIds(Long[] voucherIds);
}
