package com.ruoyi.antitheft.engine.three;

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
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("B001 营业时间用电异常偏低规则测试")
class B001RuleTest {

    private B014Rule rule;
    private RiskRuleConfig ruleConfig;

    @BeforeEach
    void setUp() {
        rule = new B014Rule();
        ruleConfig = RiskRuleConfig.builder()
                .ruleCode("B014")
                .ruleName("营业时间用电异常偏低")
                .ruleCategory("电量类")
                .ruleScore(30)
                .riskLevel("MEDIUM")
                .thresholdJson("{\"windowSize\": 4, \"energyRatioThreshold\": 0.5}")
                .build();
    }

    /**
     * 构造指定小时分钟的 Date 对象（当天）
     */
    private Date timeOf(int hour, int minute) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, hour);
        cal.set(Calendar.MINUTE, minute);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }

    private UserInfo buildUserInfo(LocalTime businessStart, LocalTime businessEnd, double historyAvgDaily) {
        return UserInfo.builder()
                .userType("BUSINESS")
                .businessStartTime(businessStart)
                .businessEndTime(businessEnd)
                .historyAvgDailyEnergy(BigDecimal.valueOf(historyAvgDaily))
                .build();
    }

    private MeterSamplePoint buildPoint(int index, double activeEnergy, Date collectTime) {
        return MeterSamplePoint.builder()
                .pointIndex(index)
                .activeEnergy(BigDecimal.valueOf(activeEnergy))
                .collectTime(collectTime)
                .build();
    }

    private AnalyzeContextDTO buildContext(UserInfo userInfo, List<MeterSamplePoint> points) {
        return AnalyzeContextDTO.builder()
                .userInfo(userInfo)
                .meterInfo(MeterInfo.builder().meterType("THREE").meterNo("M001").build())
                .sampleDate(new Date())
                .samplePoints(points)
                .eventRecords(Collections.emptyList())
                .build();
    }

    @Test
    @DisplayName("营业时间内电量偏低 → 应命中")
    void shouldHit_whenEnergyBelowThreshold() {
        // 营业时间 08:00-22:00，历史日均电量 96kWh → 每15分钟均值 = 1.0kWh
        // 阈值 = 1.0 × 50% = 0.5kWh
        // 窗口平均电量 = 0.1kWh < 0.5kWh → 命中
        UserInfo userInfo = buildUserInfo(LocalTime.of(8, 0), LocalTime.of(22, 0), 96.0);

        List<MeterSamplePoint> points = new ArrayList<>();
        points.add(buildPoint(33, 0.1, timeOf(8, 0)));   // 08:00
        points.add(buildPoint(34, 0.1, timeOf(8, 15)));  // 08:15
        points.add(buildPoint(35, 0.1, timeOf(8, 30)));  // 08:30
        points.add(buildPoint(36, 0.1, timeOf(8, 45)));  // 08:45

        AnalyzeContextDTO context = buildContext(userInfo, points);
        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertTrue(result.isHit());
        assertEquals("B014", result.getRuleCode());
        System.out.println("[命中] " + result.getHitReason());
        System.out.println("  实际值: " + result.getActualValue());
        System.out.println("  阈值: " + result.getThresholdValue());
    }

    @Test
    @DisplayName("营业时间内电量正常 → 不应命中")
    void shouldNotHit_whenEnergyNormal() {
        // 历史日均 96kWh → 每15分钟均值 = 1.0kWh → 阈值 0.5kWh
        // 窗口平均电量 = 0.8kWh > 0.5kWh → 不命中
        UserInfo userInfo = buildUserInfo(LocalTime.of(8, 0), LocalTime.of(22, 0), 96.0);

        List<MeterSamplePoint> points = new ArrayList<>();
        points.add(buildPoint(33, 0.8, timeOf(10, 0)));
        points.add(buildPoint(34, 0.9, timeOf(10, 15)));
        points.add(buildPoint(35, 0.7, timeOf(10, 30)));
        points.add(buildPoint(36, 0.8, timeOf(10, 45)));

        AnalyzeContextDTO context = buildContext(userInfo, points);
        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 电量正常，平均约0.8kWh");
    }

    @Test
    @DisplayName("最新采样点不在营业时间内 → 不应命中")
    void shouldNotHit_whenOutsideBusinessHours() {
        // 营业时间 08:00-22:00，采样点在 06:00（营业时间外）
        UserInfo userInfo = buildUserInfo(LocalTime.of(8, 0), LocalTime.of(22, 0), 96.0);

        List<MeterSamplePoint> points = new ArrayList<>();
        points.add(buildPoint(21, 0.01, timeOf(5, 0)));
        points.add(buildPoint(22, 0.01, timeOf(5, 15)));
        points.add(buildPoint(23, 0.01, timeOf(5, 30)));
        points.add(buildPoint(24, 0.01, timeOf(5, 45)));  // 最新点在 05:45

        AnalyzeContextDTO context = buildContext(userInfo, points);
        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 采样时间不在营业时间08:00-22:00内");
    }

    @Test
    @DisplayName("无营业时间配置 → 不应命中")
    void shouldNotHit_whenNoBusinessHoursConfigured() {
        UserInfo userInfo = UserInfo.builder()
                .userType("BUSINESS")
                .historyAvgDailyEnergy(BigDecimal.valueOf(96.0))
                .build(); // 无营业时间

        List<MeterSamplePoint> points = List.of(
                buildPoint(33, 0.01, timeOf(10, 0))
        );

        AnalyzeContextDTO context = buildContext(userInfo, points);
        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
    }

    @Test
    @DisplayName("历史日均电量为0 → 不应命中")
    void shouldNotHit_whenHistoryAvgDailyEnergyIsZero() {
        UserInfo userInfo = buildUserInfo(LocalTime.of(8, 0), LocalTime.of(22, 0), 0.0);

        List<MeterSamplePoint> points = List.of(
                buildPoint(33, 0.01, timeOf(10, 0))
        );

        AnalyzeContextDTO context = buildContext(userInfo, points);
        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
    }

    @Test
    @DisplayName("采样点列表为空 → 不应命中")
    void shouldNotHit_whenNoSamplePoints() {
        UserInfo userInfo = buildUserInfo(LocalTime.of(8, 0), LocalTime.of(22, 0), 96.0);

        AnalyzeContextDTO context = buildContext(userInfo, Collections.emptyList());
        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
    }

    @Test
    @DisplayName("跨午夜营业时间（22:00-02:00），夜间低电量 → 应命中")
    void shouldHit_whenCrossMidnightBusinessHours() {
        // 营业时间 22:00-02:00，历史日均 96kWh
        UserInfo userInfo = buildUserInfo(LocalTime.of(22, 0), LocalTime.of(2, 0), 96.0);

        List<MeterSamplePoint> points = new ArrayList<>();
        points.add(buildPoint(89, 0.05, timeOf(22, 0)));
        points.add(buildPoint(90, 0.05, timeOf(22, 15)));
        points.add(buildPoint(91, 0.05, timeOf(22, 30)));
        points.add(buildPoint(92, 0.05, timeOf(22, 45)));

        AnalyzeContextDTO context = buildContext(userInfo, points);
        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertTrue(result.isHit());
        System.out.println("[命中] 跨午夜营业时间22:00-02:00内电量偏低");
    }
}
