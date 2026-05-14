package com.ruoyi.antitheft.service;

import com.ruoyi.antitheft.domain.MeterEventRecord;
import java.util.List;

/**
 * 电表事件记录 Service 接口
 *
 */
public interface IMeterEventRecordService {

    /**
     * 查询电表事件记录列表
     *
     * @param meterEventRecord 查询条件
     * @return 事件记录集合
     */
    List<MeterEventRecord> selectMeterEventRecordList(MeterEventRecord meterEventRecord);

    /**
     * 根据ID查询电表事件记录
     *
     * @param id 事件记录ID
     * @return 事件记录
     */
    MeterEventRecord selectMeterEventRecordById(Long id);

    /**
     * 校验事件记录是否重复
     *
     * @param meterEventRecord 事件记录对象
     * @return true=唯一，false=已存在
     */
    boolean checkEventDuplicate(MeterEventRecord meterEventRecord);

    /**
     * 新增电表事件记录
     *
     * @param meterEventRecord 事件记录
     * @return 影响行数
     */
    int insertMeterEventRecord(MeterEventRecord meterEventRecord);

    /**
     * 修改电表事件记录
     *
     * @param meterEventRecord 事件记录
     * @return 影响行数
     */
    int updateMeterEventRecord(MeterEventRecord meterEventRecord);

    /**
     * 批量删除电表事件记录
     *
     * @param ids 需要删除的数据ID数组
     * @return 影响行数
     */
    int deleteMeterEventRecordByIds(Long[] ids);
}