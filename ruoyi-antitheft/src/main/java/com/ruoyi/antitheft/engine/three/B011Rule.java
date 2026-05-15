package com.ruoyi.antitheft.engine.three;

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
 * B011 三相电流反向
 * 判断条件：当天已采样点数 ≥ 16 个，且电流为负值的采样点数量 / 已采样点数量 > 60%
 */
@Component
public class B011Rule extends AbstractRule {

    @Override
    public String getRuleCode() {
        return "B011";
    }

    @Override
    public RuleHitDetailDTO evaluate(AnalyzeContextDTO context, RiskRuleConfig ruleConfig) {
        Map<String, Object> threshold = parseThreshold(ruleConfig.getThresholdJson());

        int minSamplePoints = getInt(threshold, "minSamplePoints", 16);
        double negativeRatioThreshold = getDouble(threshold, "negativeRatioThreshold", 0.6);

        List<MeterSamplePoint> samplePoints = context.getSamplePoints();
        if (samplePoints == null || samplePoints.size() < minSamplePoints) {
            return notHit(ruleConfig);
        }

        int totalPoints = samplePoints.size();
        int negativeCount = 0;

        for (MeterSamplePoint point : samplePoints) {
            if (hasNegativeCurrent(point)) {
                negativeCount++;
            }
        }

        double negativeRatio = (double) negativeCount / totalPoints;

        if (negativeRatio > negativeRatioThreshold) {
            return hit(ruleConfig,
                    String.format("当日%d个采样点中%d个点电流为负(%.1f%%)，超过阈值%.0f%%",
                            totalPoints, negativeCount, negativeRatio * 100, negativeRatioThreshold * 100),
                    String.format("负电流点数=%d/%d, 占比=%.1f%%", negativeCount, totalPoints, negativeRatio * 100),
                    String.format("采样点≥%d且负电流占比>%.0f%%", minSamplePoints, negativeRatioThreshold * 100),
                    null);
        }

        return notHit(ruleConfig);
    }

    /**
     * 判断某个采样点是否存在任一相电流为负值
     */
    private boolean hasNegativeCurrent(MeterSamplePoint point) {
        BigDecimal ia = point.getIa();
        BigDecimal ib = point.getIb();
        BigDecimal ic = point.getIc();

        return (ia != null && ia.compareTo(BigDecimal.ZERO) < 0)
                || (ib != null && ib.compareTo(BigDecimal.ZERO) < 0)
                || (ic != null && ic.compareTo(BigDecimal.ZERO) < 0);
    }
}
