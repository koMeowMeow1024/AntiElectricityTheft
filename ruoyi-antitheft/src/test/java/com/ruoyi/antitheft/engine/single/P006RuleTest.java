package com.ruoyi.antitheft.engine.single;

import com.ruoyi.antitheft.domain.MeterInfo;
import com.ruoyi.antitheft.domain.MeterSamplePoint;
import com.ruoyi.antitheft.domain.RiskRuleConfig;
import com.ruoyi.antitheft.domain.UserInfo;
import com.ruoyi.antitheft.domain.dto.AnalyzeContextDTO;
import com.ruoyi.antitheft.domain.dto.RuleHitDetailDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("P006 个人用电量突降规则测试")
class P006RuleTest {

    private P006Rule rule;
    private RiskRuleConfig ruleConfig;

    @BeforeEach
    void setUp() {
        rule = new P006Rule();
        ruleConfig = RiskRuleConfig.builder()
                .ruleCode("P006")
                .ruleName("个人用电量突降")
                .ruleCategory("单相表")
                .ruleScore(15)
                .riskLevel("LOW")
                .thresholdJson("{\"minPointCount\": 32, \"energyRatio\": 0.4}")
                .build();
    }

    /**
     * 构建上下文，historyAvgDailyEnergy 为用户历史日均电量
     */
    private AnalyzeContextDTO buildContext(List<MeterSamplePoint> points, double historyAvgDailyEnergy) {
        return AnalyzeContextDTO.builder()
                .userInfo(UserInfo.builder()
                        .userType("PERSONAL")
                        .historyAvgDailyEnergy(BigDecimal.valueOf(historyAvgDailyEnergy))
                        .build())
                .meterInfo(MeterInfo.builder().meterType("SINGLE").meterNo("M001").build())
                .sampleDate(new Date())
                .samplePoints(points)
                .eventRecords(Collections.emptyList())
                .build();
    }

    /**
     * 构建指定数量的采样点列表，最新点（index最大）携带 totalActiveEnergy
     */
    private List<MeterSamplePoint> buildPoints(int count, double totalActiveEnergyOfLatest) {
        List<MeterSamplePoint> points = new ArrayList<>();
        for (int i = 1; i < count; i++) {
            points.add(MeterSamplePoint.builder()
                    .pointIndex(i)
                    .totalActiveEnergy(BigDecimal.valueOf(0.1))
                    .build());
        }
        points.add(MeterSamplePoint.builder()
                .pointIndex(count)
                .totalActiveEnergy(BigDecimal.valueOf(totalActiveEnergyOfLatest))
                .build());
        return points;
    }

    // ==================== 应命中的场景 ====================

    @Test
    @DisplayName("全天96个采样点，当日电量0.5kWh < 历史日均5kWh × 40% = 2.0kWh → 应命中")
    void shouldHit_whenFullDayPointsAndEnergyDropped() {
        List<MeterSamplePoint> points = buildPoints(96, 0.5);
        AnalyzeContextDTO context = buildContext(points, 5.0);

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertTrue(result.isHit());
        assertEquals("P006", result.getRuleCode());
        assertNotNull(result.getHitReason());
        assertNotNull(result.getActualValue());
        assertNotNull(result.getThresholdValue());
        System.out.println("[命中] " + result.getHitReason());
        System.out.println("  实际值: " + result.getActualValue());
        System.out.println("  阈值: " + result.getThresholdValue());
    }

    @Test
    @DisplayName("全天96个采样点，当日电量极低0.1kWh，历史日均10kWh → 应命中")
    void shouldHit_whenFullDayPointsAndVeryLowEnergy() {
        List<MeterSamplePoint> points = buildPoints(96, 0.1);
        AnalyzeContextDTO context = buildContext(points, 10.0);

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertTrue(result.isHit());
        System.out.println("[命中] 96个采样点（全天），当日电量0.1kWh << 历史日均10kWh × 40% = 4.0kWh");
    }

    @Test
    @DisplayName("边界点数：32个采样点（96点中已采最低要求），当日电量1.99kWh < 历史5kWh × 40% = 2.0kWh → 应命中")
    void shouldHit_whenMinPointCountAndJustBelowThreshold() {
        List<MeterSamplePoint> points = buildPoints(32, 1.99);
        AnalyzeContextDTO context = buildContext(points, 5.0);

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertTrue(result.isHit());
        System.out.println("[命中] 已采32/96点，1.99kWh < 2.0kWh（40%阈值）");
    }

    // ==================== 不应命中的场景 ====================

    @Test
    @DisplayName("无采样点（空列表）→ 不应命中")
    void shouldNotHit_whenSamplePointsEmpty() {
        AnalyzeContextDTO context = buildContext(Collections.emptyList(), 5.0);

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 无采样点");
    }

