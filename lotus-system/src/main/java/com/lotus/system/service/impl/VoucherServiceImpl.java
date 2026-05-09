package com.lotus.system.service.impl;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import com.lotus.common.core.domain.AjaxResult;
import com.lotus.common.core.redis.RedisCache;
import com.lotus.common.exception.ServiceException;
import com.lotus.common.utils.SecurityUtils;
import com.lotus.common.utils.DateUtils;
import com.lotus.system.domain.SeckillVoucher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.lotus.system.mapper.VoucherMapper;
import com.lotus.system.mapper.SeckillVoucherMapper;
import com.lotus.system.mapper.VoucherOrderMapper;
import com.lotus.system.domain.Voucher;
import com.lotus.system.domain.VoucherOrder;
import com.lotus.system.service.IVoucherService;

/**
 * 优惠券Service业务层处理
 * 
 * @author hy
 * @date 2026-03-27
 */
@Service
public class VoucherServiceImpl implements IVoucherService
{
    @Autowired
    private VoucherMapper voucherMapper;

    @Autowired
    private SeckillVoucherMapper seckillVoucherMapper;

    @Autowired
    private VoucherOrderMapper voucherOrderMapper;

    @Autowired
    private RedisCache redisCache;

    private static final AtomicInteger ORDER_SEQ = new AtomicInteger(0);

    /**
     * 查询优惠券
     * 
     * @param voucherId 优惠券主键
     * @return 优惠券
     */
    @Override
    public Voucher selectVoucherByVoucherId(Long voucherId)
    {
        return voucherMapper.selectVoucherByVoucherId(voucherId);
    }

    /**
     * 查询优惠券列表
     * 
     * @param voucher 优惠券
     * @return 优惠券
     */
    @Override
    public List<Voucher> selectVoucherList(Voucher voucher)
    {
        return voucherMapper.selectVoucherList(voucher);
    }

    /**
     * 新增优惠券
     * 
     * @param voucher 优惠券
     * @return 结果
     */
    @Override
    public int insertVoucher(Voucher voucher)
    {
        voucher.setCreateTime(DateUtils.getNowDate());
        return voucherMapper.insertVoucher(voucher);
    }

    /**
     * 修改优惠券
     * 
     * @param voucher 优惠券
     * @return 结果
     */
    @Override
    public int updateVoucher(Voucher voucher)
    {
        voucher.setUpdateTime(DateUtils.getNowDate());
        return voucherMapper.updateVoucher(voucher);
    }

    /**
     * 批量删除优惠券
     * 
     * @param voucherIds 需要删除的优惠券主键
     * @return 结果
     */
    @Override
    public int deleteVoucherByVoucherIds(Long[] voucherIds)
    {
        return voucherMapper.deleteVoucherByVoucherIds(voucherIds);
    }

    /**
     * 删除优惠券信息
     * 
     * @param voucherId 优惠券主键
     * @return 结果
     */
    @Override
    public int deleteVoucherByVoucherId(Long voucherId)
    {
        return voucherMapper.deleteVoucherByVoucherId(voucherId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int addSeckillVoucher(Voucher voucher)
    {
        voucher.setType(1);
        voucher.setCreateTime(DateUtils.getNowDate());
        int rows = voucherMapper.insertVoucher(voucher);
        if (rows <= 0)
        {
            return rows;
        }

        SeckillVoucher seckillVoucher = new SeckillVoucher();
        seckillVoucher.setVoucherId(voucher.getVoucherId());
        seckillVoucher.setStock(voucher.getStock());
        seckillVoucher.setBeginTime(voucher.getBeginTime());
        seckillVoucher.setEndTime(voucher.getEndTime());
        seckillVoucher.setCreateBy(voucher.getCreateBy());
        seckillVoucher.setCreateTime(DateUtils.getNowDate());
        seckillVoucherMapper.insertSeckillVoucher(seckillVoucher);

        redisCache.setCacheObject("seckill:stock:" + voucher.getVoucherId(), voucher.getStock());
        return rows;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AjaxResult seckillVoucher(Long voucherId)
    {
        Long userId = SecurityUtils.getUserId();
        SeckillVoucher seckillVoucher = seckillVoucherMapper.selectSeckillVoucherByVoucherId(voucherId);
        if (seckillVoucher == null)
        {
            return AjaxResult.error("秒杀券不存在");
        }

        long now = System.currentTimeMillis();
        if (seckillVoucher.getBeginTime() == null || now < seckillVoucher.getBeginTime().getTime())
        {
            return AjaxResult.error("秒杀尚未开始");
        }
        if (seckillVoucher.getEndTime() == null || now > seckillVoucher.getEndTime().getTime())
        {
            return AjaxResult.error("秒杀已结束");
        }

        String orderKey = "seckill:order:" + voucherId + ":" + userId;
        if (Boolean.TRUE.equals(redisCache.hasKey(orderKey)))
        {
            return AjaxResult.error("每人限购一份");
        }
        int count = voucherOrderMapper.countByUserIdAndVoucherId(userId, voucherId);
        if (count > 0)
        {
            return AjaxResult.error("每人限购一份");
        }

        int success = seckillVoucherMapper.deductStock(voucherId);
        if (success <= 0)
        {
            return AjaxResult.error("库存不足");
        }

        VoucherOrder order = new VoucherOrder();
        order.setOrderId(nextOrderId());
        order.setUserId(userId);
        order.setVoucherId(voucherId);
        order.setPayType(1);
        order.setStatus(1);
        order.setCreateTime(DateUtils.getNowDate());
        order.setCreateBy(String.valueOf(userId));
        int rows = voucherOrderMapper.insertVoucherOrder(order);
        if (rows <= 0)
        {
            throw new ServiceException("创建订单失败");
        }

        redisCache.setCacheObject(orderKey, "1", 1, TimeUnit.DAYS);
        return AjaxResult.success("抢购成功", order.getOrderId());
    }

    private long nextOrderId()
    {
        int seq = ORDER_SEQ.updateAndGet(v -> (v + 1) % 1000);
        return System.currentTimeMillis() * 1000 + seq;
    }

    /**
     * 统计指定时间范围内订单数量
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 订单数量
     */
    public long countOrders(String startTime, String endTime) {
        return voucherOrderMapper.countOrders(startTime, endTime);
    }

    /**
     * 统计指定时间范围内已支付订单数量
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 订单数量
     */
    public long countPaidOrders(String startTime, String endTime) {
        return voucherOrderMapper.countPaidOrders(startTime, endTime);
    }

    /**
     * 统计指定时间范围内订单总金额
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 总金额
     */
    public double sumOrderAmount(String startTime, String endTime) {
        return voucherOrderMapper.sumOrderAmount(startTime, endTime);
    }

    /**
     * 获取订单高峰时段
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 高峰时段
     */
    public String getPeakHour(String startTime, String endTime) {
        return voucherOrderMapper.getPeakHour(startTime, endTime);
    }
}
