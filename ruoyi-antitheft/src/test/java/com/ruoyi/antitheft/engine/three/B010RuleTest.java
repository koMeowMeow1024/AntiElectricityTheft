package com.ruoyi.antitheft.engine.three;

import com.ruoyi.antitheft.domain.MeterEventRecord;
import com.ruoyi.antitheft.domain.MeterInfo;
import com.ruoyi.antitheft.domain.RiskRuleConfig;
import com.ruoyi.antitheft.domain.UserInfo;
import com.ruoyi.antitheft.domain.dto.AnalyzeContextDTO;
import com.ruoyi.antitheft.domain.dto.RuleHitDetailDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("B010 恒定磁场干扰规则测试")
class B010RuleTest {

    private B010Rule rule;
    private RiskRuleConfig ruleConfig;

    @BeforeEach
    void setUp() {
        rule = new B010Rule();
        ruleConfig = RiskRuleConfig.builder()
                .ruleCode("B010")
                .ruleName("恒定磁场干扰")
                .ruleCategory("事件类")
                .ruleScore(35)
                .riskLevel("HIGH")
                .thresholdJson("{\"minDurationSeconds\": 3600}")
                .build();
    }

    private AnalyzeContextDTO buildContext(List<MeterEventRecord> events) {
        return AnalyzeContextDTO.builder()
                .userInfo(UserInfo.builder().userType("BUSINESS").build())
                .meterInfo(MeterInfo.builder().meterType("THREE").meterNo("M001").build())
                .sampleDate(new Date())
                .samplePoints(Collections.emptyList())
                .eventRecords(events)
                .build();
    }

    private MeterEventRecord buildEvent(String eventType, int durationSeconds) {
        MeterEventRecord event = new MeterEventRecord();
        event.setEventType(eventType);
        event.setDuration_seconds(durationSeconds);
        return event;
    }

    @Test
    @DisplayName("磁场干扰持续120分钟 → 应命中")
    void shouldHit_whenMagneticInterferenceExceeds60Minutes() {
        List<MeterEventRecord> events = List.of(
                buildEvent("MAGNETIC_INTERFERENCE", 7200) // 120分钟
        );
        AnalyzeContextDTO context = buildContext(events);

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertTrue(result.isHit());
        assertEquals("B010", result.getRuleCode());
        assertNotNull(result.getHitReason());
        System.out.println("[命中] " + result.getHitReason());
        System.out.println("  实际值: " + result.getActualValue());
        System.out.println("  阈值: " + result.getThresholdValue());
    }

    @Test
    @DisplayName("磁场干扰持续30分钟 → 不应命中")
    void shouldNotHit_whenDurationBelow60Minutes() {
        List<MeterEventRecord> events = List.of(
                buildEvent("MAGNETIC_INTERFERENCE", 1800) // 30分钟
        );
        AnalyzeContextDTO context = buildContext(events);

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 持续时间30分钟，未超过阈值60分钟");
    }

    @Test
    @DisplayName("磁场干扰恰好60分钟 → 不应命中（需>60分钟）")
    void shouldNotHit_whenDurationExactly60Minutes() {
        List<MeterEventRecord> events = List.of(
                buildEvent("MAGNETIC_INTERFERENCE", 3600) // 恰好60分钟
        );
        AnalyzeContextDTO context = buildContext(events);

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 持续时间恰好60分钟，不满足>60分钟条件");
    }

    @Test
    @DisplayName("无事件记录 → 不应命中")
    void shouldNotHit_whenNoEvents() {
        AnalyzeContextDTO context = buildContext(Collections.emptyList());

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
    }

    @Test
    @DisplayName("事件为null → 不应命中")
    void shouldNotHit_whenEventsNull() {
        AnalyzeContextDTO context = buildContext(null);

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
    }

    @Test
    @DisplayName("有其他类型事件但无磁场干扰 → 不应命中")
    void shouldNotHit_whenOnlyOtherEventTypes() {
        List<MeterEventRecord> events = List.of(
                buildEvent("OPEN_COVER", 7200),
                buildEvent("VOLTAGE_LOSS", 5000)
        );
        AnalyzeContextDTO context = buildContext(events);

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 无磁场干扰事件，仅有开盖和失压事件");
    }

    @Test
    @DisplayName("多条磁场干扰事件，取最大持续时间判断")
    void shouldHit_whenAnyEventExceedsThreshold() {
        List<MeterEventRecord> events = List.of(
                buildEvent("MAGNETIC_INTERFERENCE", 1800), // 30分钟
                buildEvent("MAGNETIC_INTERFERENCE", 5400), // 90分钟 → 超过阈值
                buildEvent("MAGNETIC_INTERFERENCE", 600)   // 10分钟
        );
        AnalyzeContextDTO context = buildContext(events);

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertTrue(result.isHit());
        System.out.println("[命中] 多条事件中最大持续时间90分钟");
    }
}
