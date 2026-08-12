package com.lcx.campus.ai.domain.enums;

import com.lcx.campus.enums.IntegerCodeEnum;

import java.util.Arrays;

public enum AiMemoryCleanupStatus implements IntegerCodeEnum {
    PENDING(0), RUNNING(1), COMPLETED(2), FAILED(3);

    private final Integer code;
    AiMemoryCleanupStatus(Integer code) { this.code = code; }
    @Override public Integer getCode() { return code; }
    public static AiMemoryCleanupStatus fromCode(Integer code) {
        return Arrays.stream(values()).filter(value -> value.code.equals(code)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("未知 AI 记忆清理状态码: " + code));
    }
}
