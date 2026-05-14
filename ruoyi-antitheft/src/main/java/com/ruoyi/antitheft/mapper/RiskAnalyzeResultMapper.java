package com.ruoyi.antitheft.mapper;

import com.ruoyi.antitheft.domain.RiskAnalyzeResult;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 风险分析结果 Mapper
 */
@Mapper
public interface RiskAnalyzeResultMapper {
    /**
     * 根据 ID 查询风险分析结果
     *
     * @param id 主键ID
     * @return 风险分析结果
     */
    RiskAnalyzeResult selectRiskAnalyzeResultById(Long id);

    /**
     * 查询风险分析结果列表
     *
     * @param riskAnalyzeResult 查询条件
     * @return 风险分析结果列表
     */
    List<RiskAnalyzeResult> selectRiskAnalyzeResultList(RiskAnalyzeResult riskAnalyzeResult);

    /**
     * 根据 (meter_id, sample_date, analyze_type) 唯一键查询
     *
     * @param riskAnalyzeResult 含 meterId / sampleDate / analyzeType
     * @return 风险分析结果
     */
    RiskAnalyzeResult selectRiskAnalyzeResultByUniqueKey(RiskAnalyzeResult riskAnalyzeResult);

    /**
     * 新增风险分析结果
     *
     * @param riskAnalyzeResult 风险分析结果
     * @return 影响行数
     */
    int insertRiskAnalyzeResult(RiskAnalyzeResult riskAnalyzeResult);

    /**
     * 修改风险分析结果
     *
     * @param riskAnalyzeResult 风险分析结果
     * @return 影响行数
     */
    int updateRiskAnalyzeResult(RiskAnalyzeResult riskAnalyzeResult);

    /**
     * 根据 ID 删除风险分析结果
     *
     * @param id 主键ID
     * @return 影响行数
     */
    int deleteRiskAnalyzeResultById(Long id);

    /**
     * 批量删除风险分析结果
     *
     * @param ids 主键ID数组
     * @return 影响行数
     */
    int deleteRiskAnalyzeResultByIds(Long[] ids);
}
