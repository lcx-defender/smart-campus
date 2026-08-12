package com.lcx.campus.enums;

public enum PositionStatus {
    /**
     * 职位状态（0在职、1停职、2离职） 数据字典
     */
    ON_JOB(0, "在职"), SUSPENSION(1, "停职"), LEAVE(2, "离职");

    private final Integer code;
    private final String description;

    PositionStatus(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public Integer getCode() {
        return code;
    }

    public String getName() {
        return description;
    }
}
