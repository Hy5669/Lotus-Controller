package com.lotus.system.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.lotus.system.domain.Shop;

/**
 * 商户管理Mapper接口
 * 
 * @author hy
 * @date 2026-03-27
 */
public interface ShopMapper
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
     * 删除商户管理
     * 
     * @param shopId 商户管理主键
     * @return 结果
     */
    public int deleteShopByShopId(Long shopId);

    /**
     * 批量删除商户管理
     * 
     * @param shopIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteShopByShopIds(Long[] shopIds);

    /**
     * 统计商户总数
     * 
     * @return 商户数量
     */
    public long countAllShops();

    /**
     * 统计指定时间范围内新增商户数
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 商户数量
     */
    public long countNewShops(@Param("startTime") String startTime, @Param("endTime") String endTime);

    /**
     * 统计指定时间范围内指定状态的商户数
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param status 状态
     * @return 商户数量
     */
    public long countByStatus(@Param("startTime") String startTime, @Param("endTime") String endTime, @Param("status") String status);

    /**
     * 获取指定时间范围内商户平均评分
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 平均评分
     */
    public double getAvgRating(@Param("startTime") String startTime, @Param("endTime") String endTime);
}
