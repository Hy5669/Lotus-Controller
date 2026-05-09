package com.lotus.system.util;

import java.util.Map;

/**
 * AI Prompt生成工具类
 * 
 * @author lotus
 */
public class AiPromptUtil {

    /**
     * 用户数据摘要Prompt模板
     */
    private static final String USER_SUMMARY_TEMPLATE = 
        "你是一位专业的数据分析师，擅长分析商户运营数据。\n" +
        "请根据以下用户注册数据生成一份50-80字的运营摘要：\n" +
        "- 数据类型：用户注册数据\n" +
        "- 时间范围：%s\n" +
        "- 统计数据：\n" +
        "  - 新增用户数：%d人\n" +
        "  - 环比增长率：%.1f%%\n" +
        "  - 活跃用户数：%d人\n" +
        "  - 状态分布：正常%d人，禁用%d人\n" +
        "\n" +
        "请输出包含：数据概览、趋势分析、异常提示（如有）、具体建议的运营摘要。";

    /**
     * 订单数据摘要Prompt模板
     */
    private static final String ORDER_SUMMARY_TEMPLATE = 
        "你是一位专业的数据分析师，擅长分析商户运营数据。\n" +
        "请根据以下订单数据生成一份50-80字的运营摘要：\n" +
        "- 数据类型：订单数据\n" +
        "- 时间范围：%s\n" +
        "- 统计数据：\n" +
        "  - 订单总量：%d单\n" +
        "  - 支付转化率：%.1f%%\n" +
        "  - 订单金额：%.2f元\n" +
        "  - 环比增长率：%.1f%%\n" +
        "  - 时段分布：高峰时段%s\n" +
        "\n" +
        "请输出包含：数据概览、趋势分析、异常提示（如有）、具体建议的运营摘要。";

    /**
     * 商户数据摘要Prompt模板
     */
    private static final String SHOP_SUMMARY_TEMPLATE = 
        "你是一位专业的数据分析师，擅长分析商户运营数据。\n" +
        "请根据以下商户数据生成一份50-80字的运营摘要：\n" +
        "- 数据类型：商户数据\n" +
        "- 时间范围：%s\n" +
        "- 统计数据：\n" +
        "  - 商户总数：%d家\n" +
        "  - 新增商户数：%d家\n" +
        "  - 环比增长率：%.1f%%\n" +
        "  - 状态分布：正常%d家，暂停%d家\n" +
        "  - 平均评分：%.1f分\n" +
        "\n" +
        "请输出包含：数据概览、趋势分析、异常提示（如有）、具体建议的运营摘要。";

    /**
     * 生成用户数据摘要Prompt
     * 
     * @param timeRange 时间范围描述
     * @param stats 统计数据
     * @return Prompt文本
     */
    public static String generateUserPrompt(String timeRange, Map<String, Object> stats) {
        return String.format(USER_SUMMARY_TEMPLATE,
            timeRange,
            stats.get("newUserCount"),
            stats.get("growthRate"),
            stats.get("activeUserCount"),
            stats.get("normalCount"),
            stats.get("disabledCount")
        );
    }

    /**
     * 生成订单数据摘要Prompt
     * 
     * @param timeRange 时间范围描述
     * @param stats 统计数据
     * @return Prompt文本
     */
    public static String generateOrderPrompt(String timeRange, Map<String, Object> stats) {
        return String.format(ORDER_SUMMARY_TEMPLATE,
            timeRange,
            stats.get("orderCount"),
            stats.get("conversionRate"),
            stats.get("totalAmount"),
            stats.get("growthRate"),
            stats.get("peakHour")
        );
    }

    /**
     * 生成商户数据摘要Prompt
     * 
     * @param timeRange 时间范围描述
     * @param stats 统计数据
     * @return Prompt文本
     */
    public static String generateShopPrompt(String timeRange, Map<String, Object> stats) {
        return String.format(SHOP_SUMMARY_TEMPLATE,
            timeRange,
            stats.get("totalShopCount"),
            stats.get("newShopCount"),
            stats.get("growthRate"),
            stats.get("normalCount"),
            stats.get("pausedCount"),
            stats.get("avgRating")
        );
    }

    /**
     * 根据数据类型生成Prompt
     * 
     * @param dataType 数据类型
     * @param timeRange 时间范围
     * @param stats 统计数据
     * @return Prompt文本
     */
    public static String generatePrompt(String dataType, String timeRange, Map<String, Object> stats) {
        String timeRangeDesc = convertTimeRange(timeRange);
        
        switch (dataType.toLowerCase()) {
            case "user":
                return generateUserPrompt(timeRangeDesc, stats);
            case "order":
                return generateOrderPrompt(timeRangeDesc, stats);
            case "shop":
                return generateShopPrompt(timeRangeDesc, stats);
            default:
                throw new IllegalArgumentException("不支持的数据类型: " + dataType);
        }
    }

    /**
     * 转换时间范围为描述文本
     * 
     * @param timeRange 时间范围
     * @return 描述文本
     */
    private static String convertTimeRange(String timeRange) {
        switch (timeRange.toLowerCase()) {
            case "7d":
                return "最近7天";
            case "30d":
                return "最近30天";
            case "90d":
                return "最近90天";
            default:
                return timeRange;
        }
    }
}
