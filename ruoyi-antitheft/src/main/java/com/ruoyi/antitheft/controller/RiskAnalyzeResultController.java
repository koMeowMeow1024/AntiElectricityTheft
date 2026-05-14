package com.ruoyi.antitheft.controller;

import com.ruoyi.antitheft.domain.RiskAnalyzeResult;
import com.ruoyi.antitheft.service.IRiskAnalyzeResultService;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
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
 * 风险分析结果管理
 */
@RestController
@RequestMapping("/antitheft/analyzeResult")
public class RiskAnalyzeResultController extends BaseController {
    @Autowired
    private IRiskAnalyzeResultService riskAnalyzeResultService;

    /**
     * 查询风险分析结果列表
     */
    @PreAuthorize("@ss.hasPermi('antitheft:analyzeResult:list')")
    @GetMapping("/list")
    public TableDataInfo list(RiskAnalyzeResult riskAnalyzeResult) {
        startPage();
        List<RiskAnalyzeResult> list = riskAnalyzeResultService.selectRiskAnalyzeResultList(riskAnalyzeResult);
        return getDataTable(list);
    }

    /**
     * 根据ID查询风险分析结果详情
     */
    @PreAuthorize("@ss.hasPermi('antitheft:analyzeResult:query')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) {
        return success(riskAnalyzeResultService.selectRiskAnalyzeResultById(id));
    }

    /**
     * 新增风险分析结果
     */
    @PreAuthorize("@ss.hasPermi('antitheft:analyzeResult:add')")
    @Log(title = "风险分析结果", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody RiskAnalyzeResult riskAnalyzeResult) {
        if (!riskAnalyzeResultService.checkRiskAnalyzeResultUnique(riskAnalyzeResult)) {
            return error("新增分析结果失败，相同电表+日期+分析类型的记录已存在");
        }
        return toAjax(riskAnalyzeResultService.insertRiskAnalyzeResult(riskAnalyzeResult));
    }

    /**
     * 修改风险分析结果
     */
    @PreAuthorize("@ss.hasPermi('antitheft:analyzeResult:edit')")
    @Log(title = "风险分析结果", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody RiskAnalyzeResult riskAnalyzeResult) {
        if (!riskAnalyzeResultService.checkRiskAnalyzeResultUnique(riskAnalyzeResult)) {
            return error("修改分析结果失败，相同电表+日期+分析类型的记录已存在");
        }
        return toAjax(riskAnalyzeResultService.updateRiskAnalyzeResult(riskAnalyzeResult));
    }

    /**
     * 批量删除风险分析结果
     */
    @PreAuthorize("@ss.hasPermi('antitheft:analyzeResult:remove')")
    @Log(title = "风险分析结果", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(riskAnalyzeResultService.deleteRiskAnalyzeResultByIds(ids));
    }
}
