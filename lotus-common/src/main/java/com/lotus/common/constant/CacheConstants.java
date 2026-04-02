package com.lotus.common.constant;

/**
 * 缓存的key 常量
 * 
 * @author lotus
 */
public class CacheConstants
{
    /**
     * 登录用户 redis key
     */
    public static final String LOGIN_TOKEN_KEY = "login_tokens:";

    /**
     * 验证码 redis key
     */
    public static final String CAPTCHA_CODE_KEY = "captcha_codes:";

    /**
     * 参数管理 cache key
     */
    public static final String SYS_CONFIG_KEY = "sys_config:";

    /**
     * 字典管理 cache key
     */
    public static final String SYS_DICT_KEY = "sys_dict:";

    /**
     * 防重提交 redis key
     */
    public static final String REPEAT_SUBMIT_KEY = "repeat_submit:";

    /**
     * 限流 redis key
     */
    public static final String RATE_LIMIT_KEY = "rate_limit:";

    /**
     * 登录账户密码错误次数 redis key
     */
    public static final String PWD_ERR_CNT_KEY = "pwd_err_cnt:";


    /**
     * 商户缓存 key 前缀
     */
    public static final String SHOP_CACHE_KEY = "cache:shop:";

    /**
     * 商户类型缓存 key
     */
    public static final String SHOP_TYPE_CACHE_KEY = "cache:shop:type:list";

    /**
     * 空对象占位值（防缓存穿透）
     */
    public static final String CACHE_NULL_VALUE = "";

    /**
     * 空对象 TTL（分钟）
     */
    public static final int CACHE_NULL_TTL = 2;

    /**
     * 商户缓存 TTL（分钟）
     */
    public static final int SHOP_CACHE_TTL = 30;
}
