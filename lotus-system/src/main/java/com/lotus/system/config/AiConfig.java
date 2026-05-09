package com.lotus.system.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * AI接口配置类
 * 
 * @author lotus
 */
@Configuration
@ConfigurationProperties(prefix = "ai")
public class AiConfig {

    /**
     * AI服务类型：qwen(通义千问)、baidu(文心一言)、openai(ChatGPT)
     */
    private String serviceType = "qwen";

    /**
     * API基础URL
     */
    private String apiUrl = "https://dashscope.aliyuncs.com/api/text Generation/v1";

    /**
     * API Key（建议通过环境变量注入）
     */
    private String apiKey;

    /**
     * 模型名称
     */
    private String modelName = "qwen-turbo";

    /**
     * 请求超时时间（毫秒）
     */
    private int timeout = 20000;

    /**
     * 最大重试次数
     */
    private int maxRetries = 3;

    /**
     * 缓存过期时间（秒）
     */
    private int cacheExpireSeconds = 3600;

    /**
     * 缓存键前缀
     */
    private String cachePrefix = "ai:summary:";

    public String getServiceType() {
        return serviceType;
    }

    public void setServiceType(String serviceType) {
        this.serviceType = serviceType;
    }

    public String getApiUrl() {
        return apiUrl;
    }

    public void setApiUrl(String apiUrl) {
        this.apiUrl = apiUrl;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public int getTimeout() {
        return timeout;
    }

    public void setTimeout(int timeout) {
        this.timeout = timeout;
    }

    public int getMaxRetries() {
        return maxRetries;
    }

    public void setMaxRetries(int maxRetries) {
        this.maxRetries = maxRetries;
    }

    public int getCacheExpireSeconds() {
        return cacheExpireSeconds;
    }

    public void setCacheExpireSeconds(int cacheExpireSeconds) {
        this.cacheExpireSeconds = cacheExpireSeconds;
    }

    public String getCachePrefix() {
        return cachePrefix;
    }

    public void setCachePrefix(String cachePrefix) {
        this.cachePrefix = cachePrefix;
    }
}
