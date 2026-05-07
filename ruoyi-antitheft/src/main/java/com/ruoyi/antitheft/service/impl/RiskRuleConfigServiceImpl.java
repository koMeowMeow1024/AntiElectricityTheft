package com.ruoyi.antitheft.service.impl;

import com.ruoyi.antitheft.domain.RiskRuleConfig;
import com.ruoyi.antitheft.mapper.RiskRuleConfigMapper;
import com.ruoyi.antitheft.service.IRiskRuleConfigService;
import com.ruoyi.common.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 风险规则配置 Service 实现
 */
@Service
public class RiskRuleConfigServiceImpl implements IRiskRuleConfigService {
    @Autowired
    private RiskRuleConfigMapper riskRuleConfigMapper;

    @Override
    public RiskRuleConfig selectRiskRuleConfigById(Long id) {
        return riskRuleConfigMapper.selectRiskRuleConfigById(id);
    }

    @Override
    public List<RiskRuleConfig> selectRiskRuleConfigList(RiskRuleConfig riskRuleConfig) {
        return riskRuleConfigMapper.selectRiskRuleConfigList(riskRuleConfig);
    }

    @Override
    public List<RiskRuleConfig> selectEnabledRiskRuleConfigList(String userType, String meterType) {
        return riskRuleConfigMapper.selectEnabledRiskRuleConfigList(userType, meterType);
    }

    @Override
    public int insertRiskRuleConfig(RiskRuleConfig riskRuleConfig) {
        return riskRuleConfigMapper.insertRiskRuleConfig(riskRuleConfig);
    }

    @Override
    public int updateRiskRuleConfig(RiskRuleConfig riskRuleConfig) {
        return riskRuleConfigMapper.updateRiskRuleConfig(riskRuleConfig);
    }

    @Override
    public int deleteRiskRuleConfigByIds(Long[] ids) {
        return riskRuleConfigMapper.deleteRiskRuleConfigByIds(ids);
    }

    @Override
    public boolean checkRuleCodeUnique(RiskRuleConfig riskRuleConfig) {
        Long id = StringUtils.isNull(riskRuleConfig.getId()) ? -1L : riskRuleConfig.getId();
        RiskRuleConfig dbConfig = riskRuleConfigMapper.selectRiskRuleConfigByRuleCode(riskRuleConfig.getRuleCode());
        return StringUtils.isNull(dbConfig) || dbConfig.getId().longValue() == id.longValue();
    }
}