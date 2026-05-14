package com.ruoyi.antitheft.engine.single;

import com.ruoyi.antitheft.domain.MeterSamplePoint;
import com.ruoyi.antitheft.domain.RiskRuleConfig;
import com.ruoyi.antitheft.domain.dto.AnalyzeContextDTO;
import com.ruoyi.antitheft.domain.dto.RuleHitDetailDTO;
import com.ruoyi.antitheft.engine.AbstractRule;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * P001 零火线电流异常（滑窗判断）
 *
 * 适用对象：个人用户 / 单相表
 * 监测指标：火线电流、零线电流
 * 风险分：25分
 * 风险等级建议：低风险
 *
 * 判断条件（滑窗模式）：
 *   在最近 windowSize（默认4）个采样点中，至少 minHitPoints（默认3）个点同时满足以下三个条件：
 *     条件1：火线电流 > minLiveCurrent（默认 1.0A），表示有明显负载
 *     条件2：零线电流 - 火线电流 > neutralLiveDiff（默认 0.5A），零线电流明显偏高
 *     条件3：零线电流 / 火线电流 > neutralLiveRatio（默认 1.3），零火线比值异常
 *
 *   三个条件全部满足才算该采样点命中。多点命中说明并非偶发波动，而是持续存在分流现象。
 *
 * 异常含义：
 *   零线电流远大于火线电流，可能存在异常接线或电流分流，是窃电的常见特征之一。
 *
 * 处理建议：建议持续观察零火线电流变化，核查是否存在异常接线或分流。
 *
 * 阈值 JSON 配置示例（存储在 risk_rule_config.threshold_json 字段中）：
 *   {
 *     "minLiveCurrent": 1.0,
 *     "neutralLiveDiff": 0.5,
 *     "neutralLiveRatio": 1.3,
 *     "minHitPoints": 3,
 *     "windowSize": 4
 *   }
 */
@Component
public class P001Rule extends AbstractRule {

    @Override
    public String getRuleCode() {
        return "P001";
    }

    @Override
    public RuleHitDetailDTO evaluate(AnalyzeContextDTO context, RiskRuleConfig ruleConfig) {
        Map<String, Object> threshold = parseThreshold(ruleConfig.getThresholdJson());

        // 读取阈值，取不到则用默认值
        double minLiveCurrent = getDouble(threshold, "minLiveCurrent", 1.0);
        double neutralLiveDiff = getDouble(threshold, "neutralLiveDiff", 0.5);
        double neutralLiveRatio = getDouble(threshold, "neutralLiveRatio", 1.3);
        int minHitPoints = getInt(threshold, "minHitPoints", 3);
        int windowSize = getInt(threshold, "windowSize", 4);

        // 取最近 windowSize 个采样点
        List<MeterSamplePoint> window = getLatestPoints(context.getSamplePoints(), windowSize);
        if (window.isEmpty()) {
            return notHit(ruleConfig);
        }

        // 逐点判断
        int hitCount = 0;
        Integer lastHitPointIndex = null;
        StringBuilder actualDesc = new StringBuilder();

        for (MeterSamplePoint point : window) {
            BigDecimal live = point.getLiveCurrent();
            BigDecimal neutral = point.getNeutralCurrent();

            if (live == null || neutral == null) {
                continue;
            }

            double liveVal = live.doubleValue();
            double neutralVal = neutral.doubleValue();

            // 三个条件都满足才算该点命中
            boolean cond1 = liveVal > minLiveCurrent;
            boolean cond2 = (neutralVal - liveVal) > neutralLiveDiff;
            boolean cond3 = liveVal > 0 && (neutralVal / liveVal) > neutralLiveRatio;

            if (cond1 && cond2 && cond3) {
                hitCount++;
                lastHitPointIndex = point.getPointIndex();
                actualDesc.append(String.format("点%d[火线=%.2fA,零线=%.2fA] ",
                        point.getPointIndex(), liveVal, neutralVal));
            }
        }

        if (hitCount >= minHitPoints) {
            String thresholdDesc = String.format("窗口%d点中≥%d点: 火线>%.1fA, 零-火>%.1fA, 零/火>%.1f",
                    windowSize, minHitPoints, minLiveCurrent, neutralLiveDiff, neutralLiveRatio);
            return hit(ruleConfig,
                    String.format("最近%d个采样点中%d个点零火线电流异常", windowSize, hitCount),
                    actualDesc.toString().trim(),
                    thresholdDesc,
                    lastHitPointIndex);
        }

        return notHit(ruleConfig);
    }
}
