package com.ruoyi.antitheft.domain;

import com.ruoyi.antitheft.enums.MeterEventEnum;
import com.ruoyi.common.core.domain.BaseEntity;
import com.ruoyi.common.annotation.Excel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import java.io.Serial;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Date;

//meter_event_record：电表事件记录表

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)

public class MeterEventRecord extends BaseEntity{
    @Serial
    private static final long serialVersionUID = 1L;

    //主键ID
    @Excel(name = "主键ID", cellType = Excel.ColumnType.NUMERIC)
    private Long id;
    //用户ID
    @Excel(name = "用户ID", cellType = Excel.ColumnType.NUMERIC)
    private Long user_id;
    //电表ID
    @Excel(name = "电表ID", cellType = Excel.ColumnType.NUMERIC)
    private Long meter_id;
    //事件类型：
    // VOLTAGE_LOSS失压
    // PHASE_LOSS断相
    // CURRENT_LOSS失流
    // OPEN_COVER开表盖
    // TERMINAL_OPEN开端钮盒
    // MAGNETIC_INTERFERENCE磁场干扰等
    @Excel(name = "事件类型")
    private String event_type;
    //事件名称
    @Excel(name = "事件名称")
    private String event_name;
    //事件发生时间
    @Excel(name = "事件发生时间")
    private LocalDateTime event_start_time;
    //事件结束时间
    @Excel(name = "事件结束时间")
    private LocalDateTime event_end_time;
    //持续时间(单位秒)
    @Excel(name = "持续时间")
    private int duration_seconds;
    //关联相别：A/B/C/AB/BC/AC/ABC/NONE
    @Excel(name = "关联相别")
    private String phase;
    //电表状态字
    @Excel(name = "电表状态字")
    private Long status_word;
    //事件来源：HISTORY历史数据 MANUAL人工录入 SYSTEM系统生成
    @Excel(name = "事件来源")
    private String event_source;
    //事件日期
    @Excel(name = "事件来源")
    private Date sample_date;
    //关联采样点：1-96
    @Excel(name = "事件来源")
    private int  point_index;
    //是否仍在持续：1持续中 0已结束
    @Excel(name = "事件来源")
    private Integer is_active;
    //创建时间
    @Excel(name = "事件来源")
    private LocalDateTime create_time;
    //更新时间
    @Excel(name = "事件来源")
    private LocalDateTime update_time;


    private Integer pointIndex;
    private String sampleDate;
    private Long meterId;
    private String eventType;
    private String eventStartTime;
    public Integer getPointIndex() {

        return pointIndex;
    }

    public String getSampleDate() {
        return sampleDate;
    }

    public Long getMeterId() {
        return meterId;
    }

    public String getEventType() {
        return eventType;
    }
    // 返回枚举类型
    public MeterEventEnum getEventTypeEnum(){
        return MeterEventEnum.fromName(event_type);
    }

    public String getEventStartTime() {
        return eventStartTime;
    }

}
