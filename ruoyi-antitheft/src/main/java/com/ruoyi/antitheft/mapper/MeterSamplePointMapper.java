package com.ruoyi.antitheft.mapper;

import com.ruoyi.antitheft.domain.MeterSamplePoint;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 电表96点采样数据 Mapper接口
 */
@Mapper
public interface MeterSamplePointMapper {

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
    public int deleteMeterSamplePointById(Long id);

    /**
     * 批量删除
     */
    public int deleteMeterSamplePointByIds(Long[] ids);

    /**
     * 根据唯一索引查询（meter_id + date + point）
     */
    public MeterSamplePoint selectByMeterDatePoint(Long meterId, java.util.Date sampleDate, Integer pointIndex);
}