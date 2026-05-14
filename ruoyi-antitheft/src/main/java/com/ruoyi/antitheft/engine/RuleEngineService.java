package com.ruoyi.antitheft.engine;

import com.ruoyi.antitheft.domain.RiskRuleConfig;
import com.ruoyi.antitheft.domain.dto.AnalyzeContextDTO;
import com.ruoyi.antitheft.domain.dto.RiskScoreResultDTO;
import com.ruoyi.antitheft.domain.dto.RuleHitDetailDTO;
import com.ruoyi.antitheft.mapper.RiskRuleConfigMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 规则引擎入口服务 -- 整个风控分析的核心编排器
 *
 * 采用「策略模式 + 自注册」机制：
 *   1. 所有继承 AbstractRule 并标注 @Component 的规则类，Spring 会自动注入到 ruleList 中
 *   2. @PostConstruct 初始化时，按 ruleCode 注册到 ruleMap（如 "P001" -> P001Rule 实例）
 *   3. 调用 analyze() 时，根据用户类型和电表类型查数据库获取启用的规则配置，
 *      逐条匹配对应的规则实现类并执行判断，最后汇总评分
 *
 * 新增规则时只需：
 *   1. 在 engine/single/ 或 engine/three/ 下新建类继承 AbstractRule，加 @Component 注解
 *   2. 在 risk_rule_config 表中插入该规则的配置记录（编号、阈值、分值等）
 *   3. 无需修改本引擎服务的任何代码
 *
 * 执行流程：
 *   AnalyzeContext（组装数据）
 *     -> analyze() 查询启用规则配置
 *     -> 遍历规则配置，从 ruleMap 找到对应实现类执行 evaluate()
 *     -> 收集所有 RuleHitDetail
 *     -> RiskScoreCalculator 汇总评分和等级
 *     -> 返回 RiskScoreResult
 */
@Service
public class RuleEngineService {

    private static final Logger log = LoggerFactory.getLogger(RuleEngineService.class);

    /** ruleCode -> AbstractRule 实现 */
    private final Map<String, AbstractRule> ruleMap = new LinkedHashMap<>();

    @Autowired
    private List<AbstractRule> ruleList;

    @Autowired
    private RiskRuleConfigMapper riskRuleConfigMapper;

    @Autowired
    private RiskScoreCalculator riskScoreCalculator;

    /**
     * Spring 容器启动完成后自动执行，将所有 AbstractRule 实现类注册到 ruleMap 中。
     * 注册时以 ruleCode 为 key（如 "P001"），规则实例为 value。
     * 后续 analyze() 方法通过 ruleCode 查找对应的规则实现类来执行判断。
     */
    @PostConstruct
    public void init() {
        for (AbstractRule rule : ruleList) {
            ruleMap.put(rule.getRuleCode(), rule);
            log.info("注册规则: {}", rule.getRuleCode());
        }
        log.info("规则引擎初始化完成，共注册 {} 条规则", ruleMap.size());
    }

    /**
     * 对单个电表执行全部适用规则的风险分析。
     *
     * 执行步骤：
     *   1. 从 context 中获取用户类型（PERSONAL/BUSINESS）和电表类型（SINGLE/THREE）
     *   2. 查询 risk_rule_config 表，获取该类型下所有 enabled=1 的规则配置
     *   3. 遍历每条规则配置，从 ruleMap 中找到对应实现类，调用 evaluate() 执行判断
     *   4. 收集所有 RuleHitDetail（包含命中和未命中的），交给 RiskScoreCalculator 汇总
     *   5. 返回综合风险评估结果（总分、等级、命中规则列表等）
     *
     * 如果某个规则配置在数据库中存在但没有对应的 Java 实现类，会记录警告日志并跳过。
     * 如果某个规则执行过程中抛出异常，会记录错误日志并继续执行后续规则，不影响整体分析。
     *
     * @param context 分析上下文，包含用户信息、电表信息、当日采样点、当日事件记录
     * @return 综合风险评估结果，包含总分(0-100)、风险等级、命中规则明细列表
     */
    public RiskScoreResultDTO analyze(AnalyzeContextDTO context) {
        String userType = context.getUserInfo().getUserType();
        String meterType = context.getMeterInfo().getMeterType();

        // 查询该用户类型+电表类型下所有启用的规则配置
        List<RiskRuleConfig> enabledConfigs = riskRuleConfigMapper.selectEnabledRiskRuleConfigList(userType, meterType);

        List<RuleHitDetailDTO> allDetails = new ArrayList<>();

        for (RiskRuleConfig config : enabledConfigs) {
            AbstractRule rule = ruleMap.get(config.getRuleCode());
            if (rule == null) {
                log.warn("规则编号 {} 无对应实现类，跳过", config.getRuleCode());
                continue;
            }
            try {
                RuleHitDetailDTO detail = rule.evaluate(context, config);
                detail.setSampleDate(context.getSampleDate());
                allDetails.add(detail);
                if (detail.isHit()) {
                    log.info("规则 {} 命中, 电表={}, 原因={}", config.getRuleCode(),
                            context.getMeterInfo().getMeterNo(), detail.getHitReason());
                }
            } catch (Exception e) {
                log.error("规则 {} 执行异常, 电表={}", config.getRuleCode(),
                        context.getMeterInfo().getMeterNo(), e);
            }
        }

        return riskScoreCalculator.calculate(allDetails);
    }
}
