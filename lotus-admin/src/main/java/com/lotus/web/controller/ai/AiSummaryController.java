package com.lotus.web.controller.ai;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.lotus.common.core.controller.BaseController;
import com.lotus.common.core.domain.AjaxResult;
import com.lotus.system.service.IAiSummaryService;

/**
 * AI数据摘要控制器
 * 
 * @author lotus
 */
@RestController
@RequestMapping("/ai/summary")
public class AiSummaryController extends BaseController {

    private static final Logger log = LoggerFactory.getLogger(AiSummaryController.class);

    @Autowired
    private IAiSummaryService aiSummaryService;

    /**
     * 获取数据摘要
     * 
     * @param dataType 数据类型(user/order/shop)
     * @param timeRange 时间范围(7d/30d/90d)，默认7d
     * @return 摘要文本
     */
    @GetMapping("/{dataType}")
    public AjaxResult getSummary(
            @PathVariable String dataType,
            @RequestParam(value = "timeRange", defaultValue = "7d") String timeRange) {
        
        try {
            log.info("请求AI数据摘要: dataType={}, timeRange={}", dataType, timeRange);
            
            String summary = aiSummaryService.generateSummary(dataType, timeRange);
            
            if (summary == null || summary.isEmpty()) {
                return AjaxResult.error("生成摘要失败");
            }
            
            return AjaxResult.success(summary);
        } catch (IllegalArgumentException e) {
            log.warn("参数校验失败: {}", e.getMessage());
            return AjaxResult.error(400, e.getMessage());
        } catch (Exception e) {
            log.error("生成AI摘要异常", e);
            return AjaxResult.error("生成摘要异常，请稍后重试");
        }
    }
}
