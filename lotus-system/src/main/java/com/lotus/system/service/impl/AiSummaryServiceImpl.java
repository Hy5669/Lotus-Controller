package com.lotus.system.service.impl;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import com.lotus.system.config.AiConfig;
import com.lotus.system.service.IAiSummaryService;
import com.lotus.system.service.ISysUserService;
import com.lotus.system.service.IVoucherService;
import com.lotus.system.service.IShopService;
import com.lotus.system.util.AiPromptUtil;
import com.lotus.common.utils.DateUtils;
import com.lotus.common.utils.http.HttpUtils;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;

/**
 * AI数据摘要服务实现类
 * 
 * @author lotus
 */
@Service
public class AiSummaryServiceImpl implements IAiSummaryService {

    private static final Logger log = LoggerFactory.getLogger(AiSummaryServiceImpl.class);

    @Autowired
    private AiConfig aiConfig;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private ISysUserService userService;

    @Autowired
    private IVoucherService orderService;

    @Autowired
    private IShopService shopService;

    @Override
    public String generateSummary(String dataType, String timeRange) {
        // 参数校验
        validateParams(dataType, timeRange);

        // 构建缓存键
        String cacheKey = aiConfig.getCachePrefix() + dataType + ":" + timeRange;

        // 尝试从缓存获取
        String cachedResult = getFromCache(cacheKey);
        if (cachedResult != null) {
            log.debug("从缓存获取AI摘要: dataType={}, timeRange={}", dataType, timeRange);
            return cachedResult;
        }

        // 查询数据
        Map<String, Object> stats = queryData(dataType, timeRange);

        // 生成Prompt
        String prompt = AiPromptUtil.generatePrompt(dataType, timeRange, stats);

        // 调用AI接口
        String summary = callAiApi(prompt);

        // 缓存结果
        if (summary != null) {
            saveToCache(cacheKey, summary);
        }

        return summary;
    }

    /**
     * 参数校验
     */
    private void validateParams(String dataType, String timeRange) {
        if (dataType == null || dataType.isEmpty()) {
            throw new IllegalArgumentException("数据类型不能为空");
        }
        if (!"user".equalsIgnoreCase(dataType) && 
            !"order".equalsIgnoreCase(dataType) && 
            !"shop".equalsIgnoreCase(dataType)) {
            throw new IllegalArgumentException("不支持的数据类型: " + dataType);
        }
        if (timeRange == null || timeRange.isEmpty()) {
            throw new IllegalArgumentException("时间范围不能为空");
        }
        if (!"7d".equalsIgnoreCase(timeRange) && 
            !"30d".equalsIgnoreCase(timeRange) && 
            !"90d".equalsIgnoreCase(timeRange)) {
            throw new IllegalArgumentException("不支持的时间范围: " + timeRange);
        }
    }

    /**
     * 从缓存获取摘要
     */
    private String getFromCache(String cacheKey) {
        try {
            Object value = redisTemplate.opsForValue().get(cacheKey);
            return value != null ? value.toString() : null;
        } catch (Exception e) {
            log.warn("从缓存获取数据失败: {}", cacheKey, e);
            return null;
        }
    }

    /**
     * 保存到缓存
     */
    private void saveToCache(String cacheKey, String summary) {
        try {
            redisTemplate.opsForValue().set(cacheKey, summary, 
                aiConfig.getCacheExpireSeconds(), TimeUnit.SECONDS);
            log.debug("缓存AI摘要成功: {}", cacheKey);
        } catch (Exception e) {
            log.warn("保存缓存失败: {}", cacheKey, e);
        }
    }

    /**
     * 查询数据
     */
    private Map<String, Object> queryData(String dataType, String timeRange) {
        int days = Integer.parseInt(timeRange.replace("d", ""));
        String startTime = DateUtils.parseDateToStr(DateUtils.YYYY_MM_DD, DateUtils.addDays(DateUtils.getNowDate(), -days));
        String endTime = DateUtils.parseDateToStr(DateUtils.YYYY_MM_DD, DateUtils.parseDate(DateUtils.getNowDate()));
        
        switch (dataType.toLowerCase()) {
            case "user":
                return queryUserStats(startTime, endTime, days);
            case "order":
                return queryOrderStats(startTime, endTime, days);
            case "shop":
                return queryShopStats(startTime, endTime, days);
            default:
                throw new IllegalArgumentException("不支持的数据类型: " + dataType);
        }
    }

