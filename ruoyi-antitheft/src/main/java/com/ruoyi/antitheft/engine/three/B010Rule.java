package com.ruoyi.antitheft.engine.three;

import com.ruoyi.antitheft.domain.MeterEventRecord;
import com.ruoyi.antitheft.domain.RiskRuleConfig;
import com.ruoyi.antitheft.domain.dto.AnalyzeContextDTO;
import com.ruoyi.antitheft.domain.dto.RuleHitDetailDTO;
import com.ruoyi.antitheft.engine.AbstractRule;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * B010 恒定磁场干扰
 * 判断条件：磁场干扰标志 = 是，且持续时间 > 60 分钟
 */
@Component
public class B010Rule extends AbstractRule {

    private static final String EVENT_TYPE = "MAGNETIC_INTERFERENCE";

    @Override
    public String getRuleCode() {
        return "B010";
    }

    @Override
    public RuleHitDetailDTO evaluate(AnalyzeContextDTO context, RiskRuleConfig ruleConfig) {
        Map<String, Object> threshold = parseThreshold(ruleConfig.getThresholdJson());

        // 磁场干扰持续时间阈值（秒），默认 60 分钟 = 3600 秒
        int minDurationSeconds = getInt(threshold, "minDurationSeconds", 3600);

        List<MeterEventRecord> events = context.getEventRecords();
        if (events == null || events.isEmpty()) {
            return notHit(ruleConfig);
        }

        // 查找磁场干扰事件中持续时间超过阈值的记录
        int maxDuration = 0;
        for (MeterEventRecord event : events) {
            if (EVENT_TYPE.equals(event.getEventType())) {
                int duration = event.getDuration_seconds();
                if (duration > maxDuration) {
                    maxDuration = duration;
                }
            }
        }

        if (maxDuration > minDurationSeconds) {
            double durationMinutes = maxDuration / 60.0;
            return hit(ruleConfig,
                    String.format("检测到磁场干扰事件，持续时间%.1f分钟，超过阈值%d分钟",
                            durationMinutes, minDurationSeconds / 60),
                    String.format("磁场干扰持续%.1f分钟", durationMinutes),
                    String.format("持续时间>%d分钟", minDurationSeconds / 60),
                    null);
        }

        return notHit(ruleConfig);
    }
}
