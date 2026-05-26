package com.ruoyi.antitheft.engine.three;

import com.ruoyi.antitheft.domain.MeterSamplePoint;
import com.ruoyi.antitheft.domain.RiskRuleConfig;
import com.ruoyi.antitheft.domain.UserInfo;
import com.ruoyi.antitheft.domain.dto.AnalyzeContextDTO;
import com.ruoyi.antitheft.domain.dto.RuleHitDetailDTO;
import com.ruoyi.antitheft.engine.AbstractRule;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * B002 三相电流不平衡
 * 判断条件（最近4个采样点中至少3个点满足）：
 * ① 三相平均电流 > 1A
 * ② 电流不平衡率 > 40%
 * 不平衡率 = max(|某相电流 - 平均电流|) / 平均电流
 */
@Component
public class B002Rule extends AbstractRule {

    @Override
    public String getRuleCode() {
        return "B002";
    }

    @Override
    public RuleHitDetailDTO evaluate(AnalyzeContextDTO context, RiskRuleConfig ruleConfig) {
        // 1. 解析阈值
        Map<String, Object> threshold = parseThreshold(ruleConfig.getThresholdJson());
        int windowSize = getInt(threshold, "windowSize", 4);           // 采样窗口点数，默认4
        int minHitCount = getInt(threshold, "minHitCount", 3);         // 命中所需最少点数，默认3
        double minAvgCurrent = getDouble(threshold, "minAvgCurrent", 1.0);   // 平均电流下限，默认1A
        double maxUnbalanceRate = getDouble(threshold, "maxUnbalanceRate", 0.4); // 不平衡率上限，默认40%

        // 2. 检查用户（可选：判断是否三相表，若无三相数据也视为不符合）
        UserInfo userInfo = context.getUserInfo();
        if (userInfo == null) {
            return notHit(ruleConfig);
        }
        // 可根据实际 UserInfo 中的 meterType 判断，此处略

        // 3. 获取采样点并取最近 windowSize 个点
        List<MeterSamplePoint> samplePoints = context.getSamplePoints();
        if (samplePoints == null || samplePoints.isEmpty()) {
            return notHit(ruleConfig);
        }

        List<MeterSamplePoint> recentPoints = samplePoints.stream()
                .sorted(Comparator.comparing(MeterSamplePoint::getPointIndex).reversed()) // 按点索引降序
                .limit(windowSize)
                .collect(Collectors.toList());

        if (recentPoints.size() < minHitCount) {
            return notHit(ruleConfig); // 不足最小点数，无法满足命中条件
        }

        // 4. 统计满足条件的点数及详情
        List<Integer> hitPointIndexes = new ArrayList<>();
        List<String> pointDetails = new ArrayList<>();

        for (MeterSamplePoint point : recentPoints) {
            BigDecimal ia = point.getIa();
            BigDecimal ib = point.getIb();
            BigDecimal ic = point.getIc();
            if (ia == null || ib == null || ic == null) {
                continue; // 三相数据缺失，该点不满足条件
            }

            double a = ia.doubleValue();
            double b = ib.doubleValue();
            double c = ic.doubleValue();
            double avg = (a + b + c) / 3.0;

            // 条件①：平均电流 > minAvgCurrent
            if (avg <= minAvgCurrent) {
                continue;
            }

            // 条件②：不平衡率 > maxUnbalanceRate
            double maxDeviation = Math.max(Math.abs(a - avg), Math.max(Math.abs(b - avg), Math.abs(c - avg)));
            double unbalanceRate = maxDeviation / avg;
            if (unbalanceRate > maxUnbalanceRate) {
                hitPointIndexes.add(point.getPointIndex());
                pointDetails.add(String.format("点%d: Ia=%.2fA, Ib=%.2fA, Ic=%.2fA, 平均=%.2fA, 不平衡率=%.2f%%",
                        point.getPointIndex(), a, b, c, avg, unbalanceRate * 100));
            }
        }

        // 5. 判断是否命中
        if (hitPointIndexes.size() >= minHitCount) {
            String conditionDesc = String.format("最近%d个点中有%d个满足：平均电流>%.1fA且不平衡率>%.0f%%",
                    recentPoints.size(), hitPointIndexes.size(), minAvgCurrent, maxUnbalanceRate * 100);
            String detail = String.join("；", pointDetails);
            String thresholdInfo = String.format("窗口大小=%d, 最少命中点数=%d, 平均电流阈值=%.2fA, 不平衡率阈值=%.0f%%",
                    windowSize, minHitCount, minAvgCurrent, maxUnbalanceRate * 100);

            return hit(ruleConfig, conditionDesc, detail, thresholdInfo, hitPointIndexes.get(0));
        }

        return notHit(ruleConfig);
    }

    // 辅助方法：从 threshold map 中获取 int 值
    protected int getInt(Map<String, Object> threshold, String key, int defaultValue) {
        Object value = threshold.get(key);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        return defaultValue;
    }
}