package com.ruoyi.antitheft.service;

import com.ruoyi.antitheft.domain.RiskAnalyzeResult;

import java.util.List;

/**
 * 风险分析结果 Service 接口
 */
public interface IRiskAnalyzeResultService {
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
     * 批量删除风险分析结果
     *
     * @param ids 主键ID数组
     * @return 影响行数
     */
    int deleteRiskAnalyzeResultByIds(Long[] ids);

    /**
     * 校验 (电表ID + 数据日期 + 分析类型) 是否唯一
     *
     * @param riskAnalyzeResult 风险分析结果
     * @return true 表示唯一，false 表示不唯一
     */
    boolean checkRiskAnalyzeResultUnique(RiskAnalyzeResult riskAnalyzeResult);
}
