package com.lotus.system.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.lotus.common.annotation.Excel;
import com.lotus.common.core.domain.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.util.Date;

/**
 * 优惠券对象 tb_voucher
 * 
 * @author hy
 * @date 2026-03-27
 */
public class Voucher extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 优惠券ID */
    private Long voucherId;

    /** 所属商户 */
    @Excel(name = "所属商户")
    private Long shopId;

    /** 标题 */
    @Excel(name = "标题")
    private String title;

    /** 副标题 */
    @Excel(name = "副标题")
    private String subTitle;

    /** 使用规则 */
    @Excel(name = "使用规则")
    private String rules;

    /** 支付金额（分） */
    @Excel(name = "支付金额", readConverterExp = "分=")
    private Long payValue;

    /** 抵扣金额（分） */
    @Excel(name = "抵扣金额", readConverterExp = "分=")
    private Long actualValue;

    /** 类型 0普通券 1秒杀券 */
    @Excel(name = "类型 0普通券 1秒杀券")
    private Integer type;

    /** 状态 1待审核 2上架 3下架 4过期 */
    @Excel(name = "状态 1待审核 2上架 3下架 4过期")
    private Integer status;

    /** 秒杀库存（仅秒杀券使用） */
    private Long stock;

    /** 秒杀开始时间（仅秒杀券使用） */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date beginTime;

    /** 秒杀结束时间（仅秒杀券使用） */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    public void setVoucherId(Long voucherId) 
    {
        this.voucherId = voucherId;
    }

    public Long getVoucherId() 
    {
        return voucherId;
    }

    public void setShopId(Long shopId) 
    {
        this.shopId = shopId;
    }

    public Long getShopId() 
    {
        return shopId;
    }

    public void setTitle(String title) 
    {
        this.title = title;
    }

    public String getTitle() 
    {
        return title;
    }

    public void setSubTitle(String subTitle) 
    {
        this.subTitle = subTitle;
    }

    public String getSubTitle() 
    {
        return subTitle;
    }

    public void setRules(String rules) 
    {
        this.rules = rules;
    }

    public String getRules() 
    {
        return rules;
    }

    public void setPayValue(Long payValue) 
    {
        this.payValue = payValue;
    }

    public Long getPayValue() 
    {
        return payValue;
    }

    public void setActualValue(Long actualValue) 
    {
        this.actualValue = actualValue;
    }

    public Long getActualValue() 
    {
        return actualValue;
    }

    public void setType(Integer type) 
    {
        this.type = type;
    }

    public Integer getType() 
    {
        return type;
    }

    public void setStatus(Integer status) 
    {
        this.status = status;
    }

    public Integer getStatus() 
    {
        return status;
    }

    public Long getStock()
    {
        return stock;
    }

    public void setStock(Long stock)
    {
        this.stock = stock;
    }

    public Date getBeginTime()
    {
        return beginTime;
    }

    public void setBeginTime(Date beginTime)
    {
        this.beginTime = beginTime;
    }

    public Date getEndTime()
    {
        return endTime;
    }

    public void setEndTime(Date endTime)
    {
        this.endTime = endTime;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("voucherId", getVoucherId())
            .append("shopId", getShopId())
            .append("title", getTitle())
            .append("subTitle", getSubTitle())
            .append("rules", getRules())
            .append("payValue", getPayValue())
            .append("actualValue", getActualValue())
            .append("type", getType())
            .append("status", getStatus())
            .append("stock", getStock())
            .append("beginTime", getBeginTime())
            .append("endTime", getEndTime())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}
