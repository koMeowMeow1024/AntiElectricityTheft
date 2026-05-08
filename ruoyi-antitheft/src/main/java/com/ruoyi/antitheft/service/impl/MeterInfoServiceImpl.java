package com.ruoyi.antitheft.service.impl;

import com.ruoyi.antitheft.domain.MeterInfo;
import com.ruoyi.antitheft.mapper.MeterInfoMapper;
import com.ruoyi.antitheft.service.IMeterInfoService;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 电表信息
 *
 * @author 源吉铃落樱
 */
@Service
public class MeterInfoServiceImpl implements IMeterInfoService
{
    @Autowired
    private MeterInfoMapper meterInfoMapper;

    /**
     * 查询电表信息列表
     */
    @Override
    public List<MeterInfo> selectMeterInfoList(MeterInfo meterInfo)
    {
        return meterInfoMapper.selectMeterInfoList(meterInfo);
    }

    /**
     * 根据ID查询电表信息
     */
    @Override
    public MeterInfo selectMeterInfoById(Long id)
    {
        return meterInfoMapper.selectMeterInfoById(id);
    }

    /**
     * 校验电表编号是否唯一
     */
    @Override
    public boolean checkMeterNoUnique(MeterInfo meterInfo)
    {
        Long id = meterInfo.getId() == null ? -1L : meterInfo.getId();
        MeterInfo info = meterInfoMapper.checkMeterNoUnique(meterInfo.getMeterNo(), id);
        return info == null;
    }

    /**
     * 新增电表信息
     */
    @Override
    public int insertMeterInfo(MeterInfo meterInfo)
    {
        meterInfo.setCreateTime(DateUtils.getNowDate());
        meterInfo.setUpdateTime(DateUtils.getNowDate());
        return meterInfoMapper.insertMeterInfo(meterInfo);
    }

    /**
     * 修改电表信息
     */
    @Override
    public int updateMeterInfo(MeterInfo meterInfo)
    {
        meterInfo.setUpdateTime(DateUtils.getNowDate());
        return meterInfoMapper.updateMeterInfo(meterInfo);
    }

    /**
     * 批量删除电表信息
     */
    @Override
    public int deleteMeterInfoByIds(Long[] ids)
    {
        return meterInfoMapper.deleteMeterInfoByIds(ids);
    }
}