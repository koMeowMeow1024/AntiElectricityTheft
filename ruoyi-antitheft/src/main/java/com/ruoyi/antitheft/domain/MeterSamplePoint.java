package com.ruoyi.antitheft.domain;

import com.ruoyi.common.core.domain.BaseEntity;
import com.ruoyi.common.annotation.Excel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 电表96点采样数据对象 meter_sample_point
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class MeterSamplePoint extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;

    /** 用户ID */
    @Excel(name = "用户ID")
    private Long userId;

    /** 电表ID */
    @Excel(name = "电表ID")
    private Long meterId;

    /** 采样日期 */
    @Excel(name = "采样日期")
    private Date sampleDate;

    /** 第几个采样点（1-96） */
    @Excel(name = "采样点序号")
    private Integer pointIndex;

    /** 采集时间 */
    @Excel(name = "采集时间")
    private Date collectTime;

    /** 单相电压 */
    @Excel(name = "电压")
    private BigDecimal voltage;

    /** 火线电流 */
    @Excel(name = "火线电流")
    private BigDecimal liveCurrent;

    /** 零线电流 */
    @Excel(name = "零线电流")
    private BigDecimal neutralCurrent;

    /** A相电压 */
    @Excel(name = "A相电压")
    private BigDecimal ua;

    /** B相电压 */
    @Excel(name = "B相电压")
    private BigDecimal ub;

    /** C相电压 */
    @Excel(name = "C相电压")
    private BigDecimal uc;

    /** A相电流 */
    @Excel(name = "A相电流")
    private BigDecimal ia;

    /** B相电流 */
    @Excel(name = "B相电流")
    private BigDecimal ib;

    /** C相电流 */
    @Excel(name = "C相电流")
    private BigDecimal ic;

    /** 本周期正向有功电量 */
    @Excel(name = "正向电量")
    private BigDecimal activeEnergy;

    /** 本周期反向有功电量 */
    @Excel(name = "反向电量")
    private BigDecimal reverseEnergy;

    /** 当日累计正向有功电量 */
    @Excel(name = "累计正向电量")
    private BigDecimal totalActiveEnergy;

    /** 当日累计反向有功电量 */
    @Excel(name = "累计反向电量")
    private BigDecimal totalReverseEnergy;

    /** 有功功率 */
    @Excel(name = "有功功率")
    private BigDecimal activePower;

    /** 无功功率 */
    @Excel(name = "无功功率")
    private BigDecimal reactivePower;

    /** 视在功率 */
    @Excel(name = "视在功率")
    private BigDecimal apparentPower;

    /** 总功率因数 */
    @Excel(name = "总功率因数")
    private BigDecimal powerFactor;

    /** A相功率因数 */
    @Excel(name = "A相功率因数")
    private BigDecimal powerFactorA;

    /** B相功率因数 */
    @Excel(name = "B相功率因数")
    private BigDecimal powerFactorB;

    /** C相功率因数 */
    @Excel(name = "C相功率因数")
    private BigDecimal powerFactorC;

    /** 线损率 */
    @Excel(name = "线损率")
    private BigDecimal lineLossRate;

    /** 电表是否在线：1在线 0离线 */
    @Excel(name = "是否在线")
    private Integer meterOnline;

    /** 数据质量：NORMAL正常 MISSING缺失 ABNORMAL异常 */
    @Excel(name = "数据质量")
    private String dataQuality;
}