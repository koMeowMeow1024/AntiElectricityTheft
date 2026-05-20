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
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("B011 三相电流反向规则测试")
class B011RuleTest {

    private B011Rule rule;
    private RiskRuleConfig ruleConfig;

    @BeforeEach
    void setUp() {
        rule = new B011Rule();
        ruleConfig = RiskRuleConfig.builder()
                .ruleCode("B011")
                .ruleName("三相电流反向")
                .ruleCategory("电流类")
                .ruleScore(35)
                .riskLevel("HIGH")
                .thresholdJson("{\"minSamplePoints\": 16, \"negativeRatioThreshold\": 0.6}")
                .build();
    }

    private AnalyzeContextDTO buildContext(List<MeterSamplePoint> samplePoints) {
        return AnalyzeContextDTO.builder()
                .userInfo(UserInfo.builder().userType("BUSINESS").build())
                .meterInfo(MeterInfo.builder().meterType("THREE").meterNo("M001").build())
                .sampleDate(new Date())
                .samplePoints(samplePoints)
                .eventRecords(Collections.emptyList())
                .build();
    }

    private MeterSamplePoint buildPoint(int index, double ia, double ib, double ic) {
        return MeterSamplePoint.builder()
                .pointIndex(index)
                .ia(BigDecimal.valueOf(ia))
                .ib(BigDecimal.valueOf(ib))
                .ic(BigDecimal.valueOf(ic))
                .build();
    }

    @Test
    @DisplayName("20个采样点中15个负电流(75%) → 应命中")
    void shouldHit_whenNegativeRatioExceeds60Percent() {
        List<MeterSamplePoint> points = new ArrayList<>();
        // 15个负电流点
        for (int i = 1; i <= 15; i++) {
            points.add(buildPoint(i, -5.0, 3.0, 4.0)); // A相电流为负
        }
        // 5个正常点
        for (int i = 16; i <= 20; i++) {
            points.add(buildPoint(i, 5.0, 3.0, 4.0));
        }

        AnalyzeContextDTO context = buildContext(points);
        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertTrue(result.isHit());
        assertEquals("B011", result.getRuleCode());
        System.out.println("[命中] " + result.getHitReason());
        System.out.println("  实际值: " + result.getActualValue());
    }

    @Test
    @DisplayName("20个采样点中5个负电流(25%) → 不应命中")
    void shouldNotHit_whenNegativeRatioBelow60Percent() {
        List<MeterSamplePoint> points = new ArrayList<>();
        // 5个负电流点
        for (int i = 1; i <= 5; i++) {
            points.add(buildPoint(i, -5.0, 3.0, 4.0));
        }
        // 15个正常点
        for (int i = 6; i <= 20; i++) {
            points.add(buildPoint(i, 5.0, 3.0, 4.0));
        }

        AnalyzeContextDTO context = buildContext(points);
        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 负电流占比25%，低于阈值60%");
    }

    @Test
    @DisplayName("采样点数不足16个 → 不应命中")
    void shouldNotHit_whenInsufficientSamplePoints() {
        List<MeterSamplePoint> points = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            points.add(buildPoint(i, -5.0, -3.0, -4.0)); // 全部负电流
        }

        AnalyzeContextDTO context = buildContext(points);
        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 采样点数仅10个，不足16个");
    }

    @Test
    @DisplayName("恰好60%负电流 → 不应命中（需>60%）")
    void shouldNotHit_whenExactly60Percent() {
        List<MeterSamplePoint> points = new ArrayList<>();
        // 20个点中12个负电流 = 60%
        for (int i = 1; i <= 12; i++) {
            points.add(buildPoint(i, -5.0, 3.0, 4.0));
        }
        for (int i = 13; i <= 20; i++) {
            points.add(buildPoint(i, 5.0, 3.0, 4.0));
        }

        AnalyzeContextDTO context = buildContext(points);
        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
        System.out.println("[未命中] 负电流占比恰好60%，不满足>60%条件");
    }

    @Test
    @DisplayName("B/C相电流为负也能检测到")
    void shouldHit_whenBOrCPhaseNegative() {
        List<MeterSamplePoint> points = new ArrayList<>();
        // 16个点，B相和C相交替为负
        for (int i = 1; i <= 16; i++) {
            if (i % 2 == 0) {
                points.add(buildPoint(i, 5.0, -3.0, 4.0)); // B相负
            } else {
                points.add(buildPoint(i, 5.0, 3.0, -4.0)); // C相负
            }
        }

        AnalyzeContextDTO context = buildContext(points);
        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertTrue(result.isHit());
        System.out.println("[命中] B/C相交替负电流，占比100%");
    }

    @Test
    @DisplayName("采样点列表为空 → 不应命中")
    void shouldNotHit_whenSamplePointsEmpty() {
        AnalyzeContextDTO context = buildContext(Collections.emptyList());
        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
    }

    @Test
    @DisplayName("采样点列表为null → 不应命中")
    void shouldNotHit_whenSamplePointsNull() {
        AnalyzeContextDTO context = buildContext(null);
        RuleHitDetailDTO result = rule.evaluate(context, ruleConfig);

        assertFalse(result.isHit());
    }
}
