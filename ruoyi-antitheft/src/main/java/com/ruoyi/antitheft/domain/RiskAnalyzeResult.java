package com.ruoyi.antitheft.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.annotation.Excel.ColumnType;
import com.ruoyi.common.core.domain.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 风险分析结果实体 risk_analyze_result
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class RiskAnalyzeResult extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @Excel(name = "主键ID", cellType = ColumnType.NUMERIC)
    private Long id;

    /** 用户ID */
    @Excel(name = "用户ID")
    private Long userId;

    /** 电表ID */
    @Excel(name = "电表ID")
    private Long meterId;

    /** 分析时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "分析时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date analyzeTime;

    /** 分析的数据日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "数据日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date sampleDate;

    /** 分析类型：MANUAL手动 IMPORT_AUTO导入后自动 BATCH批量 DAILY日分析 */
    @Excel(name = "分析类型", readConverterExp = "MANUAL=手动,IMPORT_AUTO=导入后自动,BATCH=批量,DAILY=日分析")
    private String analyzeType;

    /** 风险分：0-100 */
    @Excel(name = "风险分")
    private Integer riskScore;

    /** 风险等级：NORMAL正常 LOW低风险 MEDIUM中风险 HIGH高风险 */
    @Excel(name = "风险等级", readConverterExp = "NORMAL=正常,LOW=低风险,MEDIUM=中风险,HIGH=高风险")
    private String riskLevel;

    /** 命中规则数量 */
    @Excel(name = "命中规则数量")
    private Integer hitRuleCount;

    /** 主要异常原因 */
    @Excel(name = "主要异常原因")
    private String mainReason;

    /** 处理建议 */
    @Excel(name = "处理建议")
    private String suggestion;

    /** 处理状态：PENDING待处理 CHECKING核查中 CONFIRMED已确认 FALSE_ALARM误报 CLOSED已关闭 */
    @Excel(name = "处理状态", readConverterExp = "PENDING=待处理,CHECKING=核查中,CONFIRMED=已确认,FALSE_ALARM=误报,CLOSED=已关闭")
    private String status;
}
