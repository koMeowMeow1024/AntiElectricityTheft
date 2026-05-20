package com.ruoyi.antitheft.enums;

/**
 * 电表事件枚举
 * 定义电表常见的异常、告警、事件类型
 */
public enum MeterEventEnum {

    /**
     * 失压
     */
    VOLTAGE_LOSS("失压"),

    /**
     * 断相
     */
    PHASE_LOSS("断相"),

    /**
     * 失流
     */
    CURRENT_LOSS("失流"),

    /**
     * 开表盖
     */
    OPEN_COVER("开表盖"),

    /**
     * 开端钮盒
     */
    TERMINAL_OPEN("开端钮盒"),

    /**
     * 磁场干扰
     */
    MAGNETIC_INTERFERENCE("磁场干扰");

    private final String desc;

    MeterEventEnum(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }

    // 字符串转换为枚举类
    public static MeterEventEnum fromName(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        try {
            return MeterEventEnum.valueOf(name.trim());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
    // 中文描述转枚举
    public static MeterEventEnum fromDesc(String desc) {
        if (desc == null || desc.isBlank()) {
            return null;
        }
        for (MeterEventEnum event : values()) {
            if (event.getDesc().equals(desc.trim())) {
                return event;
            }
        }
        return null;
    }
}