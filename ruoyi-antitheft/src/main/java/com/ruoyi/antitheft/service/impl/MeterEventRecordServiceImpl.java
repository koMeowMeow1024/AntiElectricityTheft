package com.ruoyi.antitheft.service.impl;

import com.ruoyi.antitheft.domain.MeterEventRecord;
import com.ruoyi.antitheft.mapper.MeterEventRecordMapper;
import com.ruoyi.antitheft.service.IMeterEventRecordService;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 电表事件记录

 */
@Service
public class MeterEventRecordServiceImpl implements IMeterEventRecordService {

    @Autowired
    private MeterEventRecordMapper meterEventRecordMapper;

    /**
     * 查询电表事件记录列表
     */
    @Override
    public List<MeterEventRecord> selectMeterEventRecordList(MeterEventRecord meterEventRecord) {
        return meterEventRecordMapper.selectMeterEventRecordList(meterEventRecord);
    }

    /**
     * 根据ID查询电表事件记录
     */
    @Override
    public MeterEventRecord selectMeterEventRecordById(Long id) {
        return meterEventRecordMapper.selectMeterEventRecordById(id);
    }

    /**
     * 校验事件记录是否重复
     */
    @Override
    public boolean checkEventDuplicate(MeterEventRecord meterEventRecord) {
        Long id = meterEventRecord.getId() == null ? -1L : meterEventRecord.getId();
        MeterEventRecord existRecord = meterEventRecordMapper.checkEventDuplicate(
                meterEventRecord.getMeterId(),
                meterEventRecord.getSampleDate(),
                meterEventRecord.getPointIndex(),
                meterEventRecord.getEventType(),
                meterEventRecord.getEventStartTime(),
                id
        );
        return existRecord == null;
    }

    /**
     * 新增电表事件记录
     */
    @Override
    public int insertMeterEventRecord(MeterEventRecord meterEventRecord) {
        // 设置创建时间和更新时间
        meterEventRecord.setCreateTime(DateUtils.getNowDate());
        meterEventRecord.setUpdateTime(DateUtils.getNowDate());
        return meterEventRecordMapper.insertMeterEventRecord(meterEventRecord);
    }

    /**
     * 修改电表事件记录
     */
    @Override
    public int updateMeterEventRecord(MeterEventRecord meterEventRecord) {
        // 设置更新时间
        meterEventRecord.setUpdateTime(DateUtils.getNowDate());
        return meterEventRecordMapper.updateMeterEventRecord(meterEventRecord);
    }

    /**
     * 批量删除电表事件记录
     */
    @Override
    public int deleteMeterEventRecordByIds(Long[] ids) {
        return meterEventRecordMapper.deleteMeterEventRecordByIds(ids);
    }
}