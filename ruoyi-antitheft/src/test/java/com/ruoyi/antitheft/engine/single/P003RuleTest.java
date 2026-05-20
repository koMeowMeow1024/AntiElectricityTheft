package com.ruoyi.antitheft.engine.single;

import com.ruoyi.antitheft.domain.MeterEventRecord;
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

@DisplayName("P003 单相断相异常规则测试")
class P003RuleTest {

    private P003Rule rule;
    private RiskRuleConfig ruleConfig;

    @BeforeEach
    void setUp() {
        rule = new P003Rule();
        ruleConfig = RiskRuleConfig.builder()
                .ruleCode("P003")
                .ruleName("单相断相异常")
                .ruleCategory("单相表")
                .ruleScore(30)
                .riskLevel("MEDIUM")
                .thresholdJson("{\"minLiveCurrent\": 0.5, \"minActiveEnergy\": 0.02}")
                .build();
    }

    private AnalyzeContextDTO buildContext(List<MeterSamplePoint> points, List<MeterEventRecord> events) {
        return AnalyzeContextDTO.builder()
                .userInfo(UserInfo.builder().userType("PERSONAL").build())
                .meterInfo(MeterInfo.builder().meterType("SINGLE").meterNo("M001").build())
                .sampleDate(new Date())
                .samplePoints(points)
                .eventRecords(events)
                .build();
    }

    private MeterSamplePoint buildPoint(int index, double liveCurrent,
                                        double activeEnergy, int meterOnline) {
        return MeterSamplePoint.builder()
                .pointIndex(index)
                .liveCurrent(BigDecimal.valueOf(liveCurrent))
                .activeEnergy(BigDecimal.valueOf(activeEnergy))
                .meterOnline(meterOnline)
                .build();
    }

    private MeterEventRecord buildPhaseLossEvent() {
        return MeterEventRecord.builder()
                .event_type("PHASE_LOSS")
                .build();
    }

    // ==================== 应命中的场景 ====================

    @Test
    @DisplayName("三项全满足（火线电流满足）→ 应命中")
    void shouldHit_whenAllConditionsMet_withLiveCurrent() {
        MeterSamplePoint point = buildPoint(80, 1.5, 0.01, 1);
        AnalyzeContextDTO context = buildContext(List.of(point), List.of(buildPhaseLossEvent()));

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertTrue(result.isHit());
        assertEquals("P003", result.getRuleCode());
        assertNotNull(result.getHitReason());
        assertNotNull(result.getActualValue());
        assertNotNull(result.getThresholdValue());
        assertNotEquals(result.getActualValue(), result.getThresholdValue());
        assertEquals(80, result.getPointIndex());
        System.out.println("[命中] " + result.getHitReason());
        System.out.println("  实际值: " + result.getActualValue());
        System.out.println("  阈值: " + result.getThresholdValue());
    }

    @Test
    @DisplayName("三项全满足（仅有功电量满足，电流不足）→ 应命中")
    void shouldHit_whenAllConditionsMet_withActiveEnergyOnly() {
        MeterSamplePoint point = buildPoint(80, 0.3, 0.05, 1);
        AnalyzeContextDTO context = buildContext(List.of(point), List.of(buildPhaseLossEvent()));

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertTrue(result.isHit());
        System.out.println("[命中] 有功电量0.05 > 0.02满足条件，电流不足");
        System.out.println("  实际值: " + result.getActualValue());
    }

    @Test
    @DisplayName("多个采样点取最新点命中 → 应命中")
    void shouldHit_usingLatestSamplePoint() {
        MeterSamplePoint old = buildPoint(78, 0.1, 0.001, 1);
        MeterSamplePoint latest = buildPoint(80, 1.5, 0.05, 1);
        AnalyzeContextDTO context = buildContext(List.of(old, latest), List.of(buildPhaseLossEvent()));

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertTrue(result.isHit());
        assertEquals(80, result.getPointIndex());
        System.out.println("[命中] 最新采样点(80)满足条件，旧点(78)不满足");
    }

    // ==================== 不应命中的场景 ====================

    @Test
    @DisplayName("无采样点（空列表）→ 不应命中")
    void shouldNotHit_whenSamplePointsEmpty() {
        AnalyzeContextDTO context = buildContext(Collections.emptyList(), List.of(buildPhaseLossEvent()));

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 无采样点");
    }

    @Test
    @DisplayName("采样点关键字段为null → 不应命中")
    void shouldNotHit_whenKeyFieldsNull() {
        MeterSamplePoint point = MeterSamplePoint.builder()
                .pointIndex(80)
                .liveCurrent(null)
                .activeEnergy(null)
                .meterOnline(1)
                .build();
        AnalyzeContextDTO context = buildContext(List.of(point), List.of(buildPhaseLossEvent()));

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 采样点关键字段为null，安全跳过");
    }