    @Test
    @DisplayName("仅采样31/96个点（< 32）→ 不应命中")
    void shouldNotHit_whenPointCountBelowMinimum() {
        List<MeterSamplePoint> points = buildPoints(31, 0.1);
        AnalyzeContextDTO context = buildContext(points, 5.0);

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 仅采样31/96个点 < 32，数据量不足，不触发判断");
    }

    @Test
    @DisplayName("全天96个采样点，当日电量恰好等于阈值2.0kWh（边界，不满足严格小于）→ 不应命中")
    void shouldNotHit_whenEnergyExactlyAtThreshold() {
        List<MeterSamplePoint> points = buildPoints(96, 2.0);
        AnalyzeContextDTO context = buildContext(points, 5.0);

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 当日电量恰好2.0kWh = 5.0 × 40%，条件要求严格小于");
    }

    @Test
    @DisplayName("全天96个采样点，当日电量2.5kWh >= 阈值2.0kWh → 不应命中")
    void shouldNotHit_whenEnergyAboveThreshold() {
        List<MeterSamplePoint> points = buildPoints(96, 2.5);
        AnalyzeContextDTO context = buildContext(points, 5.0);

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 当日电量2.5kWh >= 历史5kWh × 40% = 2.0kWh，用电量正常");
    }

    @Test
    @DisplayName("最新采样点（第96点）totalActiveEnergy 为null → 不应命中")
    void shouldNotHit_whenTotalActiveEnergyNull() {
        List<MeterSamplePoint> points = new ArrayList<>();
        for (int i = 1; i <= 95; i++) {
            points.add(MeterSamplePoint.builder().pointIndex(i)
                    .totalActiveEnergy(BigDecimal.valueOf(0.1)).build());
        }
        points.add(MeterSamplePoint.builder().pointIndex(96).totalActiveEnergy(null).build());
        AnalyzeContextDTO context = buildContext(points, 5.0);

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 最新采样点(index=96)totalActiveEnergy为null，安全跳过");
    }

    @Test
    @DisplayName("历史日均电量为null → 不应命中")
    void shouldNotHit_whenHistoryAvgDailyEnergyNull() {
        List<MeterSamplePoint> points = buildPoints(32, 0.5);
        AnalyzeContextDTO context = AnalyzeContextDTO.builder()
                .userInfo(UserInfo.builder().userType("PERSONAL").historyAvgDailyEnergy(null).build())
                .meterInfo(MeterInfo.builder().meterType("SINGLE").meterNo("M001").build())
                .sampleDate(new Date())
                .samplePoints(points)
                .eventRecords(Collections.emptyList())
                .build();

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 历史日均电量为null，无法进行比较");
    }

    @Test
    @DisplayName("userInfo为null → 不应命中")
    void shouldNotHit_whenUserInfoNull() {
        List<MeterSamplePoint> points = buildPoints(32, 0.5);
        AnalyzeContextDTO context = AnalyzeContextDTO.builder()
                .userInfo(null)
                .meterInfo(MeterInfo.builder().meterType("SINGLE").meterNo("M001").build())
                .sampleDate(new Date())
                .samplePoints(points)
                .eventRecords(Collections.emptyList())
                .build();

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] userInfo为null，安全处理");
    }

    // ==================== 自定义阈值 ====================

    @Test
    @DisplayName("自定义 minPointCount=48（半天），仅32/96个采样点 → 不应命中")
    void shouldNotHit_withCustomThreshold_pointCountNotEnough() {
        RiskRuleConfig customConfig = RiskRuleConfig.builder()
                .ruleCode("P006").ruleName("个人用电量突降").ruleCategory("单相表")
                .ruleScore(15).riskLevel("LOW")
                .thresholdJson("{\"minPointCount\": 48, \"energyRatio\": 0.4}")
                .build();
        List<MeterSamplePoint> points = buildPoints(32, 0.1);
        AnalyzeContextDTO context = buildContext(points, 5.0);

        RuleHitDetailDTO result = rule.evaluate(context, customConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 自定义minPointCount=48（半天），仅采32/96个点不满足");
    }

    @Test
    @DisplayName("自定义 energyRatio=0.6，全天96点，当日电量2.5kWh < 历史5kWh × 60% = 3.0kWh → 应命中")
    void shouldHit_withCustomThreshold_higherRatio() {
        RiskRuleConfig customConfig = RiskRuleConfig.builder()
                .ruleCode("P006").ruleName("个人用电量突降").ruleCategory("单相表")
                .ruleScore(15).riskLevel("LOW")
                .thresholdJson("{\"minPointCount\": 32, \"energyRatio\": 0.6}")
                .build();
        List<MeterSamplePoint> points = buildPoints(96, 2.5);
        AnalyzeContextDTO context = buildContext(points, 5.0);

        RuleHitDetailDTO result = rule.evaluate(context, customConfig);

        assertTrue(result.isHit());
        System.out.println("[命中] 自定义energyRatio=0.6，2.5kWh < 5kWh × 60% = 3.0kWh，满足条件");
    }
}
