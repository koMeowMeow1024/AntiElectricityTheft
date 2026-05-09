package com.ruoyi.antitheft.domain;

import com.ruoyi.common.core.domain.BaseEntity;
import com.ruoyi.common.annotation.Excel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 命中规则明细对象 risk_hit_rule
 *
 * @author Bernice
 * @date 2026-5-9
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class RiskHitRule extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @Excel(name = "主键ID", cellType =Excel.ColumnType.NUMERIC)
    private Long id;

    /** 风险分析结果ID */
    @Excel(name = "风险分析结果ID")
    private Long resultId;

    /** 用户ID */
    @Excel(name = "用户ID")
    private Long userId;

    /** 电表ID */
    @Excel(name = "电表ID")
    private Long meterId;

    /** 规则编号 */
    @Excel(name = "规则编号")
    private String ruleCode;

    /** 规则名称 */
    @Excel(name = "规则名称")
    private String ruleName;

    /** 规则类别 */
    @Excel(name = "规则类别")
    private String ruleCategory;

    /** 该规则风险分 */
    @Excel(name = "该规则风险分")
    private Integer ruleScore;

    /** 命中原因 */
    @Excel(name = "命中原因")
    private String hitReason;

    /** 实际值描述 */
    @Excel(name = "实际值描述")
    private String actualValue;

    /** 阈值描述 */
    @Excel(name = "阈值描述")
    private String thresholdValue;

    /** 命中日期 */
    @Excel(name = "命中日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date sampleDate;

    /** 命中的采样点 */
    @Excel(name = "命中的采样点")
    private Integer pointIndex;
}