package com.ruoyi.antitheft.service;

import com.ruoyi.antitheft.domain.RiskRuleConfig;

import java.util.List;

/**
 * 风险规则配置 Service 接口
 */
public interface IRiskRuleConfigService {
    /**
     * 根据 ID 查询规则配置
     *
     * @param id 主键ID
     * @return 规则配置
     */
    RiskRuleConfig selectRiskRuleConfigById(Long id);

    /**
     * 查询规则配置列表
     *
     * @param riskRuleConfig 查询条件
     * @return 规则配置列表
     */
    List<RiskRuleConfig> selectRiskRuleConfigList(RiskRuleConfig riskRuleConfig);

    /**
     * 查询启用中的规则配置列表
     *
     * @param userType 用户类型
     * @param meterType 电表类型
     * @return 启用中的规则配置列表
     */
    List<RiskRuleConfig> selectEnabledRiskRuleConfigList(String userType, String meterType);

    /**
     * 新增规则配置
     *
     * @param riskRuleConfig 规则配置
     * @return 影响行数
     */
    int insertRiskRuleConfig(RiskRuleConfig riskRuleConfig);

    /**
     * 修改规则配置
     *
     * @param riskRuleConfig 规则配置
     * @return 影响行数
     */
    int updateRiskRuleConfig(RiskRuleConfig riskRuleConfig);

    /**
     * 批量删除规则配置
     *
     * @param ids 主键ID数组
     * @return 影响行数
     */
    int deleteRiskRuleConfigByIds(Long[] ids);

    /**
     * 校验规则编号是否唯一
     *
     * @param riskRuleConfig 规则配置
     * @return true 表示唯一，false 表示不唯一
     */
    boolean checkRuleCodeUnique(RiskRuleConfig riskRuleConfig);
}