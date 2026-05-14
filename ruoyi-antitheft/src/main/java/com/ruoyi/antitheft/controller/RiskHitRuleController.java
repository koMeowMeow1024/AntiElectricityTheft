package com.ruoyi.antitheft.controller;

import com.ruoyi.antitheft.domain.RiskHitRule;
import com.ruoyi.antitheft.service.IRiskHitRuleService;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.text.Convert;
import com.ruoyi.common.enums.BusinessType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 命中规则明细管理
 *
 * @author Bernice
 * @date 2026-05-14
 */
@RestController
@RequestMapping("/antitheft/riskHitRule")
public class RiskHitRuleController extends BaseController {

    @Autowired
    private IRiskHitRuleService riskHitRuleService;

    /**
     * 条件查询命中规则明细
     */
    @PreAuthorize("@ss.hasPermi('antitheft:riskHitRule:list')")
    @GetMapping("/list")
    public TableDataInfo list(RiskHitRule riskHitRule) {
        startPage();
        List<RiskHitRule> list = riskHitRuleService.selectRiskHitRuleList(riskHitRule);
        return getDataTable(list);
    }

    /**
     * 根据ID查询命中规则明细详情
     */
    @PreAuthorize("@ss.hasPermi('antitheft:riskHitRule:query')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) {
        return success(riskHitRuleService.selectRiskHitRuleById(id));
    }

    /**
     * 新增命中规则明细
     */
    @PreAuthorize("@ss.hasPermi('antitheft:riskHitRule:add')")
    @Log(title = "命中规则明细", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody RiskHitRule riskHitRule) {
        return toAjax(riskHitRuleService.insertRiskHitRule(riskHitRule));
    }

    /**
     * 修改命中规则明细
     */
    @PreAuthorize("@ss.hasPermi('antitheft:riskHitRule:edit')")
    @Log(title = "命中规则明细", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody RiskHitRule riskHitRule) {
        return toAjax(riskHitRuleService.updateRiskHitRule(riskHitRule));
    }

    /**
     * 批量删除命中规则明细
     */
    @PreAuthorize("@ss.hasPermi('antitheft:riskHitRule:remove')")
    @Log(title = "命中规则明细", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(riskHitRuleService.deleteRiskHitRuleByIds(ids));
    }
}