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
 * B006 功率因数异常
 * 判断条件：最近4个采样点中，至少3个点满足：
 *   ① 本周期正向有功电量 > 0.05kWh
 *   ② 功率因数 > 0 且功率因数 < 0.75
 */
@Component
public class B006Rule extends AbstractRule {

    @Override
    public String getRuleCode() {
        return "B006";
    }

    @Override
    public RuleHitDetailDTO evaluate(AnalyzeContextDTO context, RiskRuleConfig ruleConfig) {
        // 1. 解析阈值配置
        Map<String, Object> threshold = parseThreshold(ruleConfig.getThresholdJson());

        // 最近多少个采样点，默认 4 个
        int recentPointsCount = getInt(threshold, "recentPointsCount", 4);
        // 最少需要满足条件的点数，默认 3 个
        int minQualifiedPoints = getInt(threshold, "minQualifiedPoints", 3);
        // 有功电量阈值，默认 0.05 kWh
        double minActiveEnergy = getDouble(threshold, "minActiveEnergy", 0.05);
        // 功率因数下限，默认 0
        double minPowerFactor = getDouble(threshold, "minPowerFactor", 0.0);
        // 功率因数上限，默认 0.75
        double maxPowerFactor = getDouble(threshold, "maxPowerFactor", 0.75);

        // 2. 获取采样点数据
        List<MeterSamplePoint> samplePoints = context.getSamplePoints();
        if (samplePoints == null || samplePoints.isEmpty()) {
            return notHit(ruleConfig);
        }

        // 3. 只取最近的 N 个采样点
        int totalPoints = samplePoints.size();
        int startIndex = Math.max(0, totalPoints - recentPointsCount);
        List<MeterSamplePoint> recentPoints = samplePoints.subList(startIndex, totalPoints);

        // 4. 统计满足条件的采样点数量
        int qualifiedCount = 0;
        for (MeterSamplePoint point : recentPoints) {
            if (isPowerFactorAbnormal(point, minActiveEnergy, minPowerFactor, maxPowerFactor)) {
                qualifiedCount++;
            }
        }

        // 5. 判断是否命中
        if (qualifiedCount >= minQualifiedPoints) {
            return hit(ruleConfig,
                    String.format("最近%d个采样点中%d个点功率因数异常(阈值%d个)，正向有功电量>%.2fkWh且功率因数在(%.2f, %.2f)区间内",
                            recentPointsCount, qualifiedCount, minQualifiedPoints,
                            minActiveEnergy, minPowerFactor, maxPowerFactor),
                    String.format("异常点数=%d/%d", qualifiedCount, recentPointsCount),
                    String.format("至少%d个点满足: 有功电量>%.2fkWh 且 功率因数<%.2f",
                            minQualifiedPoints, minActiveEnergy, maxPowerFactor),
                    null);
        }

        return notHit(ruleConfig);
    }

    /**
     * 判断单个采样点的功率因数是否异常
     *
     * @param point 采样点数据
     * @param minActiveEnergy 有功电量阈值
     * @param minPowerFactor 功率因数下限
     * @param maxPowerFactor 功率因数上限
     * @return true: 功率因数异常; false: 功率因数正常
     */
    private boolean isPowerFactorAbnormal(MeterSamplePoint point,
                                          double minActiveEnergy,
                                          double minPowerFactor,
                                          double maxPowerFactor) {
        // 获取有功电量和功率因数
        BigDecimal forwardActiveEnergy = point.getActiveEnergy();
        BigDecimal powerFactor = point.getPowerFactor();

        // 如果数据为空，无法判断
        if (forwardActiveEnergy == null || powerFactor == null) {
            return false;
        }

        double energyVal = forwardActiveEnergy.doubleValue();
        double pfVal = powerFactor.doubleValue();

        // 条件①：本周期正向有功电量 > 阈值（如 0.05 kWh）
        if (energyVal <= minActiveEnergy) {
            return false;
        }

        // 条件②：功率因数 > 0 且功率因数 < 0.75（异常区间）
        // 正常区间应该是 0.75~1，异常是 <0.75
         return  pfVal > minPowerFactor && pfVal < maxPowerFactor;
    }

}