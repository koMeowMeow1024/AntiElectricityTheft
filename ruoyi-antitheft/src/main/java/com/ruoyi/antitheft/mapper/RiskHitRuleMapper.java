package com.ruoyi.antitheft.mapper;

import com.ruoyi.antitheft.domain.RiskHitRule;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;

/**
 * 命中规则明细Mapper接口
 *
 * @author Bernice
 * @date 2026-5-9
 */
@Mapper
public interface RiskHitRuleMapper {

    /**
     * 查询命中规则明细列表
     *
     * @param riskHitRule 查询条件
     * @return 命中规则明细集合
     */
    public List<RiskHitRule> selectRiskHitRuleList(RiskHitRule riskHitRule);

    /**
     * 根据ID查询命中规则明细
     *
     * @param id 主键ID
     * @return 命中规则明细
     */
    public RiskHitRule selectRiskHitRuleById(Long id);

    /**
     * 新增命中规则明细
     *
     * @param riskHitRule 命中规则明细
     * @return 结果
     */
    public int insertRiskHitRule(RiskHitRule riskHitRule);

    /**
     * 修改命中规则明细
     *
     * @param riskHitRule 命中规则明细
     * @return 结果
     */
    public int updateRiskHitRule(RiskHitRule riskHitRule);

    /**
     * 根据ID删除命中规则明细
     *
     * @param id 主键ID
     * @return 结果
     */
    public int deleteRiskHitRuleById(Long id);

    /**
     * 批量删除命中规则明细
     *
     * @param ids 需要删除的主键ID数组
     * @return 结果
     */
    public int deleteRiskHitRuleByIds(Long[] ids);
}