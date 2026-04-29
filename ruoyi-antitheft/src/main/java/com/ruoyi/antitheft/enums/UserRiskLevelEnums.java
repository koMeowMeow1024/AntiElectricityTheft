package com.ruoyi.antitheft.enums;

import java.util.Arrays;
import java.util.Optional;

/**
 * @Author: 宋浩宇
 * @CreateTime: 2026-04-29
 * @Description: 用户风险等级枚举
 * @Email:nitoufaluanleo6@163.com
 */
public enum UserRiskLevelEnums {
    /** 正常 */
    NORMAL("NORMAL", "正常", 0, 29),
    /** 低风险 */
    LOW("LOW", "低风险", 30, 59),
    /** 中风险 */
    MEDIUM("MEDIUM", "中风险", 60, 79),
    /** 高风险 */
    HIGH("HIGH", "高风险", 80, 100);

    /** 等级编码（与数据库字段 current_risk_level 一致） */
    private final String code;
    /** 等级名称 */
    private final String desc;
    /** 对应风险分最小值（包含） */
    private final int minScore;
    /** 对应风险分最大值（包含） */
    private final int maxScore;

    UserRiskLevelEnums(String code, String desc, int minScore, int maxScore) {
        this.code = code;
        this.desc = desc;
        this.minScore = minScore;
        this.maxScore = maxScore;
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    public int getMinScore() {
        return minScore;
    }

    public int getMaxScore() {
        return maxScore;
    }

    public boolean matchScore(Integer score) {
        if (score == null) {
            return false;
        }
        return score >= minScore && score <= maxScore;
    }

    public static Optional<UserRiskLevelEnums> fromCode(String code) {
        return Arrays.stream(values())
            .filter(item -> item.code.equalsIgnoreCase(code))
            .findFirst();
    }

    public static UserRiskLevelEnums fromScore(Integer score) {
        if (score == null) {
            return NORMAL;
        }
        int normalizeScore = Math.max(0, Math.min(100, score));
        return Arrays.stream(values())
            .filter(item -> item.matchScore(normalizeScore))
            .findFirst()
            .orElse(NORMAL);
    }
}
