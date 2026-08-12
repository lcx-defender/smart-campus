package com.lcx.campus.enums;

import com.lcx.campus.exception.common.InvalidRequestException;

/**
 * 部门状态:"0"停用,"1"正常
 *
 * @author 刘传星
 * @since 2025-05-14
 */
public enum DeptStatus {
    DISABLED(0),
    ACTIVE(1);

    private final Integer code;

    DeptStatus(Integer code) {
        this.code = code;
    }

    public Integer getCode() {
        return code;
    }

    public static DeptStatus fromCode(Integer code) {
        for (DeptStatus status : DeptStatus.values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        throw new InvalidRequestException("Unknown code: " + code);
    }
}
