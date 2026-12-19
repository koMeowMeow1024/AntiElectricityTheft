package com.ruoyi.antitheft.engine.single;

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

@DisplayName("P004 单相开表盖异常规则测试")
class P004RuleTest {

    private P004Rule rule;
    private RiskRuleConfig ruleConfig;

    @BeforeEach
    void setUp() {
        rule = new P004Rule();
        ruleConfig = RiskRuleConfig.builder()
                .ruleCode("P004")
                .ruleName("单相开表盖异常")
                .ruleCategory("单相表")
                .ruleScore(20)
                .riskLevel("LOW")
                .thresholdJson("{\"maxOpenCount\": 50, \"minDurationSeconds\": 60}")
                .build();
    }

    private AnalyzeContextDTO buildContext(List<MeterEventRecord> events) {
        return AnalyzeContextDTO.builder()
                .userInfo(UserInfo.builder().userType("PERSONAL").build())
                .meterInfo(MeterInfo.builder().meterType("SINGLE").meterNo("M001").build())
                .sampleDate(new Date())
                .samplePoints(Collections.emptyList())
                .eventRecords(events)
                .build();
    }

    private MeterEventRecord buildOpenCoverEvent(int durationSeconds) {
        MeterEventRecord event = new MeterEventRecord();
        event.setEvent_type("OPEN_COVER");
        event.setDuration_seconds(durationSeconds);
        return event;
    }

    private MeterEventRecord buildOtherEvent(String eventType, int durationSeconds) {
        MeterEventRecord event = new MeterEventRecord();
        event.setEvent_type(eventType);
        event.setDuration_seconds(durationSeconds);
        return event;
    }

    // ==================== 应命中的场景 ====================

    @Test
    @DisplayName("开盖1次，持续时间120秒 → 应命中")
    void shouldHit_whenOneOpenCoverExceedsDuration() {
        AnalyzeContextDTO context = buildContext(List.of(buildOpenCoverEvent(120)));

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertTrue(result.isHit());
        assertEquals("P004", result.getRuleCode());
        assertNotNull(result.getHitReason());
        assertNotNull(result.getActualValue());
        assertNotNull(result.getThresholdValue());
        System.out.println("[命中] " + result.getHitReason());
        System.out.println("  实际值: " + result.getActualValue());
        System.out.println("  阈值: " + result.getThresholdValue());
    }

    @Test
    @DisplayName("开盖3次，最大持续时间200秒 → 应命中")
    void shouldHit_whenMultipleOpenCoverWithLongDuration() {
        List<MeterEventRecord> events = List.of(
                buildOpenCoverEvent(30),
                buildOpenCoverEvent(200),
                buildOpenCoverEvent(10)
        );
        AnalyzeContextDTO context = buildContext(events);

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertTrue(result.isHit());
        System.out.println("[命中] 多次开盖，最大持续时间200秒 > 60秒");
        System.out.println("  实际值: " + result.getActualValue());
    }

    @Test
    @DisplayName("开盖49次（< 50），持续时间61秒（> 60）→ 应命中（边界值）")
    void shouldHit_whenOpenCountJustBelowMaxAndDurationJustAboveMin() {
        List<MeterEventRecord> events = new ArrayList<>();
        for (int i = 0; i < 48; i++) {
            events.add(buildOpenCoverEvent(10));
        }
        events.add(buildOpenCoverEvent(61));
        AnalyzeContextDTO context = buildContext(events);

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertTrue(result.isHit());
        System.out.println("[命中] 开盖49次 < 50次，最大持续61秒 > 60秒，边界满足");
    }

    @Test
    @DisplayName("混有其他类型事件，但存在满足条件的开盖事件 → 应命中")
    void shouldHit_whenMixedEventsButOpenCoverMeetsCondition() {
        List<MeterEventRecord> events = List.of(
                buildOtherEvent("VOLTAGE_LOSS", 5000),
                buildOpenCoverEvent(120),
                buildOtherEvent("PHASE_LOSS", 3000)
        );
        AnalyzeContextDTO context = buildContext(events);

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertTrue(result.isHit());
        System.out.println("[命中] 混合事件中存在满足条件的开表盖事件");
    }

    // ==================== 不应命中的场景 ====================

