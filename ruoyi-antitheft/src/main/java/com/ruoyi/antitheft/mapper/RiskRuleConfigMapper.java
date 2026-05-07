package com.ruoyi.antitheft.mapper;

import com.ruoyi.antitheft.domain.RiskRuleConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 风险规则配置 Mapper
 */
@Mapper
public interface RiskRuleConfigMapper {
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
     * 根据规则编号查询规则配置
     *
     * @param ruleCode 规则编号
     * @return 规则配置
     */
    RiskRuleConfig selectRiskRuleConfigByRuleCode(String ruleCode);

    /**
     * 查询启用中的规则配置列表
     *
     * @param userType 用户类型
     * @param meterType 电表类型
     * @return 启用中的规则配置列表
     */
    List<RiskRuleConfig> selectEnabledRiskRuleConfigList(@Param("userType") String userType,
                                                         @Param("meterType") String meterType);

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
     * 根据 ID 删除规则配置
     *
     * @param id 主键ID
     * @return 影响行数
     */
    int deleteRiskRuleConfigById(Long id);

    /**
     * 批量删除规则配置
     *
     * @param ids 主键ID数组
     * @return 影响行数
     */
    int deleteRiskRuleConfigByIds(Long[] ids);
}
