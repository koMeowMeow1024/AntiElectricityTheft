package com.ruoyi.web.controller.antitheft;

import com.ruoyi.antitheft.domain.MeterInfo;
import com.ruoyi.antitheft.service.IMeterInfoService;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.text.Convert;
import com.ruoyi.common.enums.BusinessType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 电表信息管理
 *
 * @author 源吉铃落樱
 * @CreateTime: 2026-05-08
 */
@RestController
@RequestMapping("/antitheft/meter")
public class MeterInfoController extends BaseController {
    @Autowired
    private IMeterInfoService meterInfoService;

    /**
     * 条件查询电表信息
     */
    @PreAuthorize("@ss.hasPermi('antitheft:meter:list')")
    @GetMapping("/list")
    public TableDataInfo list(MeterInfo meterInfo) {
        startPage();
        List<MeterInfo> list = meterInfoService.selectMeterInfoList(meterInfo);
        return getDataTable(list);
    }

    /**
     * 根据ID查询电表信息详情
     */
    @PreAuthorize("@ss.hasPermi('antitheft:meter:query')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) {
        return success(meterInfoService.selectMeterInfoById(id));
    }

    /**
     * 新增电表信息
     */
    @PreAuthorize("@ss.hasPermi('antitheft:meter:add')")
    @Log(title = "电表信息", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody MeterInfo meterInfo) {
        if (!meterInfoService.checkMeterNoUnique(meterInfo)) {
            return error("新增电表失败，电表编号已存在");
        }
        meterInfo.setCreateBy(getUsername());
        return toAjax(meterInfoService.insertMeterInfo(meterInfo));
    }

    /**
     * 修改电表信息
     */
    @PreAuthorize("@ss.hasPermi('antitheft:meter:edit')")
    @Log(title = "电表信息", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody MeterInfo meterInfo) {
        if (!meterInfoService.checkMeterNoUnique(meterInfo)) {
            return error("修改电表失败，电表编号已存在");
        }
        meterInfo.setUpdateBy(getUsername());
        return toAjax(meterInfoService.updateMeterInfo(meterInfo));
    }

    /**
     * 批量删除电表信息
     */
    @PreAuthorize("@ss.hasPermi('antitheft:meter:remove')")
    @Log(title = "电表信息", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable("ids") String ids) {

        return toAjax(meterInfoService.deleteMeterInfoByIds(Convert.toLongArray(ids)));
    }
}