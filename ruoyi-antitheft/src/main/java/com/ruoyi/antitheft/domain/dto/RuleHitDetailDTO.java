package com.ruoyi.antitheft.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 单条规则执行结果 - 记录规则命中或未命中的详细信息
 *
 * 【设计目的】
 *   封装单条规则执行后的判断结果，包含规则基本信息、是否命中、命中原因、实际值和阈值等。
 *   每执行一条规则就会产生一个 RuleHitDetail 对象，无论命中与否。
 *
 * 【生成方式】
 *   由 AbstractRule 的子类在 evaluate() 方法中，通过以下两个辅助方法构建：
 *   - hit()    : 构建命中结果（hit=true），需传入命中原因、实际值、阈值等
 *   - notHit() : 构建未命中结果（hit=false），只需规则配置信息
 *
 * 【数据流向】
 *   1. RuleEngineService.analyze() 遍历规则，调用 evaluate() 收集所有 RuleHitDetail
 *   2. RiskScoreCalculator.calculate() 筛选 hit=true 的记录计算总分
 *   3. 命中的 RuleHitDetail 写入 risk_hit_rule 表（与 risk_analyze_result 表一对多）
 *   4. 前端「分析结果详情」页面展示命中规则列表
 *
 * 【字段说明】
 *   - 规则基本信息：ruleCode、ruleName、ruleCategory、ruleScore（从 RiskRuleConfig 继承）
 *   - 判断结果：hit（是否命中）
 *   - 命中详情：hitReason、actualValue、thresholdValue、pointIndex（仅命中时有值）
 *   - 时间维度：sampleDate（分析的数据日期）
 *
 * @author antitheft-module
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RuleHitDetailDTO {

    /**
     * 规则编号
     *
     * 唯一标识一条规则，如 "P001"（零火线电流异常）、"B001"（三相失流）。
     * 与 risk_rule_config 表的 rule_code 字段对应。
     * 用于：
     *   - 规则引擎按编号查找对应的实现类
     *   - risk_hit_rule 表的外键关联
     *   - 前端按编号展示规则图标或链接
     */
    private String ruleCode;

    /**
     * 规则名称
     *
     * 规则的中文名称，如 "零火线电流异常"、"失压检测"。
     * 与 risk_rule_config 表的 rule_name 字段对应。
     * 用于：
     *   - 前端展示规则名称（如"命中规则：零火线电流异常"）
     *   - 主要原因拼接（如"零火线电流异常(25分)"）
     *   - 导出报告的列头
     */
    private String ruleName;

    /**
     * 规则类别
     *
     * 规则的分类，如 "电流类"、"电压类"、"事件类"、"功率类"。
     * 与 risk_rule_config 表的 rule_category 字段对应。
     * 用于：
     *   - 前端按类别分组展示规则
     *   - 统计分析（如各类规则的命中率）
     *   - 筛选和过滤
     */
    private String ruleCategory;

    /**
     * 命中后的风险分
     *
     * 该规则命中时贡献的风险分数，如 P001=25分、P002=30分。
     * 与 risk_rule_config 表的 rule_score 字段对应。
     * 用于：
     *   - RiskScoreCalculator 汇总计算总分
     *   - 前端展示各规则的分值
     *   - 按分值排序（高风险规则优先展示）
     */
    private Integer ruleScore;

    /**
     * 是否命中
     *
     * true 表示规则被触发（检测到异常），false 表示规则未触发（正常）。
     * 这是规则执行的核心结果，决定了：
     *   - 该规则的 ruleScore 是否计入总分
     *   - 该记录是否写入 risk_hit_rule 表
     *   - 前端是否展示该规则为"命中"状态
     */
    private boolean hit;

    /**
     * 命中原因描述
     *
     * 用自然语言描述为什么该规则被触发，如：
     *   - "最近4个采样点中3个点零火线电流异常"
     *   - "当前采样点电压低于额定值的30%"
     *   - "当日开表盖次数超过阈值"
     *
     * 由规则实现类在 hit() 方法中传入，用于：
     *   - 前端"命中原因"列展示
     *   - RiskScoreResult.suggestion（取分值最高的规则的 hitReason）
     *   - 工单系统自动生成任务描述
     *   - 短信/邮件通知内容
     *
     * 仅当 hit=true 时有值，hit=false 时为 null。
     */
    private String hitReason;

    /**
     * 实际值描述
     *
     * 记录触发规则的实际数值，格式为人类可读的文本，如：
     *   - "点77[火线=2.50A,零线=4.00A]"
     *   - "电压=150V"
     *   - "开表盖次数=5次"
     *
     * 用于：
     *   - 前端"实际值"列展示，让运维人员了解具体数值
     *   - 与阈值对比，判断异常程度
     *   - 导出报告的数据列
     *
     * 仅当 hit=true 时有值，hit=false 时为 null。
     */
    private String actualValue;

    /**
     * 阈值描述
     *
     * 记录规则的判断阈值，格式为人类可读的文本，如：
     *   - "窗口4点中≥3点: 火线>1.0A, 零-火>0.5A, 零/火>1.3"
     *   - "电压<额定值×30%"
     *   - "开表盖次数>3次/日"
     *
     * 用于：
     *   - 前端"阈值"列展示，让运维人员了解判断标准
     *   - 运维人员可据此调整阈值配置
     *   - 导出报告的数据列
     *
     * 仅当 hit=true 时有值，hit=false 时为 null。
     */
    private String thresholdValue;

    /**
     * 命中的采样点序号
     *
     * 记录触发规则的具体采样点，取值范围 1-96（每15分钟一个点）。
     * 用于：
     *   - 前端在采样点曲线上标记异常点
     *   - 定位具体的异常时间（pointIndex=77 表示 19:15）
     *   - 部分规则（如日统计类规则）可能无此值，为 null
     *
     * 仅当 hit=true 时有值，hit=false 时为 null。
     */
    private Integer pointIndex;

    /**
     * 分析的数据日期
     *
     * 表示本次分析针对哪一天的数据，格式为 yyyy-MM-dd。
     * 由 RuleEngineService.analyze() 在执行完规则后统一设置。
     * 用于：
     *   - risk_hit_rule 表的 sample_date 字段
     *   - 按日期查询分析结果
     *   - 前端展示分析日期
     */
    private Date sampleDate;

    public String getDetail() {
        StringBuilder sb = new StringBuilder();
        if (hitReason != null) sb.append("原因: ").append(hitReason).append("; ");
        if (actualValue != null) sb.append("实际值: ").append(actualValue).append("; ");
        if (thresholdValue != null) sb.append("阈值: ").append(thresholdValue);
        return sb.toString();
    }
}
