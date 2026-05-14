package com.ruoyi.antitheft.mapper;

import com.ruoyi.antitheft.domain.MeterEventRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 电表事件记录
 */
@Mapper
public interface MeterEventRecordMapper {

    /**
     * 查询电表事件记录列表
     *
     * @param meterEventRecord 电表事件记录
     * @return 电表事件记录集合
     */
    List<MeterEventRecord> selectMeterEventRecordList(MeterEventRecord meterEventRecord);

    /**
     * 根据ID查询电表事件记录
     *
     * @param id 事件记录ID
     * @return 电表事件记录
     */
    MeterEventRecord selectMeterEventRecordById(Long id);

    /**
     * 新增电表事件记录
     *
     * @param meterEventRecord 电表事件记录
     * @return 结果
     */
    int insertMeterEventRecord(MeterEventRecord meterEventRecord);

    /**
     * 修改电表事件记录
     *
     * @param meterEventRecord 电表事件记录
     * @return 结果
     */
    int updateMeterEventRecord(MeterEventRecord meterEventRecord);

    /**
     * 批量删除电表事件记录
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    int deleteMeterEventRecordByIds(@Param("ids") Long[] ids);

    /**
     * 校验事件记录是否重复（同一电表、同一采集点、同一事件类型、相同开始时间）
     *
     * @param meterId 电表ID
     * @param sampleDate 采样日期
     * @param pointIndex 采集点
     * @param eventType 事件类型
     * @param eventStartTime 事件开始时间
     * @param id 事件记录ID（修改时排除自身）
     * @return 结果
     */
    MeterEventRecord checkEventDuplicate(@Param("meterId") Long meterId,
                                         @Param("sampleDate") String sampleDate,
                                         @Param("pointIndex") Integer pointIndex,
                                         @Param("eventType") String eventType,
                                         @Param("eventStartTime") String eventStartTime,
                                         @Param("id") Long id);
}