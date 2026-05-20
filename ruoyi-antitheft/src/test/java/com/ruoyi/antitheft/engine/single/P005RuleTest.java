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
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("P005 单相电流反向/反向电量异常规则测试")
class P005RuleTest {

    private P005Rule rule;
    private RiskRuleConfig ruleConfig;

    @BeforeEach
    void setUp() {
        rule = new P005Rule();
        ruleConfig = RiskRuleConfig.builder()
                .ruleCode("P005")
                .ruleName("单相电流反向/反向电量异常")
                .ruleCategory("单相表")
                .ruleScore(30)
                .riskLevel("MEDIUM")
                .thresholdJson("{\"maxTotalActiveEnergy\": 0.5, \"minTotalReverseEnergy\": 0.5}")
                .build();
    }

    private AnalyzeContextDTO buildContext(List<MeterSamplePoint> points) {
        return AnalyzeContextDTO.builder()
                .userInfo(UserInfo.builder().userType("PERSONAL").build())
                .meterInfo(MeterInfo.builder().meterType("SINGLE").meterNo("M001").build())
                .sampleDate(new Date())
                .samplePoints(points)
                .eventRecords(Collections.emptyList())
                .build();
    }

    private MeterSamplePoint buildPoint(int index, double totalActive, double totalReverse) {
        return MeterSamplePoint.builder()
                .pointIndex(index)
                .totalActiveEnergy(BigDecimal.valueOf(totalActive))
                .totalReverseEnergy(BigDecimal.valueOf(totalReverse))
                .build();
    }

    // ==================== 应命中的场景 ====================

    @Test
    @DisplayName("正向电量0.3kWh(<0.5)，反向电量0.8kWh(>0.5) → 应命中")
    void shouldHit_whenBothConditionsMet() {
        AnalyzeContextDTO context = buildContext(List.of(buildPoint(48, 0.3, 0.8)));

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertTrue(result.isHit());
        assertEquals("P005", result.getRuleCode());
        assertNotNull(result.getHitReason());
        assertNotNull(result.getActualValue());
        assertNotNull(result.getThresholdValue());
        System.out.println("[命中] " + result.getHitReason());
        System.out.println("  实际值: " + result.getActualValue());
        System.out.println("  阈值: " + result.getThresholdValue());
    }

    @Test
    @DisplayName("正向电量极低0.01kWh，反向电量2.5kWh → 应命中")
    void shouldHit_whenActiveVeryLowAndReverseHigh() {
        AnalyzeContextDTO context = buildContext(List.of(buildPoint(60, 0.01, 2.5)));

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertTrue(result.isHit());
        System.out.println("[命中] 正向极低0.01kWh，反向高2.5kWh，典型反接线特征");
        System.out.println("  实际值: " + result.getActualValue());
    }

    @Test
    @DisplayName("边界值：正向0.49kWh（刚好<0.5），反向0.51kWh（刚好>0.5）→ 应命中")
    void shouldHit_whenBoundaryValuesJustMeetCondition() {
        AnalyzeContextDTO context = buildContext(List.of(buildPoint(80, 0.49, 0.51)));

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertTrue(result.isHit());
        System.out.println("[命中] 边界值满足：正向0.49 < 0.5，反向0.51 > 0.5");
    }

    @Test
    @DisplayName("多个采样点，最新点（index最大）满足条件 → 应命中并取最新点")
    void shouldHit_usingLatestSamplePoint() {
        MeterSamplePoint oldPoint = buildPoint(46, 1.2, 0.1);  // 不满足条件
        MeterSamplePoint latestPoint = buildPoint(48, 0.2, 1.5); // 满足条件
        AnalyzeContextDTO context = buildContext(List.of(oldPoint, latestPoint));

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertTrue(result.isHit());
        assertEquals(48, result.getPointIndex());
        System.out.println("[命中] 取最新点(index=48)，满足反向电量异常条件");
    }

    // ==================== 不应命中的场景 ====================

    @Test
    @DisplayName("无采样点（空列表）→ 不应命中")
    void shouldNotHit_whenSamplePointsEmpty() {
        AnalyzeContextDTO context = buildContext(Collections.emptyList());

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 无采样点");
    }

