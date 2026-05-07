package com.ruoyi.web.controller.antitheft;

import com.ruoyi.antitheft.domain.RiskRuleConfig;
import com.ruoyi.antitheft.service.IRiskRuleConfigService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 风险规则配置管理
 */
@RestController
@RequestMapping("/antitheft/rule")
public class RiskRuleConfigController extends BaseController {
    @Autowired
    private IRiskRuleConfigService riskRuleConfigService;

    /**
     * 查询规则配置列表
     */
    @PreAuthorize("@ss.hasPermi('antitheft:rule:list')")
    @GetMapping("/list")
    public TableDataInfo list(RiskRuleConfig riskRuleConfig) {
        startPage();
        List<RiskRuleConfig> list = riskRuleConfigService.selectRiskRuleConfigList(riskRuleConfig);
        return getDataTable(list);
    }

    /**
     * 查询启用中的规则列表
     */
    @PreAuthorize("@ss.hasPermi('antitheft:rule:list')")
    @GetMapping("/enabled/list")
    public AjaxResult listEnabled(@RequestParam(required = false) String userType,
                                  @RequestParam(required = false) String meterType) {
        return success(riskRuleConfigService.selectEnabledRiskRuleConfigList(userType, meterType));
    }

    /**
     * 根据ID查询规则配置详情
     */
    @PreAuthorize("@ss.hasPermi('antitheft:rule:query')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) {
        return success(riskRuleConfigService.selectRiskRuleConfigById(id));
    }

    /**
     * 新增规则配置
     */
    @PreAuthorize("@ss.hasPermi('antitheft:rule:add')")
    @Log(title = "风险规则配置", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody RiskRuleConfig riskRuleConfig) {
        if (!riskRuleConfigService.checkRuleCodeUnique(riskRuleConfig)) {
            return error("新增规则配置失败，规则编号已存在");
        }
        riskRuleConfig.setCreateBy(getUsername());
        return toAjax(riskRuleConfigService.insertRiskRuleConfig(riskRuleConfig));
    }

    /**
     * 修改规则配置
     */
    @PreAuthorize("@ss.hasPermi('antitheft:rule:edit')")
    @Log(title = "风险规则配置", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody RiskRuleConfig riskRuleConfig) {
        if (!riskRuleConfigService.checkRuleCodeUnique(riskRuleConfig)) {
            return error("修改规则配置失败，规则编号已存在");
        }
        riskRuleConfig.setUpdateBy(getUsername());
        return toAjax(riskRuleConfigService.updateRiskRuleConfig(riskRuleConfig));
    }

    /**
     * 批量删除规则配置
     */
    @PreAuthorize("@ss.hasPermi('antitheft:rule:remove')")
    @Log(title = "风险规则配置", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(riskRuleConfigService.deleteRiskRuleConfigByIds(ids));
    }
}