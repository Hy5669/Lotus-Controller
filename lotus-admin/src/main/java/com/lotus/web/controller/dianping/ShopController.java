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
import com.lotus.system.domain.Shop;
import com.lotus.system.service.IShopService;
import com.lotus.common.utils.poi.ExcelUtil;
import com.lotus.common.core.page.TableDataInfo;

/**
 * 商户管理Controller
 * 
 * @author hy
 * @date 2026-03-27
 */
@RestController
@RequestMapping("/dianping/shop")
public class ShopController extends BaseController
{
    @Autowired
    private IShopService ShopService;

    /**
     * 查询商户管理列表
     */
    @PreAuthorize("@ss.hasPermi('dianping:shop:list')")
    @GetMapping("/list")
    public TableDataInfo list(Shop shop)
    {
        startPage();
        List<Shop> list = ShopService.selectShopList(shop);
        return getDataTable(list);
    }

    /**
     * 导出商户管理列表
     */
    @PreAuthorize("@ss.hasPermi('dianping:shop:export')")
    @Log(title = "商户管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, Shop shop)
    {
        List<Shop> list = ShopService.selectShopList(shop);
        ExcelUtil<Shop> util = new ExcelUtil<Shop>(Shop.class);
        util.exportExcel(response, list, "商户管理数据");
    }

    /**
     * 获取商户管理详细信息
     */
    @GetMapping(value = "/{shopId}")
    public AjaxResult getInfo(@PathVariable("shopId") Long shopId)
    {
        Shop shop = ShopService.selectShopByShopId(shopId);
        if (shop == null)
        {
            return AjaxResult.error("商户不存在");
        }
        return success(shop);
    }

    /**
     * 新增商户管理
     */
    @PreAuthorize("@ss.hasPermi('dianping:shop:add')")
    @Log(title = "商户管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody Shop shop)
    {
        return toAjax(ShopService.insertShop(shop));
    }

    /**
     * 修改商户管理
     */
    @PreAuthorize("@ss.hasPermi('dianping:shop:edit')")
    @Log(title = "商户管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody Shop shop)
    {
        return toAjax(ShopService.updateShop(shop));
    }

    /**
     * 删除商户管理
     */
    @PreAuthorize("@ss.hasPermi('dianping:shop:remove')")
    @Log(title = "商户管理", businessType = BusinessType.DELETE)
	@DeleteMapping("/{shopIds}")
    public AjaxResult remove(@PathVariable Long[] shopIds)
    {
        return toAjax(ShopService.deleteShopByShopIds(shopIds));
    }
}
