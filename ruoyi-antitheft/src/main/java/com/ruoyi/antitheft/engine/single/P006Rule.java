package com.ruoyi.antitheft.engine.single;

import com.ruoyi.antitheft.domain.MeterSamplePoint;
import com.ruoyi.antitheft.domain.RiskRuleConfig;
import com.ruoyi.antitheft.domain.UserInfo;
import com.ruoyi.antitheft.domain.dto.AnalyzeContextDTO;
import com.ruoyi.antitheft.domain.dto.RuleHitDetailDTO;
import com.ruoyi.antitheft.engine.AbstractRule;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * P006 个人用电量突降
 *
 * 适用对象：个人用户 / 单相表
 * 监测指标：当日累计电量、历史日均电量
 * 风险分：15分
 * 风险等级建议：低风险
 *
 * 判断条件：
 * 当前已采样点数 ≥ 32 个，且当日累计正向有功电量 < 历史日均电量 × 40%
 *
 * 异常含义：
 * 用户当日用电量相较历史均值大幅下降，可能存在私改接线绕过电表计量、
 * 强磁干扰或其他导致电量少计的异常行为。
 *
 * 处理建议：建议结合用户是否外出、停电、设备故障等情况复核
 *
 * 阈值 JSON 配置示例（存储在 risk_rule_config.threshold_json 字段中）：
 * {
 *   "minPointCount": 32,
 *   "energyRatio": 0.4
 * }
 */
@Component
public class P006Rule extends AbstractRule {

    @Override
    public String getRuleCode() {
        return "P006";
    }

    @Override
    public RuleHitDetailDTO evaluate(AnalyzeContextDTO context, RiskRuleConfig ruleConfig) {
        Map<String, Object> threshold = parseThreshold(ruleConfig.getThresholdJson());

        // 读取阈值，取不到则用默认值
        int minPointCount = getInt(threshold, "minPointCount", 32);
        double energyRatio = getDouble(threshold, "energyRatio", 0.4);

        // 条件1：当前已采样点数 ≥ 32
        List<MeterSamplePoint> points = context.getSamplePoints();
        if (points == null || points.size() < minPointCount) {
            return notHit(ruleConfig);
        }

        // 获取最新采样点
        MeterSamplePoint latestPoint = getLatestPoint(points);
        if (latestPoint == null) {
            return notHit(ruleConfig);
        }

        // 条件2：当日累计正向有功电量 < 历史日均电量 × energyRatio
        BigDecimal totalActiveEnergy = latestPoint.getTotalActiveEnergy();
        if (totalActiveEnergy == null) {
            return notHit(ruleConfig);
        }

        UserInfo userInfo = context.getUserInfo();
        if (userInfo == null || userInfo.getHistoryAvgDailyEnergy() == null) {
            return notHit(ruleConfig);
        }

        double totalActiveVal = totalActiveEnergy.doubleValue();
        double historyAvg = userInfo.getHistoryAvgDailyEnergy().doubleValue();
        double threshold40 = historyAvg * energyRatio;

        if (totalActiveVal < threshold40) {
            String actualValue = String.format("第%d点[当日累计电量:%.4fkWh, 历史日均:%.4fkWh, 40%%阈值:%.4fkWh]",
                    latestPoint.getPointIndex(), totalActiveVal, historyAvg, threshold40);
            String thresholdValue = String.format("采样点数>=%d个，当日电量<历史日均×%.0f%%（%.4fkWh）",
                    minPointCount, energyRatio * 100, threshold40);
            return hit(ruleConfig,
                    String.format("已采样%d个点，当日累计电量%.4fkWh < 历史日均%.4fkWh × %.0f%% = %.4fkWh",
                            points.size(), totalActiveVal, historyAvg, energyRatio * 100, threshold40),
                    actualValue,
                    thresholdValue,
                    latestPoint.getPointIndex());
        }

        // 未命中
        return notHit(ruleConfig);
    }
}
