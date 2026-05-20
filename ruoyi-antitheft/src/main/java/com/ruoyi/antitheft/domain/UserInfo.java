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
import java.time.LocalTime;

/**
 * 被监测用电用户信息实体 user_info
 *
 * @Author: 宋浩宇
 * @CreateTime: 2026-04-29
 * @Email: nitoufaluanleo6@163.com
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class UserInfo extends BaseEntity {

   private static final long serialVersionUID = 1L;

   /** 主键ID */
   @Excel(name = "主键ID", cellType = ColumnType.NUMERIC)
   private Long id;

   /** 用户编号 */
   @Excel(name = "用户编号")
   private String userNo;

   /** 用户名称 */
   @Excel(name = "用户名称")
   private String userName;

   /** 用户类型：PERSONAL个人 BUSINESS商户 */
   @Excel(name = "用户类型", readConverterExp = "PERSONAL=个人,BUSINESS=商户")
   private String userType;

   /** 联系电话 */
   @Excel(name = "联系电话", cellType = ColumnType.TEXT)
   private String phone;

   /** 用电地址 */
   @Excel(name = "用电地址")
   private String address;

   /** 行业类型：餐饮/酒店/超市/工厂/学校/办公/其他，商户使用 */
   @Excel(name = "行业类型")
   private String industryType;

   /** 营业开始时间，商户使用 */
   @JsonFormat(pattern = "HH:mm:ss")
   @Excel(name = "营业开始时间", width = 20, dateFormat = "HH:mm:ss")
   private LocalTime businessStartTime;

   /** 营业结束时间，商户使用 */
   @JsonFormat(pattern = "HH:mm:ss")
   @Excel(name = "营业结束时间", width = 20, dateFormat = "HH:mm:ss")
   private LocalTime businessEndTime;

   /** 历史日均电量 */
   @Excel(name = "历史日均电量")
   private BigDecimal historyAvgDailyEnergy;

   /** 当前风险分 */
   @Excel(name = "当前风险分")
   private Integer currentRiskScore;

   /** 当前风险等级：NORMAL正常 LOW低风险 MEDIUM中风险 HIGH高风险 */
   @Excel(name = "当前风险等级", readConverterExp = "NORMAL=正常,LOW=低风险,MEDIUM=中风险,HIGH=高风险")
   private String currentRiskLevel;

   /** 状态：1正常 0停用 */
   @Excel(name = "状态", readConverterExp = "1=正常,0=停用")
   private Integer status;
    private BigDecimal ratedCurrent ;
}

