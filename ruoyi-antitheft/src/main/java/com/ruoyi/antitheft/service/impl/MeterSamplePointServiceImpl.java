package com.ruoyi.antitheft.service.impl;

import com.ruoyi.antitheft.domain.MeterSamplePoint;
import com.ruoyi.antitheft.mapper.MeterSamplePointMapper;
import com.ruoyi.antitheft.service.MeterSamplePointService;
import com.ruoyi.common.constant.UserConstants;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 电表96点采样数据 Service业务层处理
 */
@Service
public class MeterSamplePointServiceImpl implements MeterSamplePointService {

    @Autowired
    private MeterSamplePointMapper meterSamplePointMapper;

    /**
     * 根据ID查询
     */
    @Override
    public MeterSamplePoint selectMeterSamplePointById(Long id) {
        return meterSamplePointMapper.selectMeterSamplePointById(id);
    }

    /**
     * 查询列表
     */
    @Override
    public List<MeterSamplePoint> selectMeterSamplePointList(MeterSamplePoint meterSamplePoint) {
        return meterSamplePointMapper.selectMeterSamplePointList(meterSamplePoint);
    }

    /**
     * 新增
     */
    @Override
    public int insertMeterSamplePoint(MeterSamplePoint meterSamplePoint) {
        meterSamplePoint.setCreateTime(DateUtils.getNowDate());
        return meterSamplePointMapper.insertMeterSamplePoint(meterSamplePoint);
    }

    /**
     * 修改
     */
    @Override
    public int updateMeterSamplePoint(MeterSamplePoint meterSamplePoint) {
        return meterSamplePointMapper.updateMeterSamplePoint(meterSamplePoint);
    }

    /**
     * 批量删除
     */
    @Override
    public int deleteMeterSamplePointByIds(Long[] ids) {
        return meterSamplePointMapper.deleteMeterSamplePointByIds(ids);
    }

    /**
     * 删除单个
     */
    @Override
    public int deleteMeterSamplePointById(Long id) {
        return meterSamplePointMapper.deleteMeterSamplePointById(id);
    }

    /**
     * 唯一性校验
     * (meter_id + sample_date + point_index)
     */
    @Override
    public boolean checkMeterSamplePointUnique(MeterSamplePoint meterSamplePoint) {

        MeterSamplePoint exist = meterSamplePointMapper.selectByMeterDatePoint(
                meterSamplePoint.getMeterId(),
                meterSamplePoint.getSampleDate(),
                meterSamplePoint.getPointIndex()
        );

        Long id = meterSamplePoint.getId();

        // 不存在 或 是自己 → 唯一
        return (exist == null || exist.getId().equals(id));
    }

}