    @Test
    @DisplayName("无断相事件 → 不应命中")
    void shouldNotHit_whenNoPhaseLossEvent() {
        MeterSamplePoint point = buildPoint(80, 1.5, 0.05, 1);
        AnalyzeContextDTO context = buildContext(List.of(point), Collections.emptyList());

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 无断相事件");
    }

    @Test
    @DisplayName("事件列表为null → 不应命中")
    void shouldNotHit_whenEventRecordsNull() {
        MeterSamplePoint point = buildPoint(80, 1.5, 0.05, 1);
        AnalyzeContextDTO context = buildContext(List.of(point), null);

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 事件列表为null，安全处理");
    }

    @Test
    @DisplayName("电表离线 → 不应命中")
    void shouldNotHit_whenMeterOffline() {
        MeterSamplePoint point = buildPoint(80, 1.5, 0.05, 0);
        AnalyzeContextDTO context = buildContext(List.of(point), List.of(buildPhaseLossEvent()));

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 电表离线，不满足条件2");
    }

    @Test
    @DisplayName("无负荷（电流和电量均不足）→ 不应命中")
    void shouldNotHit_whenNoLoad() {
        MeterSamplePoint point = buildPoint(80, 0.1, 0.005, 1);
        AnalyzeContextDTO context = buildContext(List.of(point), List.of(buildPhaseLossEvent()));

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 火线电流0.1A <= 0.5A 且 有功电量0.005 <= 0.02，不满足条件3");
    }

    @Test
    @DisplayName("有VOLTAGE_LOSS事件但无PHASE_LOSS → 不应命中")
    void shouldNotHit_whenOnlyVoltageLossEvent() {
        MeterEventRecord voltageLossEvent = MeterEventRecord.builder()
                .event_type("VOLTAGE_LOSS")
                .build();
        MeterSamplePoint point = buildPoint(80, 1.5, 0.05, 1);
        AnalyzeContextDTO context = buildContext(List.of(point), List.of(voltageLossEvent));

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 只有失压事件，无断相事件");
    }

    @Test
    @DisplayName("电流恰好等于阈值（边界 0.5A）→ 不应命中")
    void shouldNotHit_whenCurrentExactlyAtThreshold() {
        MeterSamplePoint point = buildPoint(80, 0.5, 0.005, 1);
        AnalyzeContextDTO context = buildContext(List.of(point), List.of(buildPhaseLossEvent()));

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 电流恰好0.5A，条件要求 > 0.5A（严格大于）");
    }

    // ==================== 自定义阈值 ====================

    @Test
    @DisplayName("自定义阈值minLiveCurrent=2.0A，电流1.5A不满足 → 不应命中")
    void shouldNotHit_withCustomHighCurrentThreshold() {
        RiskRuleConfig customConfig = RiskRuleConfig.builder()
                .ruleCode("P003")
                .ruleName("单相断相异常")
                .ruleCategory("单相表")
                .ruleScore(30)
                .riskLevel("MEDIUM")
                .thresholdJson("{\"minLiveCurrent\": 2.0, \"minActiveEnergy\": 0.1}")
                .build();
        MeterSamplePoint point = buildPoint(80, 1.5, 0.05, 1);
        AnalyzeContextDTO context = buildContext(List.of(point), List.of(buildPhaseLossEvent()));

        RuleHitDetailDTO result = rule.evaluate(context, customConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 自定义阈值2.0A，电流1.5A不足，有功电量0.05不足0.1");
    }

    @Test
    @DisplayName("自定义阈值minLiveCurrent=1.0A，电流1.5A满足 → 应命中")
    void shouldHit_withCustomThreshold() {
        RiskRuleConfig customConfig = RiskRuleConfig.builder()
                .ruleCode("P003")
                .ruleName("单相断相异常")
                .ruleCategory("单相表")
                .ruleScore(30)
                .riskLevel("MEDIUM")
                .thresholdJson("{\"minLiveCurrent\": 1.0, \"minActiveEnergy\": 0.02}")
                .build();
        MeterSamplePoint point = buildPoint(80, 1.5, 0.05, 1);
        AnalyzeContextDTO context = buildContext(List.of(point), List.of(buildPhaseLossEvent()));

        RuleHitDetailDTO result = rule.evaluate(context, customConfig);

        assertTrue(result.isHit());
        System.out.println("[命中] 自定义阈值1.0A，电流1.5A > 1.0A满足条件");
    }
}
