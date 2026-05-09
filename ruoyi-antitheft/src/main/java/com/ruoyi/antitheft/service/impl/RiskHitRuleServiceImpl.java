package com.ruoyi.antitheft.service.impl;

import com.ruoyi.antitheft.domain.RiskHitRule;
import com.ruoyi.antitheft.mapper.RiskHitRuleMapper;
import com.ruoyi.antitheft.service.IRiskHitRuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * 命中规则明细Service业务层处理
 *
 * @author Bernice
 * @date 2026-5-9
 */
@Service
public class RiskHitRuleServiceImpl implements IRiskHitRuleService {

    @Autowired
    private RiskHitRuleMapper riskHitRuleMapper;

    /**
     * 查询命中规则明细列表
     *
     * @param riskHitRule 查询条件
     * @return 命中规则明细集合
     */
    @Override
    public List<RiskHitRule> selectRiskHitRuleList(RiskHitRule riskHitRule) {
        return riskHitRuleMapper.selectRiskHitRuleList(riskHitRule);
    }

    /**
     * 根据ID查询命中规则明细
     *
     * @param id 主键ID
     * @return 命中规则明细
     */
    @Override
    public RiskHitRule selectRiskHitRuleById(Long id) {
        return riskHitRuleMapper.selectRiskHitRuleById(id);
    }

    /**
     * 新增命中规则明细
     *
     * @param riskHitRule 命中规则明细
     * @return 结果
     */
    @Override
    public int insertRiskHitRule(RiskHitRule riskHitRule) {
        return riskHitRuleMapper.insertRiskHitRule(riskHitRule);
    }

    /**
     * 修改命中规则明细
     *
     * @param riskHitRule 命中规则明细
     * @return 结果
     */
    @Override
    public int updateRiskHitRule(RiskHitRule riskHitRule) {
        return riskHitRuleMapper.updateRiskHitRule(riskHitRule);
    }

    /**
     * 批量删除命中规则明细
     *
     * @param ids 需要删除的主键ID数组
     * @return 结果
     */
    @Override
    public int deleteRiskHitRuleByIds(Long[] ids) {
        return riskHitRuleMapper.deleteRiskHitRuleByIds(ids);
    }

    /**
     * 根据ID删除命中规则明细
     *
     * @param id 主键ID
     * @return 结果
     */
    @Override
    public int deleteRiskHitRuleById(Long id) {
        return riskHitRuleMapper.deleteRiskHitRuleById(id);
    }
}