    @Test
    @DisplayName("采样点totalActiveEnergy为null → 不应命中")
    void shouldNotHit_whenTotalActiveEnergyNull() {
        MeterSamplePoint point = MeterSamplePoint.builder()
                .pointIndex(48)
                .totalActiveEnergy(null)
                .totalReverseEnergy(BigDecimal.valueOf(0.8))
                .build();
        AnalyzeContextDTO context = buildContext(List.of(point));

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] totalActiveEnergy为null，安全跳过");
    }

    @Test
    @DisplayName("采样点totalReverseEnergy为null → 不应命中")
    void shouldNotHit_whenTotalReverseEnergyNull() {
        MeterSamplePoint point = MeterSamplePoint.builder()
                .pointIndex(48)
                .totalActiveEnergy(BigDecimal.valueOf(0.3))
                .totalReverseEnergy(null)
                .build();
        AnalyzeContextDTO context = buildContext(List.of(point));

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] totalReverseEnergy为null，安全跳过");
    }

    @Test
    @DisplayName("正向电量恰好0.5kWh（边界，不满足严格小于）→ 不应命中")
    void shouldNotHit_whenTotalActiveEnergyExactlyAtThreshold() {
        AnalyzeContextDTO context = buildContext(List.of(buildPoint(48, 0.5, 0.8)));

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 正向电量恰好0.5kWh，条件要求 < 0.5（严格小于）");
    }

    @Test
    @DisplayName("反向电量恰好0.5kWh（边界，不满足严格大于）→ 不应命中")
    void shouldNotHit_whenTotalReverseEnergyExactlyAtThreshold() {
        AnalyzeContextDTO context = buildContext(List.of(buildPoint(48, 0.3, 0.5)));

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 反向电量恰好0.5kWh，条件要求 > 0.5（严格大于）");
    }

    @Test
    @DisplayName("正向电量正常（0.8kWh >= 0.5），反向电量偏高 → 不应命中")
    void shouldNotHit_whenTotalActiveEnergyAboveThreshold() {
        AnalyzeContextDTO context = buildContext(List.of(buildPoint(48, 0.8, 1.2)));

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 正向电量0.8kWh >= 0.5kWh，条件1不满足");
    }

    @Test
    @DisplayName("正向电量低（0.2kWh），但反向电量也低（0.1kWh <= 0.5）→ 不应命中")
    void shouldNotHit_whenTotalReverseEnergyBelowThreshold() {
        AnalyzeContextDTO context = buildContext(List.of(buildPoint(48, 0.2, 0.1)));

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 反向电量0.1kWh <= 0.5kWh，条件2不满足");
    }

    @Test
    @DisplayName("两项条件均不满足（正向高，反向低）→ 不应命中")
    void shouldNotHit_whenBothConditionsFail() {
        AnalyzeContextDTO context = buildContext(List.of(buildPoint(48, 1.5, 0.2)));

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 正向1.5kWh >= 0.5，反向0.2kWh <= 0.5，两项均不满足");
    }

    @Test
    @DisplayName("多采样点，最新点（index最大）不满足条件 → 不应命中")
    void shouldNotHit_whenLatestPointDoesNotMeetCondition() {
        MeterSamplePoint oldPoint = buildPoint(46, 0.2, 1.5);  // 满足条件但非最新
        MeterSamplePoint latestPoint = buildPoint(48, 1.2, 0.1); // 不满足条件
        AnalyzeContextDTO context = buildContext(List.of(oldPoint, latestPoint));

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 最新点(index=48)不满足条件，旧点(index=46)满足但不参与判断");
    }

    // ==================== 自定义阈值 ====================

    @Test
    @DisplayName("自定义阈值 maxTotalActiveEnergy=1.0，正向0.8kWh满足 → 应命中")
    void shouldHit_withCustomThreshold() {
        RiskRuleConfig customConfig = RiskRuleConfig.builder()
                .ruleCode("P005")
                .ruleName("单相电流反向/反向电量异常")
                .ruleCategory("单相表")
                .ruleScore(30)
                .riskLevel("MEDIUM")
                .thresholdJson("{\"maxTotalActiveEnergy\": 1.0, \"minTotalReverseEnergy\": 0.5}")
                .build();
        AnalyzeContextDTO context = buildContext(List.of(buildPoint(48, 0.8, 0.8)));

        RuleHitDetailDTO result = rule.evaluate(context, customConfig);

        assertTrue(result.isHit());
        System.out.println("[命中] 自定义阈值1.0kWh，正向0.8kWh < 1.0kWh，满足条件");
    }

    @Test
    @DisplayName("自定义阈值 minTotalReverseEnergy=1.0，反向0.8kWh不满足 → 不应命中")
    void shouldNotHit_withCustomThreshold_reverseNotEnough() {
        RiskRuleConfig customConfig = RiskRuleConfig.builder()
                .ruleCode("P005")
                .ruleName("单相电流反向/反向电量异常")
                .ruleCategory("单相表")
                .ruleScore(30)
                .riskLevel("MEDIUM")
                .thresholdJson("{\"maxTotalActiveEnergy\": 0.5, \"minTotalReverseEnergy\": 1.0}")
                .build();
        AnalyzeContextDTO context = buildContext(List.of(buildPoint(48, 0.3, 0.8)));

        RuleHitDetailDTO result = rule.evaluate(context, customConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 自定义阈值1.0kWh，反向0.8kWh <= 1.0kWh，条件2不满足");
    }
}
