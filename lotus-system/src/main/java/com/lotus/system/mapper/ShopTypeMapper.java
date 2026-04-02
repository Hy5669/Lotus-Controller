package com.lotus.system.mapper;

import java.util.List;
import com.lotus.system.domain.ShopType;

/**
 * 商户类型Mapper接口
 * 
 * @author lotus
 * @date 2026-03-27
 */
public interface ShopTypeMapper
{
    /**
     * 查询商户类型
     * 
     * @param id 商户类型主键
     * @return 商户类型
     */
    public ShopType selectShopTypeById(Long id);

    /**
     * 查询商户类型列表
     * 
     * @param shopType 商户类型
     * @return 商户类型集合
     */
    public List<ShopType> selectShopTypeList(ShopType shopType);

    /**
     * 新增商户类型
     * 
     * @param shopType 商户类型
     * @return 结果
     */
    public int insertShopType(ShopType shopType);

    /**
     * 修改商户类型
     * 
     * @param shopType 商户类型
     * @return 结果
     */
    public int updateShopType(ShopType shopType);

    /**
     * 删除商户类型
     * 
     * @param id 商户类型主键
     * @return 结果
     */
    public int deleteShopTypeById(Long id);

    /**
     * 批量删除商户类型
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteShopTypeByIds(Long[] ids);
}
