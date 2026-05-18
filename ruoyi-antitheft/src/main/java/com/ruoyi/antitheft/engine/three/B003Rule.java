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
 * B003 三相电压不平衡
 * 判断条件：最近4个采样点中，至少3个点满足：
 *   ① 三相平均电压 > 180V
 *   ② 电压不平衡率 > 15%
 * 电压不平衡率 = max(|某相电压 - 平均电压|) / 平均电压
 */

@Component
public class B003Rule extends AbstractRule {

    @Override
    public String getRuleCode() {
        return "B003";
    }

    @Override
    public RuleHitDetailDTO evaluate(AnalyzeContextDTO context, RiskRuleConfig ruleConfig) {
        // 1. 解析阈值配置
        Map<String, Object> threshold = parseThreshold(ruleConfig.getThresholdJson());

        // 最近多少个采样点，默认 4 个
        int recentPointsCount = getInt(threshold, "recentPointsCount", 4);
        // 最少需要满足条件的点数，默认 3 个
        int minQualifiedPoints = getInt(threshold, "minQualifiedPoints", 3);
        // 平均电压阈值，默认 180V
        double minAvgVoltage = getDouble(threshold, "minAvgVoltage", 180.0);
        // 电压不平衡率阈值，默认 15%（0.15）
        double maxUnbalanceRate = getDouble(threshold, "maxUnbalanceRate", 0.15);

        // 2. 获取采样点数据
        List<MeterSamplePoint> samplePoints = context.getSamplePoints();
        if (samplePoints == null || samplePoints.isEmpty()) {
            return notHit(ruleConfig);
        }

        // 3. 只取最近的 N 个采样点（列表已经是按时间升序，取最后 N 个）
        int totalPoints = samplePoints.size();
        int startIndex = Math.max(0, totalPoints - recentPointsCount);
        List<MeterSamplePoint> recentPoints = samplePoints.subList(startIndex, totalPoints);

        // 4. 统计满足条件的采样点数量
        int qualifiedCount = 0;
        for (MeterSamplePoint point : recentPoints) {
            if (isVoltageUnbalanced(point, minAvgVoltage, maxUnbalanceRate)) {
                qualifiedCount++;
            }
        }

        // 5. 判断是否命中
        if (qualifiedCount >= minQualifiedPoints) {
            return hit(ruleConfig,
                    String.format("最近%d个采样点中%d个点电压不平衡(阈值%d个)，平均电压>%.0fV且不平衡率>%.0f%%",
                            recentPointsCount, qualifiedCount, minQualifiedPoints,
                            minAvgVoltage, maxUnbalanceRate * 100),
                    String.format("达标点数=%d/%d", qualifiedCount, recentPointsCount),
                    String.format("至少%d个点满足: 平均电压>%.0fV 且 不平衡率>%.0f%%",
                            minQualifiedPoints, minAvgVoltage, maxUnbalanceRate * 100),
                    null);
        }

        return notHit(ruleConfig);
    }

    /**
     * 判断单个采样点的三相电压是否不平衡
     *
     * @param point 采样点数据
     * @param minAvgVoltage 平均电压阈值
     * @param maxUnbalanceRate 最大允许不平衡率
     * @return true: 电压不平衡; false: 电压平衡
     */
    private boolean isVoltageUnbalanced(MeterSamplePoint point,
                                        double minAvgVoltage,
                                        double maxUnbalanceRate) {
        // 获取三相电压
        BigDecimal ua = point.getUa();
        BigDecimal ub = point.getUb();
        BigDecimal uc = point.getUc();

        // 如果任一相电压为 null，无法判断
        if (ua == null || ub == null || uc == null) {
            return false;
        }

        // 转换为 double 进行计算
        double uaVal = ua.doubleValue();
        double ubVal = ub.doubleValue();
        double ucVal = uc.doubleValue();

        // 计算平均电压
        double avgVoltage = (uaVal + ubVal + ucVal) / 3.0;

        // 条件①：平均电压 > 阈值
        if (avgVoltage <= minAvgVoltage) {
            return false;
        }

        // 计算每相电压与平均电压的偏差绝对值，取最大值
        double maxDeviation = Math.max(
                Math.abs(uaVal - avgVoltage),
                Math.max(Math.abs(ubVal - avgVoltage), Math.abs(ucVal - avgVoltage))
        );

        // 计算电压不平衡率 = max(|某相电压 - 平均电压|) / 平均电压
        double unbalanceRate = maxDeviation / avgVoltage;

        // 条件②：不平衡率 > 阈值
        return unbalanceRate > maxUnbalanceRate;
    }
}