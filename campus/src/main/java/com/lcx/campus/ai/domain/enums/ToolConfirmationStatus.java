package com.lcx.campus.ai.domain.enums;

import com.lcx.campus.enums.IntegerCodeEnum;
import java.util.Arrays;

public enum ToolConfirmationStatus implements IntegerCodeEnum {
    PENDING(0), CONSUMED(1), EXPIRED(2), REJECTED(3);
    private final Integer code;
    ToolConfirmationStatus(Integer code) { this.code = code; }
    @Override public Integer getCode() { return code; }
    public static ToolConfirmationStatus fromCode(Integer code) {
        return Arrays.stream(values()).filter(value -> value.code.equals(code)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("未知工具确认状态码: " + code));
    }
}
