package com.lotus.system.domain;

import com.lotus.common.core.domain.BaseEntity;

/**
 * 秒杀订单对象 tb_voucher_order
 */
public class VoucherOrder extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long orderId;

    private Long userId;

    private Long voucherId;

    private Integer payType;

    private Integer status;

    public Long getOrderId()
    {
        return orderId;
    }

    public void setOrderId(Long orderId)
    {
        this.orderId = orderId;
    }

    public Long getUserId()
    {
        return userId;
    }

    public void setUserId(Long userId)
    {
        this.userId = userId;
    }

    public Long getVoucherId()
    {
        return voucherId;
    }

    public void setVoucherId(Long voucherId)
    {
        this.voucherId = voucherId;
    }

    public Integer getPayType()
    {
        return payType;
    }

    public void setPayType(Integer payType)
    {
        this.payType = payType;
    }

    public Integer getStatus()
    {
        return status;
    }

    public void setStatus(Integer status)
    {
        this.status = status;
    }
}