    /**
     * 查询用户统计数据
     */
    private Map<String, Object> queryUserStats(String startTime, String endTime, int days) {
        Map<String, Object> stats = new HashMap<>();
        
        // 查询当前周期数据
        long newUserCount = userService.countNewUsers(startTime, endTime);
        long activeUserCount = userService.countActiveUsers(startTime, endTime);
        long normalCount = userService.countByStatus(startTime, endTime, "0");
        long disabledCount = userService.countByStatus(startTime, endTime, "1");
        
        // 查询上一周期数据用于计算环比
        String lastStartTime = DateUtils.parseDateToStr(DateUtils.YYYY_MM_DD, DateUtils.addDays(DateUtils.getNowDate(), -days * 2));
        String lastEndTime = startTime;
        long lastNewUserCount = userService.countNewUsers(lastStartTime, lastEndTime);
        
        // 计算环比增长率
        double growthRate = lastNewUserCount > 0 
            ? ((double)(newUserCount - lastNewUserCount) / lastNewUserCount) * 100 
            : 0;

        stats.put("newUserCount", newUserCount);
        stats.put("activeUserCount", activeUserCount);
        stats.put("normalCount", normalCount);
        stats.put("disabledCount", disabledCount);
        stats.put("growthRate", Math.round(growthRate * 10) / 10.0);

        log.debug("用户统计数据: {}", stats);
        return stats;
    }

    /**
     * 查询订单统计数据
     */
    private Map<String, Object> queryOrderStats(String startTime, String endTime, int days) {
        Map<String, Object> stats = new HashMap<>();
        
        // 查询当前周期数据
        long orderCount = orderService.countOrders(startTime, endTime);
        long paidOrderCount = orderService.countPaidOrders(startTime, endTime);
        double totalAmount = orderService.sumOrderAmount(startTime, endTime);
        String peakHour = orderService.getPeakHour(startTime, endTime);
        
        // 查询上一周期数据用于计算环比
        String lastStartTime = DateUtils.parseDateToStr(DateUtils.YYYY_MM_DD, DateUtils.addDays(DateUtils.getNowDate(), -days * 2));
        String lastEndTime = startTime;
        long lastOrderCount = orderService.countOrders(lastStartTime, lastEndTime);
        
        // 计算支付转化率和环比增长率
        double conversionRate = orderCount > 0 
            ? ((double)paidOrderCount / orderCount) * 100 
            : 0;
        double growthRate = lastOrderCount > 0 
            ? ((double)(orderCount - lastOrderCount) / lastOrderCount) * 100 
            : 0;

        stats.put("orderCount", orderCount);
        stats.put("conversionRate", Math.round(conversionRate * 10) / 10.0);
        stats.put("totalAmount", Math.round(totalAmount * 100) / 100.0);
        stats.put("peakHour", peakHour != null ? peakHour : "12:00-14:00");
        stats.put("growthRate", Math.round(growthRate * 10) / 10.0);

        log.debug("订单统计数据: {}", stats);
        return stats;
    }

    /**
     * 查询商户统计数据
     */
    private Map<String, Object> queryShopStats(String startTime, String endTime, int days) {
        Map<String, Object> stats = new HashMap<>();
        
        // 查询当前周期数据
        long totalShopCount = shopService.countAllShops();
        long newShopCount = shopService.countNewShops(startTime, endTime);
        long normalCount = shopService.countByStatus(startTime, endTime, "1");
        long pausedCount = shopService.countByStatus(startTime, endTime, "0");
        double avgRating = shopService.getAvgRating(startTime, endTime);
        
        // 查询上一周期数据用于计算环比
        String lastStartTime = DateUtils.parseDateToStr(DateUtils.YYYY_MM_DD, DateUtils.addDays(DateUtils.getNowDate(), -days * 2));
        String lastEndTime = startTime;
        long lastNewShopCount = shopService.countNewShops(lastStartTime, lastEndTime);
        
        // 计算环比增长率
        double growthRate = lastNewShopCount > 0 
            ? ((double)(newShopCount - lastNewShopCount) / lastNewShopCount) * 100 
            : 0;

        stats.put("totalShopCount", totalShopCount);
        stats.put("newShopCount", newShopCount);
        stats.put("normalCount", normalCount);
        stats.put("pausedCount", pausedCount);
        stats.put("avgRating", Math.round(avgRating * 10) / 10.0);
        stats.put("growthRate", Math.round(growthRate * 10) / 10.0);

        log.debug("商户统计数据: {}", stats);
        return stats;
    }

