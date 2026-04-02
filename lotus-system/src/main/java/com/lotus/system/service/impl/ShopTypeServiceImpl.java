package com.lotus.system.service.impl;

import java.util.List;

import com.lotus.common.constant.CacheConstants;
import com.lotus.common.core.redis.RedisCache;
import com.lotus.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.lotus.system.mapper.ShopTypeMapper;
import com.lotus.system.domain.ShopType;
import com.lotus.system.service.IShopTypeService;

/**
 * 商户类型Service业务层处理
 * 
 * @author lotus
 * @date 2026-03-27
 */
@Service
public class ShopTypeServiceImpl implements IShopTypeService
{
    @Autowired
    private ShopTypeMapper shopTypeMapper;

    @Autowired
    private RedisCache redisCache;

    /**
     * 查询商户类型
     * 
     * @param id 商户类型主键
     * @return 商户类型
     */
    @Override
    public ShopType selectShopTypeById(Long id)
    {
        return shopTypeMapper.selectShopTypeById(id);
    }

    /**
     * 查询商户类型列表
     * @param shopType 商户类型
     * @return
     */
    @Override
    public List<ShopType> selectShopTypeList(ShopType shopType) {
        // 先查Redis
        List<ShopType> typeList = redisCache.getCacheList(CacheConstants.SHOP_TYPE_CACHE_KEY);
        if (typeList != null) {
            return typeList;   // 缓存命中，直接返回（包括空列表）
        }
        // 查DB
        typeList = shopTypeMapper.selectShopTypeList(shopType);
        // 写入Redis（空列表也写入，防止穿透）
        redisCache.setCacheList(CacheConstants.SHOP_TYPE_CACHE_KEY, typeList);
        return typeList;
    }

    /**
     * 修改商户类型
     *
     * @param shopType 商户类型
     * @return
     */
    @Override
    public int updateShopType(ShopType shopType) {
        int rows = shopTypeMapper.updateShopType(shopType);
        redisCache.deleteObject(CacheConstants.SHOP_TYPE_CACHE_KEY);
        return rows;
    }

    /**
     * 新增商户类型
     * 
     * @param shopType 商户类型
     * @return 结果
     */
    @Override
    public int insertShopType(ShopType shopType) {
        shopType.setCreateTime(DateUtils.getNowDate());
        int rows = shopTypeMapper.insertShopType(shopType);
        redisCache.deleteObject(CacheConstants.SHOP_TYPE_CACHE_KEY);
        return rows;
    }

    /**
     * 批量删除商户类型
     * 
     * @param ids 需要删除的商户类型主键
     * @return 结果
     */
    @Override
    public int deleteShopTypeByIds(Long[] ids) {
        int rows = shopTypeMapper.deleteShopTypeByIds(ids);
        redisCache.deleteObject(CacheConstants.SHOP_TYPE_CACHE_KEY);
        return rows;
    }

    /**
     * 删除商户类型信息
     * 
     * @param id 商户类型主键
     * @return 结果
     */
    @Override
    public int deleteShopTypeById(Long id) {
        int rows = shopTypeMapper.deleteShopTypeById(id);
        redisCache.deleteObject(CacheConstants.SHOP_TYPE_CACHE_KEY);
        return rows;
    }
}
