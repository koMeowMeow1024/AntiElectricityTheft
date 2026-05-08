package com.ruoyi.antitheft.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.annotation.Excel.ColumnType;
import com.ruoyi.common.core.domain.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 电表信息表 meter_info
 *
 * @Author: 源吉铃落樱
 * @CreateTime: 2026-05-08
 * @Email: 3517378931@qq.com
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class MeterInfo extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @Excel(name = "主键ID", cellType = ColumnType.NUMERIC)
    private Long id;

    /** 所属用户ID */
    @Excel(name = "所属用户ID", cellType = ColumnType.NUMERIC)
    private Long userId;

    /** 电表编号 */
    @Excel(name = "电表编号")
    private String meterNo;

    /** 电表类型：SINGLE单相表 THREE三相表 */
    @Excel(name = "电表类型", readConverterExp = "SINGLE=单相表,THREE=三相表")
    private String meterType;

    /** 接线方式：SINGLE_PHASE单相 THREE_PHASE_THREE三相三线 THREE_PHASE_FOUR三相四线 */
    @Excel(name = "接线方式", readConverterExp = "SINGLE_PHASE=单相,THREE_PHASE_THREE=三相三线,THREE_PHASE_FOUR=三相四线")
    private String wiringType;

    /** 额定电压 */
    @Excel(name = "额定电压")
    private BigDecimal ratedVoltage;

    /** 额定电流 */
    @Excel(name = "额定电流")
    private BigDecimal ratedCurrent;

    /** 启动电流 */
    @Excel(name = "启动电流")
    private BigDecimal startCurrent;

    /** 电流互感器倍率 */
    @Excel(name = "电流互感器倍率")
    private BigDecimal ctRatio;

    /** 电压互感器倍率 */
    @Excel(name = "电压互感器倍率")
    private BigDecimal ptRatio;

    /** 综合倍率 */
    @Excel(name = "综合倍率")
    private BigDecimal meterRatio;

    /** 安装位置 */
    @Excel(name = "安装位置")
    private String installAddress;

    /** 安装时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "安装时间", width = 20, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime installTime;

    /** 状态：1正常 0停用 */
    @Excel(name = "状态", readConverterExp = "1=正常,0=停用")
    private Integer status;
}