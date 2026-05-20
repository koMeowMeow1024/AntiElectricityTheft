package com.ruoyi.antitheft.engine.single;

import com.ruoyi.antitheft.domain.MeterEventRecord;
import com.ruoyi.antitheft.domain.RiskRuleConfig;
import com.ruoyi.antitheft.domain.dto.AnalyzeContextDTO;
import com.ruoyi.antitheft.domain.dto.RuleHitDetailDTO;
import com.ruoyi.antitheft.engine.AbstractRule;
import com.ruoyi.antitheft.enums.MeterEventEnum;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * P004 单相开表盖异常
 *
 * 适用对象：个人用户 / 单相表
 * 监测指标：开表盖事件、开盖次数、持续时间
 * 风险分：20分
 * 风险等级建议：低风险
 *
 * 判断条件：
 * 当日开表盖次数 < 50 次，且任意一次开盖持续时间 > 60 秒
 *
 * 异常含义：
 * 电表被非正常开盖且持续时间较长，可能存在篡改电表内部结构、
 * 修改计量参数或窃电行为，需现场核查电表封印和表盖痕迹。
 *
 * 处理建议：建议核查电表封印、表盖痕迹、开盖时间是否异常
 *
 * 阈值 JSON 配置示例（存储在 risk_rule_config.threshold_json 字段中）：
 * {
 * "maxOpenCount": 50,
 * "minDurationSeconds": 60
 * }
 */
@Component
public class P004Rule extends AbstractRule {

    @Override
    public String getRuleCode() {
        return "P004";
    }

    @Override
    public RuleHitDetailDTO evaluate(AnalyzeContextDTO context, RiskRuleConfig ruleConfig) {
        Map<String, Object> threshold = parseThreshold(ruleConfig.getThresholdJson());

        // 读取阈值，取不到则用默认值
        int maxOpenCount = getInt(threshold, "maxOpenCount", 50);
        int minDurationSeconds = getInt(threshold, "minDurationSeconds", 60);

        // 获取电表事件
        List<MeterEventRecord> events = context.getEventRecords();
        if (events == null || events.isEmpty()) {
            return notHit(ruleConfig);
        }

        // 统计开表盖事件：次数 + 最大持续时间
        int openCount = 0;
        int maxDuration = 0;
        for (MeterEventRecord event : events) {
            if (event != null && MeterEventEnum.OPEN_COVER.equals(event.getEventTypeEnum())) {
                openCount++;
                int duration = event.getDuration_seconds();
                if (duration > maxDuration) {
                    maxDuration = duration;
                }
            }
        }

        // 无开表盖事件
        if (openCount == 0) {
            return notHit(ruleConfig);
        }

        // 条件判断：开盖次数 < 50 且 任意一次持续时间 > 60 秒
        if (openCount < maxOpenCount && maxDuration > minDurationSeconds) {
            String actualValue = String.format("开表盖次数:%d次, 最大持续时间:%d秒",
                    openCount, maxDuration);
            String thresholdValue = String.format("开表盖次数<%d次, 持续时间>%d秒",
                    maxOpenCount, minDurationSeconds);
            return hit(ruleConfig,
                    String.format("当日开表盖%d次（<%d次），最大持续时间%d秒（>%d秒）",
                            openCount, maxOpenCount, maxDuration, minDurationSeconds),
                    actualValue,
                    thresholdValue,
                    null);
        }

        // 未命中
        return notHit(ruleConfig);
    }
}