    @Test
    @DisplayName("无事件记录（空列表）→ 不应命中")
    void shouldNotHit_whenEventsEmpty() {
        AnalyzeContextDTO context = buildContext(Collections.emptyList());

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 无事件记录");
    }

    @Test
    @DisplayName("事件列表为null → 不应命中")
    void shouldNotHit_whenEventsNull() {
        AnalyzeContextDTO context = buildContext(null);

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 事件列表为null，安全处理");
    }

    @Test
    @DisplayName("无开表盖事件，只有其他类型事件 → 不应命中")
    void shouldNotHit_whenNoOpenCoverEvent() {
        List<MeterEventRecord> events = List.of(
                buildOtherEvent("VOLTAGE_LOSS", 5000),
                buildOtherEvent("PHASE_LOSS", 3000)
        );
        AnalyzeContextDTO context = buildContext(events);

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 无开表盖事件，只有失压/断相事件");
    }

    @Test
    @DisplayName("开盖1次但持续时间仅60秒（边界，不满足严格大于）→ 不应命中")
    void shouldNotHit_whenDurationExactlyAtThreshold() {
        AnalyzeContextDTO context = buildContext(List.of(buildOpenCoverEvent(60)));

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 持续时间恰好60秒，条件要求 > 60秒（严格大于）");
    }

    @Test
    @DisplayName("开盖1次但持续时间仅30秒 → 不应命中")
    void shouldNotHit_whenDurationBelowThreshold() {
        AnalyzeContextDTO context = buildContext(List.of(buildOpenCoverEvent(30)));

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 持续时间30秒 <= 60秒，不满足持续时间条件");
    }

    @Test
    @DisplayName("开盖50次（= maxOpenCount），持续时间120秒 → 不应命中")
    void shouldNotHit_whenOpenCountEqualsMax() {
        List<MeterEventRecord> events = new ArrayList<>();
        for (int i = 0; i < 49; i++) {
            events.add(buildOpenCoverEvent(10));
        }
        events.add(buildOpenCoverEvent(120));
        AnalyzeContextDTO context = buildContext(events);

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 开盖恰好50次，条件要求 < 50次（严格小于）");
    }

    @Test
    @DisplayName("开盖60次（> 50），持续时间很长 → 不应命中")
    void shouldNotHit_whenOpenCountExceedsMax() {
        List<MeterEventRecord> events = new ArrayList<>();
        for (int i = 0; i < 60; i++) {
            events.add(buildOpenCoverEvent(300));
        }
        AnalyzeContextDTO context = buildContext(events);

        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 开盖60次 >= 50次，次数超标，判定为仪表异常而非人为操作");
    }

    // ==================== 自定义阈值 ====================

    @Test
    @DisplayName("自定义阈值 minDurationSeconds=120，持续100秒 → 不应命中")
    void shouldNotHit_withCustomThreshold_durationNotEnough() {
        RiskRuleConfig customConfig = RiskRuleConfig.builder()
                .ruleCode("P004")
                .ruleName("单相开表盖异常")
                .ruleCategory("单相表")
                .ruleScore(20)
                .riskLevel("LOW")
                .thresholdJson("{\"maxOpenCount\": 50, \"minDurationSeconds\": 120}")
                .build();
        AnalyzeContextDTO context = buildContext(List.of(buildOpenCoverEvent(100)));

        RuleHitDetailDTO result = rule.evaluate(context, customConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 自定义阈值120秒，持续100秒不满足");
    }

    @Test
    @DisplayName("自定义阈值 minDurationSeconds=120，持续150秒 → 应命中")
    void shouldHit_withCustomThreshold_durationExceeds() {
        RiskRuleConfig customConfig = RiskRuleConfig.builder()
                .ruleCode("P004")
                .ruleName("单相开表盖异常")
                .ruleCategory("单相表")
                .ruleScore(20)
                .riskLevel("LOW")
                .thresholdJson("{\"maxOpenCount\": 50, \"minDurationSeconds\": 120}")
                .build();
        AnalyzeContextDTO context = buildContext(List.of(buildOpenCoverEvent(150)));

        RuleHitDetailDTO result = rule.evaluate(context, customConfig);

        assertTrue(result.isHit());
        System.out.println("[命中] 自定义阈值120秒，持续150秒满足条件");
    }
}
