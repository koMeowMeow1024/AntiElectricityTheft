package com.ruoyi.antitheft.engine.three;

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
 * B001 三相电流异常（一相电流接近零，另两相超过额定电流5%）
 * 判断条件：
 * ① Ia < 0.05A 且 Ib > 额定电流×5% 且 Ic > 额定电流×5%
 * ② Ib < 0.05A 且 Ia > 额定电流×5% 且 Ic > 额定电流×5%
 * ③ Ic < 0.05A 且 Ia > 额定电流×5% 且 Ib > 额定电流×5%
 */

@Component
public class B001Rule extends AbstractRule {

    @Override
    public String getRuleCode() {
        return "B001";
    }

    @Override
    public RuleHitDetailDTO evaluate(AnalyzeContextDTO context, RiskRuleConfig ruleConfig) {
        // 1. 解析阈值（本规则固定阈值，但为了统一格式可保留）
        Map<String, Object> threshold = parseThreshold(ruleConfig.getThresholdJson());
        double zeroCurrentLimit = getDouble(threshold, "zeroCurrentLimit", 0.05);      // 缺省0.05A
        double ratedPercent = getDouble(threshold, "ratedPercent", 0.05);              // 缺省5%

        // 2. 获取用户信息及额定电流
        UserInfo userInfo = context.getUserInfo();
        if (userInfo == null) {
            return notHit(ruleConfig);
        }

        BigDecimal ratedCurrent = userInfo.getRatedCurrent();
        if (ratedCurrent == null || ratedCurrent.compareTo(BigDecimal.ZERO) <= 0) {
            return notHit(ruleConfig);
        }

        // 3. 获取当前采样点（取最新点，与B014风格一致）
        List<MeterSamplePoint> samplePoints = context.getSamplePoints();
        if (samplePoints == null || samplePoints.isEmpty()) {
            return notHit(ruleConfig);
        }
        MeterSamplePoint latestPoint = getLatestPoint(samplePoints);
        if (latestPoint == null) {
            return notHit(ruleConfig);
        }

        // 4. 获取三相电流值
        BigDecimal ia = latestPoint.getIa();
        BigDecimal ib = latestPoint.getIb();
        BigDecimal ic = latestPoint.getIc();
        if (ia == null || ib == null || ic == null) {
            return notHit(ruleConfig);
        }

        // 5. 计算阈值
        BigDecimal zeroLimit = BigDecimal.valueOf(zeroCurrentLimit);
        BigDecimal ratedPercentValue = ratedCurrent.multiply(BigDecimal.valueOf(ratedPercent));

        // 6. 判断三个条件
        boolean condition1 = ia.compareTo(zeroLimit) < 0
                && ib.compareTo(ratedPercentValue) > 0
                && ic.compareTo(ratedPercentValue) > 0;

        boolean condition2 = ib.compareTo(zeroLimit) < 0
                && ia.compareTo(ratedPercentValue) > 0
                && ic.compareTo(ratedPercentValue) > 0;

        boolean condition3 = ic.compareTo(zeroLimit) < 0
                && ia.compareTo(ratedPercentValue) > 0
                && ib.compareTo(ratedPercentValue) > 0;

        // 7. 命中则返回详细信息
        if (condition1 || condition2 || condition3) {
            String conditionDesc = condition1 ? "Ia偏低" : (condition2 ? "Ib偏低" : "Ic偏低");
            return hit(ruleConfig,
                    String.format("三相电流异常：%s=%.3fA（<%.3fA），另两相均大于额定电流%.0f%%（%.3fA）",
                            conditionDesc,
                            condition1 ? ia.doubleValue() : (condition2 ? ib.doubleValue() : ic.doubleValue()),
                            zeroLimit,
                            ratedPercent * 100,
                            ratedPercentValue.doubleValue()),
                    String.format("Ia=%.3fA, Ib=%.3fA, Ic=%.3fA | 额定电流=%.3fA",
                            ia.doubleValue(), ib.doubleValue(), ic.doubleValue(), ratedCurrent.doubleValue()),
                    String.format("零电流阈值=%.3fA, 额定电流百分比=%.0f%%", zeroLimit, ratedPercent * 100),
                    latestPoint.getPointIndex());
        }

        return notHit(ruleConfig);
    }
}