package com.ruoyi.antitheft.domain.dto;

import com.ruoyi.antitheft.domain.MeterEventRecord;
import com.ruoyi.antitheft.domain.MeterInfo;
import com.ruoyi.antitheft.domain.MeterSamplePoint;
import com.ruoyi.antitheft.domain.UserInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * 窃电风险分析上下文 - 封装单次分析所需的全部输入数据
 *
 * 【设计目的】
 *   采用上下文模式（Context Pattern），将规则引擎执行一次分析所需的全部输入数据
 *   封装在一个对象中，避免方法参数列表过长，也便于后续扩展新数据源。
 *
 * 【使用场景】
 *   在调用 RuleEngineService.analyze() 之前，由上层服务（如 AnalysisTaskService）组装此对象，
 *   将用户档案、电表档案、当日采样点数据、当日事件记录打包在一起。
 *   规则引擎只需要接收一个 AnalyzeContext 参数，各规则实现类按需从中取数据。
 *
 * 【数据来源】
 *   - userInfo     -> user_info 表（用户档案，包含用户类型：个人/企业）
 *   - meterInfo    -> meter_info 表（电表档案，包含电表类型：单相/三相）
 *   - samplePoints -> meter_sample_point 表（按 meter_id + sample_date 查询，pointIndex 升序）
 *   - eventRecords -> meter_event_record 表（按 meter_id + sample_date 查询）
 *
 * 【组装流程】
 *   1. 查询 user_info 获取用户档案
 *   2. 查询 meter_info 获取电表档案
 *   3. 查询 meter_sample_point 获取当日全部采样点（每15分钟一个点，一天最多96个点）
 *   4. 查询 meter_event_record 获取当日事件记录（如开表盖、掉电等）
 *   5. 将上述数据封装为 AnalyzeContext 对象
 *
 * @author antitheft-module
 * @see com.ruoyi.antitheft.engine.RuleEngineService#analyze(AnalyzeContextDTO)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnalyzeContextDTO {

    /**
     * 用电用户信息
     *
     * 包含用户基本信息和用户类型（个人用户/企业用户），
     * 不同用户类型适用不同的规则集（如个人用户适用P系列规则，企业用户适用B系列规则）。
     *
     * @see com.ruoyi.antitheft.domain.UserInfo
     */
    private UserInfo userInfo;

    /**
     * 被分析的电表信息
     *
     * 包含电表基本信息、电表类型（单相表/三相表）、额定参数等，
     * 电表类型决定了适用哪些规则（如单相表适用P系列规则，三相表适用B系列规则）。
     *
     * @see com.ruoyi.antitheft.domain.MeterInfo
     */
    private MeterInfo meterInfo;

    /**
     * 分析的数据日期
     *
     * 表示本次分析针对哪一天的数据，格式为 yyyy-MM-dd。
     * 用于标识分析结果的时间维度，也用于前端展示和数据查询。
     */
    private Date sampleDate;

    /**
     * 当日全部采样点列表
     *
     * 电表每15分钟上报一次数据，一天最多96个采样点（4点/小时 × 24小时）。
     * 列表已按 pointIndex 升序排列（1~96），规则引擎可直接使用。
     *
     * 采样点包含以下关键字段：
     *   - pointIndex: 采样点序号（1-96）
     *   - liveCurrent: 火线电流（A）
     *   - neutralCurrent: 零线电流（A）
     *   - voltage: 电压（V）
     *   - activePower: 有功功率（W）
     *   - powerFactor: 功率因数
     *
     * @see com.ruoyi.antitheft.domain.MeterSamplePoint
     */
    private List<MeterSamplePoint> samplePoints;

    /**
     * 当日全部事件记录
     *
     * 电表记录的异常事件，如：
     *   - 开表盖事件（EVENT_TYPE_COVER_OPEN）
     *   - 掉电事件（EVENT_TYPE_POWER_LOSS）
     *   - 电流反向事件（EVENT_TYPE_CURRENT_REVERSE）
     *   - 端子盖事件（EVENT_TYPE_TERMINAL_COVER）
     *
     * 部分规则（如P004开表盖检测）会基于事件记录进行判断。
     *
     * @see com.ruoyi.antitheft.domain.MeterEventRecord
     */
    private List<MeterEventRecord> eventRecords;
}
