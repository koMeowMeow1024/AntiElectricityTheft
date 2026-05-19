package com.ruoyi.antitheft.engine.single;

import com.ruoyi.antitheft.domain.MeterEventRecord;
import com.ruoyi.antitheft.domain.MeterSamplePoint;
import com.ruoyi.antitheft.domain.RiskRuleConfig;
import com.ruoyi.antitheft.domain.dto.AnalyzeContextDTO;
import com.ruoyi.antitheft.domain.dto.RuleHitDetailDTO;
import com.ruoyi.antitheft.engine.AbstractRule;
import com.ruoyi.antitheft.enums.MeterEventEnum;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * P003 单相断相异常
 *
 * 适用对象：个人用户 / 单相表
 * 监测指标：断相事件、通讯状态、电流/电量
 * 风险分：30分
 * 风险等级建议：中风险
 *
 * 判断条件（单点）：
 * 当前采样点同时满足以下三个条件：
 * 条件1：断相标志 = 是
 * 条件2：电表仍在线
 * 条件3：火线电流 > 0.5A 或本周期正向有功电量 > 0.02kWh
 *
 * 电表在线且有电流/电量，但触发断相事件，表明进出线接线或电压回路存在异常。
 *
 * 异常含义：
 * 单相电表在线且存在用电负荷，但发生断相事件，可能存在电压回路故障、
 * 进出线接线异常或电表计量异常，存在用电安全与计量风险。
 *
 * 处理建议：建议核查电压回路、进出线接线、电表计量状态
 *
 * 阈值 JSON 配置示例（存储在 risk_rule_config.threshold_json 字段中）：
 * {
 * "minLiveCurrent": 0.5,
 * "minActiveEnergy": 0.02
 * }
 */
@Component
public class P003Rule extends AbstractRule {

    @Override
    public String getRuleCode() {
        return "P003";
    }

    @Override
    public RuleHitDetailDTO evaluate(AnalyzeContextDTO context, RiskRuleConfig ruleConfig) {
        Map<String, Object> threshold = parseThreshold(ruleConfig.getThresholdJson());

        // 读取阈值，取不到则用默认值
        double minLiveCurrent = getDouble(threshold, "minLiveCurrent", 0.5);
        double minActiveEnergy = getDouble(threshold, "minActiveEnergy", 0.02);

        // 获取电表事件
        List<MeterEventRecord> meterEvents = context.getEventRecords();
        // 获取判别点
        MeterSamplePoint samplePoint = getLatestPoint(context.getSamplePoints());
        if (samplePoint == null) {
            return notHit(ruleConfig);
        }

        // 判断该点是否满足判别条件
        BigDecimal fireLineI = samplePoint.getLiveCurrent(); // 火线电流
        BigDecimal activeEnergy = samplePoint.getActiveEnergy(); // 正向有功电量
        Integer meterOnline = samplePoint.getMeterOnline();

        if (fireLineI == null || activeEnergy == null || meterOnline == null) {
            return notHit(ruleConfig);
        }

        double fireLineIVal = fireLineI.doubleValue();
        double activeEnergyVal = activeEnergy.doubleValue();
        boolean inline = meterOnline > 0; // 是否在线

        // 断相标志
        boolean phaseLoss = false;
        if (meterEvents != null && !meterEvents.isEmpty()) {
            for (MeterEventRecord meterEventRecord : meterEvents) {
                if (meterEventRecord != null && MeterEventEnum.PHASE_LOSS.equals(meterEventRecord.getEventTypeEnum())) {
                    phaseLoss = true;
                    break;
                }
            }
        }

        // 条件判断
        if (phaseLoss && inline &&
                (fireLineIVal > minLiveCurrent || activeEnergyVal > minActiveEnergy)) {
            // 实际描述
            String actualValue = String.format("第%d点[火线电流:%.2fA,正向有功电量:%.5fkWh]",
                    samplePoint.getPointIndex(), fireLineIVal, activeEnergyVal);
            String thresholdValue = String.format("断相事件=是, 在线=是, 火线电流>%.2fA或正向有功电量>%.5fkWh",
                    minLiveCurrent, minActiveEnergy);
            return hit(ruleConfig,
                    "满足单相断相异常三项条件",
                    actualValue,
                    thresholdValue,
                    samplePoint.getPointIndex());
        }

        // 未命中
        return notHit(ruleConfig);
    }
}
