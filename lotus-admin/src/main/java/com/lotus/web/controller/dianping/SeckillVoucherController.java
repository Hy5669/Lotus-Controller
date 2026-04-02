package com.lotus.web.controller.dianping;

import java.util.List;
import javax.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.lotus.common.annotation.Log;
import com.lotus.common.core.controller.BaseController;
import com.lotus.common.core.domain.AjaxResult;
import com.lotus.common.enums.BusinessType;
import com.lotus.system.domain.SeckillVoucher;
import com.lotus.system.service.ISeckillVoucherService;
import com.lotus.common.utils.poi.ExcelUtil;
import com.lotus.common.core.page.TableDataInfo;

/**
 * 秒杀优惠券扩展Controller
 * 
 * @author hy
 * @date 2026-03-27
 */
@RestController
@RequestMapping("/dianping/seckill_voucher")
public class SeckillVoucherController extends BaseController
{
    @Autowired
    private ISeckillVoucherService SeckillVoucherService;

    /**
     * 查询秒杀优惠券扩展列表
     */
    @PreAuthorize("@ss.hasPermi('dianping:seckill_voucher:list')")
    @GetMapping("/list")
    public TableDataInfo list(SeckillVoucher seckillVoucher)
    {
        startPage();
        List<SeckillVoucher> list = SeckillVoucherService.selectSeckillVoucherList(seckillVoucher);
        return getDataTable(list);
    }

    /**
     * 导出秒杀优惠券扩展列表
     */
    @PreAuthorize("@ss.hasPermi('dianping:seckill_voucher:export')")
    @Log(title = "秒杀优惠券扩展", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, SeckillVoucher seckillVoucher)
    {
        List<SeckillVoucher> list = SeckillVoucherService.selectSeckillVoucherList(seckillVoucher);
        ExcelUtil<SeckillVoucher> util = new ExcelUtil<SeckillVoucher>(SeckillVoucher.class);
        util.exportExcel(response, list, "秒杀优惠券扩展数据");
    }

    /**
     * 获取秒杀优惠券扩展详细信息
     */
    @PreAuthorize("@ss.hasPermi('dianping:seckill_voucher:query')")
    @GetMapping(value = "/{voucherId}")
    public AjaxResult getInfo(@PathVariable("voucherId") Long voucherId)
    {
        return success(SeckillVoucherService.selectSeckillVoucherByVoucherId(voucherId));
    }

    /**
     * 新增秒杀优惠券扩展
     */
    @PreAuthorize("@ss.hasPermi('dianping:seckill_voucher:add')")
    @Log(title = "秒杀优惠券扩展", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody SeckillVoucher seckillVoucher)
    {
        return toAjax(SeckillVoucherService.insertSeckillVoucher(seckillVoucher));
    }

    /**
     * 修改秒杀优惠券扩展
     */
    @PreAuthorize("@ss.hasPermi('dianping:seckill_voucher:edit')")
    @Log(title = "秒杀优惠券扩展", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody SeckillVoucher seckillVoucher)
    {
        return toAjax(SeckillVoucherService.updateSeckillVoucher(seckillVoucher));
    }

    /**
     * 删除秒杀优惠券扩展
     */
    @PreAuthorize("@ss.hasPermi('dianping:seckill_voucher:remove')")
    @Log(title = "秒杀优惠券扩展", businessType = BusinessType.DELETE)
	@DeleteMapping("/{voucherIds}")
    public AjaxResult remove(@PathVariable Long[] voucherIds)
    {
        return toAjax(SeckillVoucherService.deleteSeckillVoucherByVoucherIds(voucherIds));
    }
}
