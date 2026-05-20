package com.ruoyi.antitheft.engine.three;

import com.ruoyi.antitheft.domain.MeterSamplePoint;
import com.ruoyi.antitheft.domain.RiskRuleConfig;
import com.ruoyi.antitheft.domain.UserInfo;
import com.ruoyi.antitheft.domain.dto.AnalyzeContextDTO;
import com.ruoyi.antitheft.domain.dto.RuleHitDetailDTO;
import com.ruoyi.antitheft.engine.AbstractRule;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalTime;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * B014 营业时间用电异常偏低
 * 判断条件：当前时间处于营业时间内，最近 4 个采样点平均正向有功电量 < 历史平均每 15 分钟电量 × 50%
 *
 * 历史平均每15分钟电量 = 历史日均电量 / 96
 */
@Component
public class B014Rule extends AbstractRule {

    @Override
    public String getRuleCode() {
        return "B014";
    }

    @Override
    public RuleHitDetailDTO evaluate(AnalyzeContextDTO context, RiskRuleConfig ruleConfig) {
        Map<String, Object> threshold = parseThreshold(ruleConfig.getThresholdJson());

        int windowSize = getInt(threshold, "windowSize", 4);
        double energyRatioThreshold = getDouble(threshold, "energyRatioThreshold", 0.5);

        UserInfo userInfo = context.getUserInfo();
        if (userInfo == null) {
            return notHit(ruleConfig);
        }

        // 检查是否有营业时间配置
        LocalTime businessStart = userInfo.getBusinessStartTime();
        LocalTime businessEnd = userInfo.getBusinessEndTime();
        if (businessStart == null || businessEnd == null) {
            return notHit(ruleConfig);
        }

        // 检查历史日均电量是否存在
        BigDecimal historyAvgDaily = userInfo.getHistoryAvgDailyEnergy();
        if (historyAvgDaily == null || historyAvgDaily.compareTo(BigDecimal.ZERO) <= 0) {
            return notHit(ruleConfig);
        }

        List<MeterSamplePoint> samplePoints = context.getSamplePoints();
        if (samplePoints == null || samplePoints.isEmpty()) {
            return notHit(ruleConfig);
        }

        // 判断最新采样点是否处于营业时间内
        MeterSamplePoint latestPoint = getLatestPoint(samplePoints);
        if (latestPoint == null || !isInBusinessHours(latestPoint.getCollectTime(), businessStart, businessEnd)) {
            return notHit(ruleConfig);
        }

        // 取最近 windowSize 个采样点
        List<MeterSamplePoint> window = getLatestPoints(samplePoints, windowSize);
        if (window.isEmpty()) {
            return notHit(ruleConfig);
        }

        // 计算窗口内平均正向有功电量
        BigDecimal sumEnergy = BigDecimal.ZERO;
        int validCount = 0;
        for (MeterSamplePoint point : window) {
            BigDecimal energy = point.getActiveEnergy();
            if (energy != null) {
                sumEnergy = sumEnergy.add(energy);
                validCount++;
            }
        }

        if (validCount == 0) {
            return notHit(ruleConfig);
        }

        BigDecimal avgEnergy = sumEnergy.divide(BigDecimal.valueOf(validCount), 6, RoundingMode.HALF_UP);

        // 历史平均每15分钟电量 = 历史日均电量 / 96
        BigDecimal historyAvgPer15Min = historyAvgDaily.divide(BigDecimal.valueOf(96), 6, RoundingMode.HALF_UP);

        // 阈值 = 历史平均每15分钟电量 × energyRatioThreshold
        BigDecimal thresholdEnergy = historyAvgPer15Min.multiply(BigDecimal.valueOf(energyRatioThreshold));

        if (avgEnergy.compareTo(thresholdEnergy) < 0) {
            return hit(ruleConfig,
                    String.format("营业时间内最近%d个采样点平均电量%.4fkWh，低于历史均值%.4fkWh的%.0f%%",
                            windowSize, avgEnergy.doubleValue(), historyAvgPer15Min.doubleValue(),
                            energyRatioThreshold * 100),
                    String.format("平均电量=%.4fkWh, 营业时间=%s-%s",
                            avgEnergy.doubleValue(), businessStart, businessEnd),
                    String.format("历史每15分钟均值=%.4fkWh, 阈值=%.0f%%",
                            historyAvgPer15Min.doubleValue(), energyRatioThreshold * 100),
                    latestPoint.getPointIndex());
        }

        return notHit(ruleConfig);
    }

    /**
     * 判断采样时间是否在营业时间范围内
     */
    private boolean isInBusinessHours(Date collectTime, LocalTime businessStart, LocalTime businessEnd) {
        if (collectTime == null) {
            return false;
        }
        Calendar cal = Calendar.getInstance();
        cal.setTime(collectTime);
        LocalTime pointTime = LocalTime.of(cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), cal.get(Calendar.SECOND));

        // 处理跨午夜的营业时间（如 22:00 - 02:00）
        if (businessEnd.isAfter(businessStart)) {
            return !pointTime.isBefore(businessStart) && !pointTime.isAfter(businessEnd);
        } else {
            return !pointTime.isBefore(businessStart) || !pointTime.isAfter(businessEnd);
        }
    }
}
