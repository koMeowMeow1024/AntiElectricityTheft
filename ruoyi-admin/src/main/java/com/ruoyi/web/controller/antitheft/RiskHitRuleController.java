package com.ruoyi.web.controller.antitheft;

import com.ruoyi.antitheft.domain.RiskHitRule;
import com.ruoyi.antitheft.service.IRiskHitRuleService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 命中规则明细Controller
 *
 * @author Bernice
 * @date 2026-5-9
 */
@RestController
@RequestMapping("/antitheft/riskHitRule")
public class RiskHitRuleController extends BaseController {

    @Autowired
    private IRiskHitRuleService riskHitRuleService;

    /**
     * 查询命中规则明细列表
     */
    @GetMapping("/list")
    public TableDataInfo list(RiskHitRule riskHitRule) {
        startPage();
        List<RiskHitRule> list = riskHitRuleService.selectRiskHitRuleList(riskHitRule);
        return getDataTable(list);
    }

    /**
     * 根据ID查询命中规则明细
     */
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) {
        return success(riskHitRuleService.selectRiskHitRuleById(id));
    }

    /**
     * 新增命中规则明细
     */
    @PostMapping
    public AjaxResult add(@RequestBody RiskHitRule riskHitRule) {
        return toAjax(riskHitRuleService.insertRiskHitRule(riskHitRule));
    }

    /**
     * 修改命中规则明细
     */
    @PutMapping
    public AjaxResult edit(@RequestBody RiskHitRule riskHitRule) {
        return toAjax(riskHitRuleService.updateRiskHitRule(riskHitRule));
    }

    /**
     * 删除命中规则明细
     */
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(riskHitRuleService.deleteRiskHitRuleByIds(ids));
    }
}