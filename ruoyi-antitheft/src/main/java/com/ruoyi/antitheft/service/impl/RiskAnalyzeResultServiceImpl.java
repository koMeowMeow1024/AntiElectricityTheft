package com.ruoyi.antitheft.service.impl;

import com.ruoyi.antitheft.domain.RiskAnalyzeResult;
import com.ruoyi.antitheft.mapper.RiskAnalyzeResultMapper;
import com.ruoyi.antitheft.service.IRiskAnalyzeResultService;
import com.ruoyi.common.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 风险分析结果 Service 实现
 */
@Service
public class RiskAnalyzeResultServiceImpl implements IRiskAnalyzeResultService {
    @Autowired
    private RiskAnalyzeResultMapper riskAnalyzeResultMapper;

    @Override
    public RiskAnalyzeResult selectRiskAnalyzeResultById(Long id) {
        return riskAnalyzeResultMapper.selectRiskAnalyzeResultById(id);
    }

    @Override
    public List<RiskAnalyzeResult> selectRiskAnalyzeResultList(RiskAnalyzeResult riskAnalyzeResult) {
        return riskAnalyzeResultMapper.selectRiskAnalyzeResultList(riskAnalyzeResult);
    }

    @Override
    public int insertRiskAnalyzeResult(RiskAnalyzeResult riskAnalyzeResult) {
        return riskAnalyzeResultMapper.insertRiskAnalyzeResult(riskAnalyzeResult);
    }

    @Override
    public int updateRiskAnalyzeResult(RiskAnalyzeResult riskAnalyzeResult) {
        return riskAnalyzeResultMapper.updateRiskAnalyzeResult(riskAnalyzeResult);
    }

    @Override
    public int deleteRiskAnalyzeResultByIds(Long[] ids) {
        return riskAnalyzeResultMapper.deleteRiskAnalyzeResultByIds(ids);
    }

    @Override
    public boolean checkRiskAnalyzeResultUnique(RiskAnalyzeResult riskAnalyzeResult) {
        // 唯一键三元组缺失时，让 Mapper 层 NOT NULL 约束去拒绝，这里视为通过
        if (riskAnalyzeResult.getMeterId() == null
                || riskAnalyzeResult.getSampleDate() == null
                || StringUtils.isEmpty(riskAnalyzeResult.getAnalyzeType())) {
            return true;
        }
        Long id = StringUtils.isNull(riskAnalyzeResult.getId()) ? -1L : riskAnalyzeResult.getId();
        RiskAnalyzeResult dbResult = riskAnalyzeResultMapper.selectRiskAnalyzeResultByUniqueKey(riskAnalyzeResult);
        // 新增时要求不存在同唯一键记录；编辑时允许命中当前记录自身。
        return StringUtils.isNull(dbResult) || dbResult.getId().longValue() == id.longValue();
    }
}
