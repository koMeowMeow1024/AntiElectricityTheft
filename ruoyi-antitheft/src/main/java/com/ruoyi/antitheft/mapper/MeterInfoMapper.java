package com.ruoyi.antitheft.mapper;

import com.ruoyi.antitheft.domain.MeterInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 电表信息
 *
 * @author 源吉铃落樱
 */
@Mapper
public interface MeterInfoMapper
{
    /**
     * 查询电表信息列表
     *
     * @param meterInfo 电表信息
     * @return 电表信息集合
     */
    List<MeterInfo> selectMeterInfoList(MeterInfo meterInfo);

    /**
     * 根据ID查询电表信息
     *
     * @param id 电表ID
     * @return 电表信息
     */
    MeterInfo selectMeterInfoById(Long id);

    /**
     * 新增电表信息
     *
     * @param meterInfo 电表信息
     * @return 结果
     */
    int insertMeterInfo(MeterInfo meterInfo);

    /**
     * 修改电表信息
     *
     * @param meterInfo 电表信息
     * @return 结果
     */
    int updateMeterInfo(MeterInfo meterInfo);

    /**
     * 批量删除电表信息
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    int deleteMeterInfoByIds(@Param("ids") Long[] ids);

    /**
     * 校验电表编号唯一
     *
     * @param meterNo 电表编号
     * @param id 电表ID
     * @return 结果
     */
    MeterInfo checkMeterNoUnique(@Param("meterNo") String meterNo, @Param("id") Long id);
}