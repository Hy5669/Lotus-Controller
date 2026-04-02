package com.lotus.system.service.impl;

import java.util.List;
import com.lotus.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.lotus.system.mapper.SeckillVoucherMapper;
import com.lotus.system.domain.SeckillVoucher;
import com.lotus.system.service.ISeckillVoucherService;

/**
 * 秒杀优惠券扩展Service业务层处理
 * 
 * @author hy
 * @date 2026-03-27
 */
@Service
public class SeckillVoucherServiceImpl implements ISeckillVoucherService
{
    @Autowired
    private SeckillVoucherMapper seckillVoucherMapper;

    /**
     * 查询秒杀优惠券扩展
     * 
     * @param voucherId 秒杀优惠券扩展主键
     * @return 秒杀优惠券扩展
     */
    @Override
    public SeckillVoucher selectSeckillVoucherByVoucherId(Long voucherId)
    {
        return seckillVoucherMapper.selectSeckillVoucherByVoucherId(voucherId);
    }

    /**
     * 查询秒杀优惠券扩展列表
     * 
     * @param seckillVoucher 秒杀优惠券扩展
     * @return 秒杀优惠券扩展
     */
    @Override
    public List<SeckillVoucher> selectSeckillVoucherList(SeckillVoucher seckillVoucher)
    {
        return seckillVoucherMapper.selectSeckillVoucherList(seckillVoucher);
    }

    /**
     * 新增秒杀优惠券扩展
     * 
     * @param seckillVoucher 秒杀优惠券扩展
     * @return 结果
     */
    @Override
    public int insertSeckillVoucher(SeckillVoucher seckillVoucher)
    {
        seckillVoucher.setCreateTime(DateUtils.getNowDate());
        return seckillVoucherMapper.insertSeckillVoucher(seckillVoucher);
    }

    /**
     * 修改秒杀优惠券扩展
     * 
     * @param seckillVoucher 秒杀优惠券扩展
     * @return 结果
     */
    @Override
    public int updateSeckillVoucher(SeckillVoucher seckillVoucher)
    {
        seckillVoucher.setUpdateTime(DateUtils.getNowDate());
        return seckillVoucherMapper.updateSeckillVoucher(seckillVoucher);
    }

    /**
     * 批量删除秒杀优惠券扩展
     * 
     * @param voucherIds 需要删除的秒杀优惠券扩展主键
     * @return 结果
     */
    @Override
    public int deleteSeckillVoucherByVoucherIds(Long[] voucherIds)
    {
        return seckillVoucherMapper.deleteSeckillVoucherByVoucherIds(voucherIds);
    }

    /**
     * 删除秒杀优惠券扩展信息
     * 
     * @param voucherId 秒杀优惠券扩展主键
     * @return 结果
     */
    @Override
    public int deleteSeckillVoucherByVoucherId(Long voucherId)
    {
        return seckillVoucherMapper.deleteSeckillVoucherByVoucherId(voucherId);
    }
}