    /**
     * 调用AI接口
     */
    private String callAiApi(String prompt) {
        String serviceType = aiConfig.getServiceType();
        
        try {
            switch (serviceType.toLowerCase()) {
                case "qwen":
                    return callQwenApi(prompt);
                case "baidu":
                    return callBaiduApi(prompt);
                case "openai":
                    return callOpenAiApi(prompt);
                default:
                    return callQwenApi(prompt);
            }
        } catch (Exception e) {
            log.error("调用AI接口失败", e);
            // 返回模拟摘要作为降级方案
            return generateMockSummary(prompt);
        }
    }

    /**
     * 调用通义千问API
     */
    private String callQwenApi(String prompt) {
        String url = aiConfig.getApiUrl();
        
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", aiConfig.getModelName());
        
        Map<String, Object> input = new HashMap<>();
        input.put("messages", new Object[]{
            new HashMap<String, String>() {{
                put("role", "user");
                put("content", prompt);
            }}
        });
        requestBody.put("input", input);
        
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("temperature", 0.7);
        parameters.put("max_tokens", 150);
        requestBody.put("parameters", parameters);

        String response = HttpUtils.sendSSLPost(url, JSON.toJSONString(requestBody), "application/json");
        
        JSONObject jsonResponse = JSON.parseObject(response);
        if (jsonResponse.containsKey("output")) {
            JSONObject output = jsonResponse.getJSONObject("output");
            if (output.containsKey("text")) {
                return output.getString("text").trim();
            }
        }
        
        log.warn("AI接口返回格式异常: {}", response);
        return null;
    }

    /**
     * 调用文心一言API
     */
    private String callBaiduApi(String prompt) {
        String url = aiConfig.getApiUrl();
        
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", aiConfig.getModelName());
        requestBody.put("prompt", prompt);
        requestBody.put("temperature", 0.7);
        requestBody.put("max_tokens", 150);

        String response = HttpUtils.sendSSLPost(url, JSON.toJSONString(requestBody), "application/json");
        
        JSONObject jsonResponse = JSON.parseObject(response);
        if (jsonResponse.containsKey("result")) {
            return jsonResponse.getString("result").trim();
        }
        
        log.warn("AI接口返回格式异常: {}", response);
        return null;
    }

    /**
     * 调用OpenAI API
     */
    private String callOpenAiApi(String prompt) {
        String url = aiConfig.getApiUrl();
        
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", aiConfig.getModelName());
        requestBody.put("messages", new Object[]{
            new HashMap<String, String>() {{
                put("role", "user");
                put("content", prompt);
            }}
        });
        requestBody.put("temperature", 0.7);
        requestBody.put("max_tokens", 150);

        String response = HttpUtils.sendSSLPost(url, JSON.toJSONString(requestBody), "application/json");
        
        JSONObject jsonResponse = JSON.parseObject(response);
        if (jsonResponse.containsKey("choices")) {
            JSONObject choice = jsonResponse.getJSONArray("choices").getJSONObject(0);
            JSONObject message = choice.getJSONObject("message");
            return message.getString("content").trim();
        }
        
        log.warn("AI接口返回格式异常: {}", response);
        return null;
    }

    /**
     * 生成模拟摘要（降级方案）
     */
    private String generateMockSummary(String prompt) {
        log.warn("AI接口调用失败，使用模拟摘要");
        
        if (prompt.contains("用户注册数据")) {
            return "最近数据显示用户增长趋势良好，建议继续优化注册流程提升转化率。";
        } else if (prompt.contains("订单数据")) {
            return "订单量保持稳定增长，支付转化率表现良好，建议关注高峰时段服务稳定性。";
        } else if (prompt.contains("商户数据")) {
            return "商户数量稳步增加，评分表现优异，建议加强商户运营支持提升活跃度。";
        } else {
            return "数据分析完成，当前运营状况良好，请继续保持。";
        }
    }
}
