package com.ruoyi.antitheft.engine;

import com.ruoyi.antitheft.domain.dto.RuleHitDetailDTO;
import com.ruoyi.antitheft.domain.dto.RiskScoreResultDTO;
import com.ruoyi.antitheft.enums.UserRiskLevelEnums;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 风险评分汇总器
 *
 * 负责将所有命中规则的 ruleScore 进行汇总计算，生成最终的综合风险评估结果。
 *
 * 计算逻辑：
 *   1. 从全部规则执行结果中筛选出 hit=true 的命中规则
 *   2. 将所有命中规则的 ruleScore 求和（如 P001=25 + P002=30 = 55）
 *   3. 总分上限截断为 100（不会超过 100），下限为 0
 *   4. 按分数区间映射风险等级：
 *        0-29   -> NORMAL（正常）
 *        30-59  -> LOW（低风险）
 *        60-79  -> MEDIUM（中风险）
 *        80-100 -> HIGH（高风险）
 *   5. 拼接主要异常原因（取得分最高的前3条规则名称）
 *   6. 生成处理建议（取得分最高的规则的命中原因）
 *
 * 独立成类的原因：评分逻辑后续可能调整（如引入权重、衰减系数等），
 * 不应与引擎编排逻辑耦合。
 */
@Component
public class RiskScoreCalculator {

    /**
     * 汇总命中规则，计算综合风险分和等级。
     *
     * 入参包含所有规则的执行结果（命中和未命中都有），本方法只统计 hit=true 的部分。
     * 返回结果中的 hitDetails 只包含命中的规则明细，用于后续写入 risk_hit_rule 表。
     *
     * @param allDetails 所有规则的执行结果列表（包含命中和未命中）
     * @return 综合风险评估结果，包含总分、等级、命中规则数、主要原因、处理建议、命中明细列表
     */
    public RiskScoreResultDTO calculate(List<RuleHitDetailDTO> allDetails) {
        // 筛选命中的规则
        List<RuleHitDetailDTO> hitDetails = allDetails.stream()
                .filter(RuleHitDetailDTO::isHit)
                .collect(Collectors.toList());

        // 求和并截断为 0-100
        int totalScore = hitDetails.stream()
                .mapToInt(RuleHitDetailDTO::getRuleScore)
                .sum();
        totalScore = Math.min(100, Math.max(0, totalScore));

        // 映射风险等级
        UserRiskLevelEnums level = UserRiskLevelEnums.fromScore(totalScore);

        // 主要原因：取得分最高的规则名称拼接（最多3条）
        String mainReason = hitDetails.stream()
                .sorted(Comparator.comparingInt(RuleHitDetailDTO::getRuleScore).reversed())
                .limit(3)
                .map(d -> d.getRuleName() + "(" + d.getRuleScore() + "分)")
                .collect(Collectors.joining("、"));

        // 处理建议：取得分最高的规则命中原因
        String suggestion = hitDetails.stream()
                .max(Comparator.comparingInt(RuleHitDetailDTO::getRuleScore))
                .map(RuleHitDetailDTO::getHitReason)
                .orElse("暂无明显异常");

        return RiskScoreResultDTO.builder()
                .totalScore(totalScore)
                .riskLevel(level.getCode())
                .hitRuleCount(hitDetails.size())
                .mainReason(mainReason.isEmpty() ? "暂无明显异常" : mainReason)
                .suggestion(suggestion)
                .hitDetails(hitDetails)
                .build();
    }
}
