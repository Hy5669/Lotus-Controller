package com.lotus.system.service;

/**
 * AI数据摘要服务接口
 * 
 * @author lotus
 */
public interface IAiSummaryService {

    /**
     * 生成数据摘要
     * 
     * @param dataType 数据类型(user/order/shop)
     * @param timeRange 时间范围(7d/30d/90d)
     * @return 摘要文本
     */
    String generateSummary(String dataType, String timeRange);
}
