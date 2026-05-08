package com.ruoyi.antitheft.enums;

/**
 * @Author 源吉铃落樱
 * @Date 2026-05-08
 * @Description 电表类型枚举
 */
public enum MeterType {

    SINGLE("单相表"),
    THREE("三相表");

    private final String desc;

    MeterType(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }

    public static MeterType getByCode(String code) {
        for (MeterType type : values()) {
            if (type.name().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
