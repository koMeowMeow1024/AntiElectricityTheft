package com.ruoyi.antitheft.service;

import com.ruoyi.antitheft.domain.MeterSamplePoint;

import java.util.List;

/**
 * 电表96点采样数据 Service接口
 */
public interface MeterSamplePointService {

    /**
     * 根据ID查询
     */
    public MeterSamplePoint selectMeterSamplePointById(Long id);

    /**
     * 查询列表
     */
    public List<MeterSamplePoint> selectMeterSamplePointList(MeterSamplePoint meterSamplePoint);

    /**
     * 新增
     */
    public int insertMeterSamplePoint(MeterSamplePoint meterSamplePoint);

    /**
     * 修改
     */
    public int updateMeterSamplePoint(MeterSamplePoint meterSamplePoint);

    /**
     * 删除
     */
    public int deleteMeterSamplePointByIds(Long[] ids);

    /**
     * 删除单个
     */
    public int deleteMeterSamplePointById(Long id);

    /**
     * 唯一性校验（meter_id + date + point）
     */
    public boolean checkMeterSamplePointUnique(MeterSamplePoint meterSamplePoint);
}