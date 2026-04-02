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
import com.lotus.system.domain.Voucher;
import com.lotus.system.service.IVoucherService;
import com.lotus.common.utils.poi.ExcelUtil;
import com.lotus.common.core.page.TableDataInfo;

/**
 * 优惠券Controller
 * 
 * @author hy
 * @date 2026-03-27
 */
@RestController
@RequestMapping("/dianping/voucher")
public class VoucherController extends BaseController
{
    @Autowired
    private IVoucherService VoucherService;

    /**
     * 查询优惠券列表
     */
    @PreAuthorize("@ss.hasPermi('dianping:voucher:list')")
    @GetMapping("/list")
    public TableDataInfo list(Voucher voucher)
    {
        startPage();
        List<Voucher> list = VoucherService.selectVoucherList(voucher);
        return getDataTable(list);
    }

    /**
     * 导出优惠券列表
     */
    @PreAuthorize("@ss.hasPermi('dianping:voucher:export')")
    @Log(title = "优惠券", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, Voucher voucher)
    {
        List<Voucher> list = VoucherService.selectVoucherList(voucher);
        ExcelUtil<Voucher> util = new ExcelUtil<Voucher>(Voucher.class);
        util.exportExcel(response, list, "优惠券数据");
    }

    /**
     * 获取优惠券详细信息
     */
    @PreAuthorize("@ss.hasPermi('dianping:voucher:query')")
    @GetMapping(value = "/{voucherId}")
    public AjaxResult getInfo(@PathVariable("voucherId") Long voucherId)
    {
        return success(VoucherService.selectVoucherByVoucherId(voucherId));
    }

    /**
     * 新增优惠券
     */
    @PreAuthorize("@ss.hasPermi('dianping:voucher:add')")
    @Log(title = "优惠券", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody Voucher voucher)
    {
        return toAjax(VoucherService.insertVoucher(voucher));
    }

    /**
     * 新增秒杀券（同时写入主表和秒杀扩展表）
     */
    @PreAuthorize("@ss.hasPermi('dianping:voucher:add')")
    @Log(title = "秒杀券", businessType = BusinessType.INSERT)
    @PostMapping("/seckill")
    public AjaxResult addSeckill(@RequestBody Voucher voucher)
    {
        return toAjax(VoucherService.addSeckillVoucher(voucher));
    }

    /**
     * 秒杀抢购（登录用户）
     */
    @PostMapping("/seckill/{voucherId}")
    public AjaxResult seckill(@PathVariable("voucherId") Long voucherId)
    {
        return VoucherService.seckillVoucher(voucherId);
    }

    /**
     * 修改优惠券
     */
    @PreAuthorize("@ss.hasPermi('dianping:voucher:edit')")
    @Log(title = "优惠券", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody Voucher voucher)
    {
        return toAjax(VoucherService.updateVoucher(voucher));
    }

    /**
     * 删除优惠券
     */
    @PreAuthorize("@ss.hasPermi('dianping:voucher:remove')")
    @Log(title = "优惠券", businessType = BusinessType.DELETE)
	@DeleteMapping("/{voucherIds}")
    public AjaxResult remove(@PathVariable Long[] voucherIds)
    {
        return toAjax(VoucherService.deleteVoucherByVoucherIds(voucherIds));
    }
}
