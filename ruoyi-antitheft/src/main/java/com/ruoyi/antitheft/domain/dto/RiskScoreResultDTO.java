package com.ruoyi.antitheft.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 窃电风险综合评估结果 - 由规则引擎汇总所有命中规则后生成
 *
 * 【设计目的】
 *   封装规则引擎对单个电表执行全部规则后的综合评估结果，
 *   包含最终的风险总分、风险等级、命中规则数量、主要原因和处理建议。
 *
 * 【生成流程】
 *   1. RuleEngineService.analyze() 遍历所有启用的规则，执行 evaluate() 得到 RuleHitDetail 列表
 *   2. RiskScoreCalculator.calculate() 汇总所有命中规则（hit=true），计算总分和等级
 *   3. 生成 RiskScoreResult 对象返回给上层服务
 *
 * 【数据持久化】
 *   上层服务收到 RiskScoreResult 后，会将其中的数据写入以下表：
 *   - risk_analyze_result 表：存储总分、等级、主要原因、建议等汇总信息
 *   - risk_hit_rule 表：存储 hitDetails 中每条命中的规则明细（一对多关系）
 *   - user_info 表：更新 current_risk_score 和 current_risk_level 字段，便于快速查询用户当前风险状态
 *
 * 【风险等级映射】
 *   - NORMAL（正常）：0-29分，无需特殊处理
 *   - LOW（低风险）：30-59分，建议持续关注
 *   - MEDIUM（中风险）：60-79分，建议安排现场核查
 *   - HIGH（高风险）：80-100分，建议立即处理
 *
 * @author antitheft-module
 * @see com.ruoyi.antitheft.engine.RiskScoreCalculator#calculate(List)
 * @see com.ruoyi.antitheft.engine.RuleEngineService#analyze(AnalyzeContextDTO)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RiskScoreResultDTO {

    /**
     * 综合风险分（0-100）
     *
     * 计算规则：
     *   1. 将所有命中规则（hit=true）的 ruleScore 求和
     *   2. 总分上限截断为 100，下限为 0
     *   3. 例如：P001(25分) + P002(30分) = 55分
     *
     * 分数越高表示窃电风险越大，用于：
     *   - 映射风险等级（通过 UserRiskLevelEnums.fromScore()）
     *   - 排序和筛选高风险用户
     *   - 前端风险仪表盘展示
     */
    private Integer totalScore;

    /**
     * 风险等级编码
     *
     * 取值范围：
     *   - "NORMAL"  ：正常（0-29分）
     *   - "LOW"     ：低风险（30-59分）
     *   - "MEDIUM"  ：中风险（60-79分）
     *   - "HIGH"    ：高风险（80-100分）
     *
     * 由 UserRiskLevelEnums.fromScore(totalScore) 自动映射，
     * 存储在 user_info.current_risk_level 字段，便于按等级筛选用户。
     *
     * @see com.ruoyi.antitheft.enums.UserRiskLevelEnums
     */
    private String riskLevel;

    /**
     * 命中规则数量
     *
     * 表示本次分析中有多少条规则被触发（hit=true）。
     * 用于：
     *   - 前端展示"命中X条规则"
     *   - 辅助判断风险严重程度（命中规则越多，风险越高）
     *   - 统计分析（如平均命中规则数、命中率等）
     */
    private Integer hitRuleCount;

    /**
     * 主要异常原因描述
     *
     * 取得分最高的前3条规则的名称拼接，格式如：
     *   "零火线电流异常(25分)、失压检测(30分)、开表盖检测(20分)"
     *
     * 用于：
     *   - 前端风险卡片展示，让用户快速了解主要异常
     *   - 短信/邮件通知的摘要内容
     *   - 如果无命中规则，显示"暂无明显异常"
     */
    private String mainReason;

    /**
     * 处理建议
     *
     * 取得分最高的那条规则的 hitReason（命中原因），
     * 该字段在规则实现类中通过 hit() 方法传入，通常包含具体的异常数值和判断依据。
     *
     * 例如："最近4个采样点中3个点零火线电流异常，建议核查接线"
     *
     * 用于：
     *   - 前端"处理建议"字段展示
     *   - 工单系统自动生成任务描述
     *   - 如果无命中规则，显示"暂无明显异常"
     */
    private String suggestion;

    /**
     * 所有命中规则的明细列表
     *
     * 只包含 hit=true 的规则，每条记录包含：
     *   - 规则编号、名称、类别、分值
     *   - 命中原因、实际值、阈值
     *   - 命中的采样点序号
     *
     * 用于：
     *   - 写入 risk_hit_rule 表（一对多关系）
     *   - 前端"分析结果详情"页面展示完整的命中规则列表
     *   - 导出分析报告
     *
     * @see RuleHitDetailDTO
     */
    private List<RuleHitDetailDTO> hitDetails;
}
