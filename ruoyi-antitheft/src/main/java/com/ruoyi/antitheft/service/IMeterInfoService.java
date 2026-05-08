package com.ruoyi.antitheft.service;

import com.ruoyi.antitheft.domain.MeterInfo;
import java.util.List;

/**
 * 电表信息
 *
 * @author 源吉铃落樱
 */
public interface IMeterInfoService {
    /**
     * 查询电表信息列表
     */
    List<MeterInfo> selectMeterInfoList(MeterInfo meterInfo);

    /**
     * 根据ID查询电表信息
     */
    MeterInfo selectMeterInfoById(Long id);

    /**
     * 校验电表编号是否唯一
     */
    boolean checkMeterNoUnique(MeterInfo meterInfo);

    /**
     * 新增电表信息
     */
    int insertMeterInfo(MeterInfo meterInfo);

    /**
     * 修改电表信息
     */
    int updateMeterInfo(MeterInfo meterInfo);

    /**
     * 批量删除电表信息
     */
    int deleteMeterInfoByIds(Long[] ids);
}