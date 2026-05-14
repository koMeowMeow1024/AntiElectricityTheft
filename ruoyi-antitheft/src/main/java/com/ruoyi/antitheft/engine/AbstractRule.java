package com.ruoyi.antitheft.engine;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.antitheft.domain.MeterSamplePoint;
import com.ruoyi.antitheft.domain.RiskRuleConfig;
import com.ruoyi.antitheft.domain.dto.AnalyzeContextDTO;
import com.ruoyi.antitheft.domain.dto.RuleHitDetailDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;

/**
 * 规则抽象基类
 *
 * 所有具体的窃电检测规则（P001、P002、B001 等）都必须继承此类。
 * 子类需要实现两个抽象方法：
 *   1. getRuleCode()  -- 返回规则编号，如 "P001"、"B001"
 *   2. evaluate()     -- 执行具体的规则判断逻辑
 *
 * 本基类提供了以下通用辅助方法，供子类在 evaluate() 中调用：
 *   - parseThreshold()    -- 将数据库中 risk_rule_config.threshold_json 字段解析为 Map，
 *                            使规则阈值可通过前端动态配置，而非硬编码在代码中
 *   - getDouble/getInt()  -- 从阈值 Map 中安全取值，支持默认值兜底
 *   - getLatestPoints()   -- 获取最近 N 个采样点，适用于滑窗类规则（如 P001、B002）
 *   - getLatestPoint()    -- 获取最新一个采样点，适用于当前点判断类规则（如 P002、B001）
 *   - hit() / notHit()    -- 统一构建 RuleHitDetail 返回对象，避免每个规则重复写 Builder
 *
 * 规则的三种常见判断模式：
 *   1. 当前点判断 -- 只看最新一个采样点是否满足条件（如 P002 失压、B007 功率因数为负）
 *   2. 滑窗判断   -- 最近 N 个采样点中至少 M 个命中才算异常（如 P001 零火线、B002 电流不平衡）
 *   3. 日统计判断 -- 基于当日全部采样点或事件记录汇总判断（如 P004 开表盖次数、B011 电流反向比例）
 */
public abstract class AbstractRule {

    protected final Logger log = LoggerFactory.getLogger(getClass());

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    /**
     * 返回该规则对应的规则编号，如 "P001"、"B001"
     */
    public abstract String getRuleCode();

    /**
     * 执行规则判断
     *
     * @param context    分析上下文（包含采样点、事件、电表档案、用户档案）
     * @param ruleConfig 规则配置（包含阈值JSON、风险分等）
     * @return 命中结果；若未命中返回 hit=false 的 RuleHitDetail
     */
    public abstract RuleHitDetailDTO evaluate(AnalyzeContextDTO context, RiskRuleConfig ruleConfig);

    // ==================== 辅助方法 ====================

    /**
     * 将 risk_rule_config 表中的 threshold_json 字段解析为 Map。
     * 每个规则的阈值参数都存储在数据库中，运营人员可在前端管理界面动态调整，
     * 规则代码通过此方法读取阈值，而非硬编码。
     * 解析失败时返回空 Map 并记录错误日志，不会抛出异常导致整个分析中断。
     *
     * @param thresholdJson 数据库中的阈值JSON字符串
     * @return 解析后的阈值键值对
     */
    protected Map<String, Object> parseThreshold(String thresholdJson) {
        try {
            return OBJECT_MAPPER.readValue(thresholdJson, new TypeReference<Map<String, Object>>() {});
        } catch (Exception e) {
            log.error("解析阈值JSON失败, ruleCode={}, json={}", getRuleCode(), thresholdJson, e);
            return Map.of();
        }
    }

    /**
     * 从阈值 Map 中安全获取 double 类型的值。
     * 如果 key 不存在或值为 null，则返回 defaultValue 兜底，
     * 确保即使数据库中阈值配置不完整，规则也能用默认参数正常运行。
     *
     * @param threshold    阈值 Map（由 parseThreshold 方法解析得到）
     * @param key          阈值参数名
     * @param defaultValue 默认值
     * @return 阈值参数值
     */
    protected double getDouble(Map<String, Object> threshold, String key, double defaultValue) {
        Object val = threshold.get(key);
        if (val == null) {
            return defaultValue;
        }
        return ((Number) val).doubleValue();
    }

