package com.lotus.system.service.impl;

import java.util.List;
import java.util.concurrent.TimeUnit;

import com.alibaba.fastjson2.JSON;
import com.lotus.common.constant.CacheConstants;
import com.lotus.common.core.redis.RedisCache;
import com.lotus.common.exception.ServiceException;
import com.lotus.common.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.lotus.system.mapper.ShopMapper;
import com.lotus.system.domain.Shop;
import com.lotus.system.service.IShopService;

/**
 * 商户管理Service业务层处理
 * 
 * @author hy
 * @date 2026-03-27
 */
@Service
public class ShopServiceImpl implements IShopService
{
    @Autowired
    private ShopMapper ShopMapper;

    @Autowired
    private RedisCache redisCache;  // 注入荷叶的Redis工具类

    // 互斥锁防击穿用的key前缀
    private static final String LOCK_SHOP_KEY = "lock:shop:";

    /**
     * 查询商户详情（含缓存穿透 + 互斥锁防击穿）
     */
    @Override
    public Shop selectShopByShopId(Long shopId) {
        String cacheKey = CacheConstants.SHOP_CACHE_KEY + shopId;

        // 1. 先查Redis
        String shopJson = redisCache.getCacheObject(cacheKey);

        // 2. 命中且不是空值占位 → 直接返回
        if (StringUtils.isNotEmpty(shopJson)) {
            return JSON.parseObject(shopJson, Shop.class);
        }

        // 3. 命中空值占位（防穿透）→ 返回null，让Controller返回"商户不存在"
        if (shopJson != null) {
            // shopJson == "" 说明之前查过DB，数据库里就没有这条记录
            return null;
        }

        // 4. 缓存未命中 → 用互斥锁防止缓存击穿
        String lockKey = LOCK_SHOP_KEY + shopId;
        Shop shop = null;
        try {
            // 4.1 尝试获取互斥锁（Redis SETNX，10秒超时）
            boolean locked = tryLock(lockKey);
            if (!locked) {
                // 没拿到锁，等待50ms后重试（递归或循环）
                Thread.sleep(50);
                return selectShopByShopId(shopId);
            }

            // 4.2 拿到锁，再次查Redis（double check，防止其他线程刚重建完）
            shopJson = redisCache.getCacheObject(cacheKey);
            if (StringUtils.isNotEmpty(shopJson)) {
                return JSON.parseObject(shopJson, Shop.class);
            }

            // 4.3 查数据库
            shop = ShopMapper.selectShopByShopId(shopId);

            // 4.4 数据库也没有 → 写入空值占位，防止缓存穿透
            if (shop == null) {
                redisCache.setCacheObject(
                        cacheKey,
                        CacheConstants.CACHE_NULL_VALUE,
                        CacheConstants.CACHE_NULL_TTL,
                        TimeUnit.MINUTES
                );
                return null;
            }

            // 4.5 写入Redis，设置过期时间（加随机时间防止缓存雪崩）
            int ttl = CacheConstants.SHOP_CACHE_TTL + (int)(Math.random() * 10);
            redisCache.setCacheObject(
                    cacheKey,
                    JSON.toJSONString(shop),
                    ttl,
                    TimeUnit.MINUTES
            );

        } catch (InterruptedException e) {
            throw new ServiceException("查询商户异常");
        } finally {
            // 4.6 释放锁（无论成功失败都要释放）
            unLock(lockKey);
        }
        return shop;
    }

    /**
     * 新增或修改商户时，删除缓存（Cache Aside 策略）
     */
    @Override
    public int insertShop(Shop shop) {
        int rows = ShopMapper.insertShop(shop);
        // 删除缓存（新增时key不存在，删除无影响）
        redisCache.deleteObject(CacheConstants.SHOP_CACHE_KEY + shop.getShopId());
        return rows;
    }

    @Override
    public int updateShop(Shop shop) {
        int rows = ShopMapper.updateShop(shop);
        // 先更新DB再删缓存（Cache Aside Pattern）
        redisCache.deleteObject(CacheConstants.SHOP_CACHE_KEY + shop.getShopId());
        return rows;
    }

    /**
     * 获取互斥锁（Redis SETNX）
     */
    private boolean tryLock(String key) {
        // setIfAbsent = SETNX，只有key不存在时才设置，成功返回true
        Boolean flag = redisCache.redisTemplate.opsForValue()
                .setIfAbsent(key, "1", 10, TimeUnit.SECONDS);
        return Boolean.TRUE.equals(flag);
    }

    /**
     * 释放互斥锁
     */
    private void unLock(String key) {
        redisCache.deleteObject(key);
    }

    /**
     * 查询商户管理列表
     * 
     * @param shop 商户管理
     * @return 商户管理
     */
    @Override
    public List<Shop> selectShopList(Shop shop)
    {
        return ShopMapper.selectShopList(shop);
    }


    /**
     * 批量删除商户管理
     * 
     * @param shopIds 需要删除的商户管理主键
     * @return 结果
     */
    @Override
    public int deleteShopByShopIds(Long[] shopIds)
    {
        return ShopMapper.deleteShopByShopIds(shopIds);
    }

    /**
     * 删除商户管理信息
     * 
     * @param shopId 商户管理主键
     * @return 结果
     */
    @Override
    public int deleteShopByShopId(Long shopId)
    {
        return ShopMapper.deleteShopByShopId(shopId);
    }

    /**
     * 统计商户总数
     * 
     * @return 商户数量
     */
    public long countAllShops() {
        return ShopMapper.countAllShops();
    }

    /**
     * 统计指定时间范围内新增商户数
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 商户数量
     */
    public long countNewShops(String startTime, String endTime) {
        return ShopMapper.countNewShops(startTime, endTime);
    }

    /**
     * 统计指定时间范围内指定状态的商户数
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param status 状态
     * @return 商户数量
     */
    public long countByStatus(String startTime, String endTime, String status) {
        return ShopMapper.countByStatus(startTime, endTime, status);
    }

    /**
     * 获取指定时间范围内商户平均评分
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 平均评分
     */
    public double getAvgRating(String startTime, String endTime) {
        return ShopMapper.getAvgRating(startTime, endTime);
    }
}
