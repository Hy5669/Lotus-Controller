package com.lotus.system.service;

import java.util.List;
import com.lotus.system.domain.Shop;

/**
 * 商户管理Service接口
 * 
 * @author hy
 * @date 2026-03-27
 */
public interface IShopService
{
    /**
     * 查询商户管理
     * 
     * @param shopId 商户管理主键
     * @return 商户管理
     */
    public Shop selectShopByShopId(Long shopId);

    /**
     * 查询商户管理列表
     * 
     * @param shop 商户管理
     * @return 商户管理集合
     */
    public List<Shop> selectShopList(Shop shop);

    /**
     * 新增商户管理
     * 
     * @param shop 商户管理
     * @return 结果
     */
    public int insertShop(Shop shop);

    /**
     * 修改商户管理
     * 
     * @param shop 商户管理
     * @return 结果
     */
    public int updateShop(Shop shop);

    /**
     * 批量删除商户管理
     * 
     * @param shopIds 需要删除的商户管理主键集合
     * @return 结果
     */
    public int deleteShopByShopIds(Long[] shopIds);

    /**
     * 删除商户管理信息
     * 
     * @param shopId 商户管理主键
     * @return 结果
     */
    public int deleteShopByShopId(Long shopId);
}
