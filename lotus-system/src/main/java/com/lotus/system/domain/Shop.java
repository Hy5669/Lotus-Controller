package com.lotus.system.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.lotus.common.annotation.Excel;
import com.lotus.common.core.domain.BaseEntity;

/**
 * 商户管理对象 tb_shop
 * 
 * @author hy
 * @date 2026-03-27
 */
public class Shop extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 商户ID */
    private Long shopId;

    /** 商户名称 */
    @Excel(name = "商户名称")
    private String shopName;

    /** 商户类型ID */
    @Excel(name = "商户类型ID")
    private Long typeId;

    /** 区域 */
    @Excel(name = "区域")
    private String area;

    /** 详细地址 */
    @Excel(name = "详细地址")
    private String address;

    /** 均价（分） */
    @Excel(name = "均价", readConverterExp = "分=")
    private Long avgPrice;

    /** 评分 */
    @Excel(name = "评分")
    private Long score;

    /** 状态（0营业 1休息） */
    @Excel(name = "状态", readConverterExp = "0=营业,1=休息")
    private String status;

    public void setShopId(Long shopId) 
    {
        this.shopId = shopId;
    }

    public Long getShopId() 
    {
        return shopId;
    }

    public void setShopName(String shopName) 
    {
        this.shopName = shopName;
    }

    public String getShopName() 
    {
        return shopName;
    }

    public void setTypeId(Long typeId) 
    {
        this.typeId = typeId;
    }

    public Long getTypeId() 
    {
        return typeId;
    }

    public void setArea(String area) 
    {
        this.area = area;
    }

    public String getArea() 
    {
        return area;
    }

    public void setAddress(String address) 
    {
        this.address = address;
    }

    public String getAddress() 
    {
        return address;
    }

    public void setAvgPrice(Long avgPrice) 
    {
        this.avgPrice = avgPrice;
    }

    public Long getAvgPrice() 
    {
        return avgPrice;
    }

    public void setScore(Long score) 
    {
        this.score = score;
    }

    public Long getScore() 
    {
        return score;
    }

    public void setStatus(String status) 
    {
        this.status = status;
    }

    public String getStatus() 
    {
        return status;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("shopId", getShopId())
            .append("shopName", getShopName())
            .append("typeId", getTypeId())
            .append("area", getArea())
            .append("address", getAddress())
            .append("avgPrice", getAvgPrice())
            .append("score", getScore())
            .append("status", getStatus())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}
