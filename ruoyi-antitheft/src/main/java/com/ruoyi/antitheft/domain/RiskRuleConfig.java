package com.ruoyi.antitheft.domain;

import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.annotation.Excel.ColumnType;
import com.ruoyi.common.core.domain.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 风险规则配置实体 risk_rule_config
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class RiskRuleConfig extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @Excel(name = "主键ID", cellType = ColumnType.NUMERIC)
    private Long id;

    /** 规则编号，例如 P001、B001、W001 */
    @Excel(name = "规则编号")
    private String ruleCode;

    /** 规则名称 */
    @Excel(name = "规则名称")
    private String ruleName;

    /** 适用用户类型：PERSONAL个人，BUSINESS商户，ALL全部 */
    @Excel(name = "适用用户类型", readConverterExp = "PERSONAL=个人,BUSINESS=商户,ALL=全部")
    private String userType;

    /** 适用电表类型：SINGLE单相表，THREE三相表，ALL全部 */
    @Excel(name = "适用电表类型", readConverterExp = "SINGLE=单相表,THREE=三相表,ALL=全部")
    private String meterType;

    /** 规则类别 */
    @Excel(name = "规则类别")
    private String ruleCategory;

    /** 命中该规则后的风险分 */
    @Excel(name = "风险分")
    private Integer ruleScore;

    /** 命中该规则建议风险等级：LOW低风险，MEDIUM中风险，HIGH高风险 */
    @Excel(name = "建议风险等级", readConverterExp = "LOW=低风险,MEDIUM=中风险,HIGH=高风险")
    private String riskLevel;

    /** 是否启用：1启用，0停用 */
    @Excel(name = "是否启用", readConverterExp = "1=启用,0=停用")
    private Integer enabled;

    /** 规则判断条件中文描述 */
    @Excel(name = "判断条件")
    private String conditionText;

    /** 阈值 JSON 配置 */
    @Excel(name = "阈值JSON")
    private String thresholdJson;

    /** 命中规则后的处理建议 */
    @Excel(name = "处理建议")
    private String suggestion;
}
