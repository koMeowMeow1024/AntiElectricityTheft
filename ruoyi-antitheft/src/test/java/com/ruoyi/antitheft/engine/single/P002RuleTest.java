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

@DisplayName("P002 单相失压异常规则测试")
class P002RuleTest {

    private P002Rule rule;
    private RiskRuleConfig ruleConfig;

    @BeforeEach
    void setUp() {
        rule = new P002Rule();
        ruleConfig = RiskRuleConfig.builder()
                .ruleCode("P002")
                .ruleName("单相失压异常")
                .ruleCategory("单相表")
                .ruleScore(30)
                .riskLevel("MEDIUM")
                .thresholdJson("{\"underVoltage\": 176.0, \"minLiveCurrent\": 0.5, \"minActiveEnergy\": 0.02}")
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

    private MeterSamplePoint buildPoint(int index, double voltage, double liveCurrent,
                                        double activeEnergy, int meterOnline) {
        return MeterSamplePoint.builder()
                .pointIndex(index)
                .voltage(BigDecimal.valueOf(voltage))
                .liveCurrent(BigDecimal.valueOf(liveCurrent))
                .activeEnergy(BigDecimal.valueOf(activeEnergy))
                .meterOnline(meterOnline)
                .build();
    }

    private MeterEventRecord buildVoltageLossEvent() {
        return MeterEventRecord.builder()
                .event_type("VOLTAGE_LOSS")
                .build();
    }

    // ==================== 应命中的场景 ====================

    @Test
    @DisplayName("四项全满足（火线电流满足）→ 应命中")
    void shouldHit_whenAllConditionsMet_withLiveCurrent() {
        MeterSamplePoint point = buildPoint(80, 150.0, 1.5, 0.01, 1);
        AnalyzeContextDTO context = buildContext(List.of(point), List.of(buildVoltageLossEvent()));

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertTrue(result.isHit());
        assertEquals("P002", result.getRuleCode());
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
    @DisplayName("四项全满足（仅有功电量满足，电流不足）→ 应命中")
    void shouldHit_whenAllConditionsMet_withActiveEnergyOnly() {
        MeterSamplePoint point = buildPoint(80, 100.0, 0.3, 0.05, 1);
        AnalyzeContextDTO context = buildContext(List.of(point), List.of(buildVoltageLossEvent()));

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertTrue(result.isHit());
        System.out.println("[命中] 有功电量满足条件，电流不足但电量超过阈值");
        System.out.println("  实际值: " + result.getActualValue());
    }

    @Test
    @DisplayName("电压恰好低于阈值（175.99V）→ 应命中")
    void shouldHit_whenVoltageJustBelowThreshold() {
        MeterSamplePoint point = buildPoint(80, 175.99, 1.0, 0.05, 1);
        AnalyzeContextDTO context = buildContext(List.of(point), List.of(buildVoltageLossEvent()));

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertTrue(result.isHit());
        System.out.println("[命中] 电压175.99V < 176V，满足条件");
    }

    @Test
    @DisplayName("多个采样点取最新点命中 → 应命中")
    void shouldHit_usingLatestSamplePoint() {
        MeterSamplePoint old = buildPoint(78, 230.0, 1.0, 0.05, 1);
        MeterSamplePoint latest = buildPoint(80, 100.0, 1.0, 0.05, 1);
        AnalyzeContextDTO context = buildContext(List.of(old, latest), List.of(buildVoltageLossEvent()));

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertTrue(result.isHit());
        assertEquals(80, result.getPointIndex());
        System.out.println("[命中] 最新采样点(80)满足条件，旧点(78)不满足");
    }

    // ==================== 不应命中的场景 ====================

    @Test
    @DisplayName("无采样点（空列表）→ 不应命中")
    void shouldNotHit_whenSamplePointsEmpty() {
        AnalyzeContextDTO context = buildContext(Collections.emptyList(), List.of(buildVoltageLossEvent()));

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 无采样点");
    }

    @Test
    @DisplayName("采样点关键字段为null → 不应命中")
    void shouldNotHit_whenKeyFieldsNull() {
        MeterSamplePoint point = MeterSamplePoint.builder()
                .pointIndex(80)
                .voltage(null)
                .liveCurrent(null)
                .activeEnergy(null)
                .meterOnline(1)
                .build();
        AnalyzeContextDTO context = buildContext(List.of(point), List.of(buildVoltageLossEvent()));

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 采样点关键字段为null，安全跳过");
    }

    @Test
    @DisplayName("无失压事件 → 不应命中")
    void shouldNotHit_whenNoVoltageLossEvent() {
        MeterSamplePoint point = buildPoint(80, 100.0, 1.5, 0.05, 1);
        AnalyzeContextDTO context = buildContext(List.of(point), Collections.emptyList());

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 无失压事件");
    }

    @Test
    @DisplayName("事件列表为null → 不应命中")
    void shouldNotHit_whenEventRecordsNull() {
        MeterSamplePoint point = buildPoint(80, 100.0, 1.5, 0.05, 1);
        AnalyzeContextDTO context = buildContext(List.of(point), null);

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 事件列表为null，安全处理");
    }

    @Test
    @DisplayName("电表离线 → 不应命中")
    void shouldNotHit_whenMeterOffline() {
        MeterSamplePoint point = buildPoint(80, 100.0, 1.5, 0.05, 0);
        AnalyzeContextDTO context = buildContext(List.of(point), List.of(buildVoltageLossEvent()));

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 电表离线，不满足条件2");
    }

    @Test
    @DisplayName("电压 >= 176V → 不应命中")
    void shouldNotHit_whenVoltageAboveThreshold() {
        MeterSamplePoint point = buildPoint(80, 200.0, 1.5, 0.05, 1);
        AnalyzeContextDTO context = buildContext(List.of(point), List.of(buildVoltageLossEvent()));

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 电压200V >= 176V，不满足条件3");
    }

    @Test
    @DisplayName("电压恰好等于176V（边界）→ 不应命中")
    void shouldNotHit_whenVoltageExactlyAtThreshold() {
        MeterSamplePoint point = buildPoint(80, 176.0, 1.5, 0.05, 1);
        AnalyzeContextDTO context = buildContext(List.of(point), List.of(buildVoltageLossEvent()));

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 电压恰好176V，条件要求 < 176V（严格小于）");
    }

    @Test
    @DisplayName("无负荷（电流和电量均不足）→ 不应命中")
    void shouldNotHit_whenNoLoad() {
        MeterSamplePoint point = buildPoint(80, 100.0, 0.1, 0.005, 1);
        AnalyzeContextDTO context = buildContext(List.of(point), List.of(buildVoltageLossEvent()));

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 火线电流0.1A <= 0.5A 且 有功电量0.005 <= 0.02，不满足条件4");
    }

    @Test
    @DisplayName("有其他事件但无失压事件 → 不应命中")
    void shouldNotHit_whenOnlyOtherEvents() {
        MeterEventRecord otherEvent = MeterEventRecord.builder()
                .event_type("PHASE_LOSS")
                .build();
        MeterSamplePoint point = buildPoint(80, 100.0, 1.5, 0.05, 1);
        AnalyzeContextDTO context = buildContext(List.of(point), List.of(otherEvent));

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 只有断相事件，无失压事件");
    }

    // ==================== 自定义阈值 ====================

    @Test
    @DisplayName("自定义阈值underVoltage=220V，电压200V满足 → 应命中")
    void shouldHit_withCustomThreshold() {
        RiskRuleConfig customConfig = RiskRuleConfig.builder()
                .ruleCode("P002")
                .ruleName("单相失压异常")
                .ruleCategory("单相表")
                .ruleScore(30)
                .riskLevel("MEDIUM")
                .thresholdJson("{\"underVoltage\": 220.0, \"minLiveCurrent\": 0.5, \"minActiveEnergy\": 0.02}")
                .build();
        MeterSamplePoint point = buildPoint(80, 200.0, 1.5, 0.05, 1);
        AnalyzeContextDTO context = buildContext(List.of(point), List.of(buildVoltageLossEvent()));

        RuleHitDetailDTO result = rule.evaluate(context, customConfig);

        assertTrue(result.isHit());
        System.out.println("[命中] 自定义阈值220V，电压200V < 220V，满足条件");
    }
}
