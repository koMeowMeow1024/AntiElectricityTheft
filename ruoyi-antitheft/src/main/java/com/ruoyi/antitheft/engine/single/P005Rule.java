package com.ruoyi.antitheft.engine.single;

import com.ruoyi.antitheft.domain.MeterSamplePoint;
import com.ruoyi.antitheft.domain.RiskRuleConfig;
import com.ruoyi.antitheft.domain.dto.AnalyzeContextDTO;
import com.ruoyi.antitheft.domain.dto.RuleHitDetailDTO;
import com.ruoyi.antitheft.engine.AbstractRule;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Map;

/**
 * P005 单相电流反向 / 反向电量异常
 *
 * 适用对象：个人用户 / 单相表
 * 监测指标：正向有功电量、反向有功电量
 * 风险分：30分
 * 风险等级建议：中风险
 *
 * 判断条件（单点）：
 * 当前采样点同时满足以下两个条件：
 * 条件1：当日累计正向有功电量 < 0.5kWh
 * 条件2：当日累计反向有功电量 > 0.5kWh
 *
 * 异常含义：
 * 当日正向用电量极低，但反向电量偏高，表明电流方向异常或电表存在反接线情况，
 * 可能导致电量计量偏少甚至反转，存在计量欺诈风险。
 *
 * 处理建议：建议核查电流方向、电表接线方向、是否存在反接线情况
 *
 * 阈值 JSON 配置示例（存储在 risk_rule_config.threshold_json 字段中）：
 * {
 *   "maxTotalActiveEnergy": 0.5,
 *   "minTotalReverseEnergy": 0.5
 * }
 */
@Component
public class P005Rule extends AbstractRule {

    @Override
    public String getRuleCode() {
        return "P005";
    }

    @Override
    public RuleHitDetailDTO evaluate(AnalyzeContextDTO context, RiskRuleConfig ruleConfig) {
        Map<String, Object> threshold = parseThreshold(ruleConfig.getThresholdJson());

        // 读取阈值，取不到则用默认值
        double maxTotalActiveEnergy = getDouble(threshold, "maxTotalActiveEnergy", 0.5);
        double minTotalReverseEnergy = getDouble(threshold, "minTotalReverseEnergy", 0.5);

        // 获取最新采样点
        MeterSamplePoint samplePoint = getLatestPoint(context.getSamplePoints());
        if (samplePoint == null) {
            return notHit(ruleConfig);
        }

        BigDecimal totalActiveEnergy = samplePoint.getTotalActiveEnergy();   // 当日累计正向有功电量
        BigDecimal totalReverseEnergy = samplePoint.getTotalReverseEnergy(); // 当日累计反向有功电量

        if (totalActiveEnergy == null || totalReverseEnergy == null) {
            return notHit(ruleConfig);
        }

        double totalActiveVal = totalActiveEnergy.doubleValue();
        double totalReverseVal = totalReverseEnergy.doubleValue();

        // 条件判断：正向电量 < 阈值 且 反向电量 > 阈值
        if (totalActiveVal < maxTotalActiveEnergy && totalReverseVal > minTotalReverseEnergy) {
            String actualValue = String.format("第%d点[当日正向电量:%.4fkWh, 当日反向电量:%.4fkWh]",
                    samplePoint.getPointIndex(), totalActiveVal, totalReverseVal);
            String thresholdValue = String.format("当日正向电量<%.4fkWh, 当日反向电量>%.4fkWh",
                    maxTotalActiveEnergy, minTotalReverseEnergy);
            return hit(ruleConfig,
                    "满足单相电流反向/反向电量异常两项条件",
                    actualValue,
                    thresholdValue,
                    samplePoint.getPointIndex());
        }

        // 未命中
        return notHit(ruleConfig);
    }
}
