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
import com.lotus.system.domain.ShopType;
import com.lotus.system.service.IShopTypeService;
import com.lotus.common.utils.poi.ExcelUtil;
import com.lotus.common.core.page.TableDataInfo;

/**
 * 商户类型Controller
 * 
 * @author lotus
 * @date 2026-03-27
 */
@RestController
@RequestMapping("/dianping/shopType")
public class ShopTypeController extends BaseController
{
    @Autowired
    private IShopTypeService ShopTypeService;

    /**
     * 查询商户类型列表
     */
    @PreAuthorize("@ss.hasPermi('dianping:shopType:list')")
    @GetMapping("/list")
    public TableDataInfo list(ShopType shopType)
    {
        startPage();
        List<ShopType> list = ShopTypeService.selectShopTypeList(shopType);
        return getDataTable(list);
    }

    /**
     * 导出商户类型列表
     */
    @PreAuthorize("@ss.hasPermi('dianping:shopType:export')")
    @Log(title = "商户类型", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, ShopType shopType)
    {
        List<ShopType> list = ShopTypeService.selectShopTypeList(shopType);
        ExcelUtil<ShopType> util = new ExcelUtil<ShopType>(ShopType.class);
        util.exportExcel(response, list, "商户类型数据");
    }

    /**
     * 获取商户类型详细信息
     */
    @PreAuthorize("@ss.hasPermi('dianping:shopType:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(ShopTypeService.selectShopTypeById(id));
    }

    /**
     * 新增商户类型
     */
    @PreAuthorize("@ss.hasPermi('dianping:shopType:add')")
    @Log(title = "商户类型", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ShopType shopType)
    {
        return toAjax(ShopTypeService.insertShopType(shopType));
    }

    /**
     * 修改商户类型
     */
    @PreAuthorize("@ss.hasPermi('dianping:shopType:edit')")
    @Log(title = "商户类型", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ShopType shopType)
    {
        return toAjax(ShopTypeService.updateShopType(shopType));
    }

    /**
     * 删除商户类型
     */
    @PreAuthorize("@ss.hasPermi('dianping:shopType:remove')")
    @Log(title = "商户类型", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(ShopTypeService.deleteShopTypeByIds(ids));
    }
}