    /**
     * 从阈值 Map 中安全获取 int 类型的值。
     * 如果 key 不存在或值为 null，则返回 defaultValue 兜底。
     *
     * @param threshold    阈值 Map（由 parseThreshold 方法解析得到）
     * @param key          阈值参数名
     * @param defaultValue 默认值
     * @return 阈值参数值
     */
    protected int getInt(Map<String, Object> threshold, String key, int defaultValue) {
        Object val = threshold.get(key);
        if (val == null) {
            return defaultValue;
        }
        return ((Number) val).intValue();
    }

    /**
     * 获取最近 N 个采样点，用于滑窗类规则判断。
     *
     * 采样点列表要求已按 pointIndex 升序排列（1~96），本方法从列表尾部截取
     * 最后 windowSize 个元素，即时间上最新的 N 个采样点。
     * 例如：当前已采集到第 80 个点，windowSize=4，则返回第 77、78、79、80 个点。
     *
     * 典型使用场景：P001（最近4点中3点零火线异常）、B002（最近4点中3点电流不平衡）
     *
     * @param samplePoints 当日全部采样点列表（已按 pointIndex 升序排列）
     * @param windowSize   滑窗大小，即要取多少个最近的采样点
     * @return 最近 N 个采样点组成的子列表，若入参为空则返回空列表
     */
    protected List<MeterSamplePoint> getLatestPoints(List<MeterSamplePoint> samplePoints, int windowSize) {
        if (samplePoints == null || samplePoints.isEmpty()) {
            return List.of();
        }
        int size = samplePoints.size();
        int fromIndex = Math.max(0, size - windowSize);
        return samplePoints.subList(fromIndex, size);
    }

    /**
     * 获取当前最新的一个采样点，用于「当前点判断」类规则。
     *
     * 典型使用场景：P002（当前点失压判断）、B001（当前点三相失流判断）、
     *              B007（当前点功率因数为负判断）
     *
     * @param samplePoints 当日全部采样点列表（已按 pointIndex 升序排列）
     * @return 最新一个采样点，若列表为空则返回 null
     */
    protected MeterSamplePoint getLatestPoint(List<MeterSamplePoint> samplePoints) {
        if (samplePoints == null || samplePoints.isEmpty()) {
            return null;
        }
        return samplePoints.get(samplePoints.size() - 1);
    }

    /**
     * 构建「未命中」结果。
     * 当规则判断条件不满足时调用此方法，返回 hit=false 的 RuleHitDetail。
     * 未命中的结果也会被引擎收集，便于分析时知道哪些规则被执行但未触发。
     *
     * @param config 当前规则的数据库配置
     * @return hit=false 的 RuleHitDetail 对象
     */
    protected RuleHitDetailDTO notHit(RiskRuleConfig config) {
        return RuleHitDetailDTO.builder()
                .ruleCode(config.getRuleCode())
                .ruleName(config.getRuleName())
                .ruleCategory(config.getRuleCategory())
                .ruleScore(config.getRuleScore())
                .hit(false)
                .build();
    }

    /**
     * 构建「命中」结果。
     * 当规则判断条件满足时调用此方法，返回 hit=true 的 RuleHitDetail，
     * 并携带命中原因、实际值、阈值等详细信息，最终会写入 risk_hit_rule 表。
     *
     * @param config         当前规则的数据库配置
     * @param hitReason      命中原因的文字描述，如 "最近4个采样点中3个点零火线电流异常"
     * @param actualValue    实际值描述，如 "点77[火线=2.50A,零线=4.00A]"
     * @param thresholdValue 阈值描述，如 "窗口4点中>=3点: 火线>1.0A, 零-火>0.5A, 零/火>1.3"
     * @param pointIndex     命中的采样点序号（1-96），部分日统计类规则可传 null
     * @return hit=true 的 RuleHitDetail 对象
     */
    protected RuleHitDetailDTO hit(RiskRuleConfig config, String hitReason, String actualValue, String thresholdValue, Integer pointIndex) {
        return RuleHitDetailDTO.builder()
                .ruleCode(config.getRuleCode())
                .ruleName(config.getRuleName())
                .ruleCategory(config.getRuleCategory())
                .ruleScore(config.getRuleScore())
                .hit(true)
                .hitReason(hitReason)
                .actualValue(actualValue)
                .thresholdValue(thresholdValue)
                .pointIndex(pointIndex)
                .build();
    }
}
