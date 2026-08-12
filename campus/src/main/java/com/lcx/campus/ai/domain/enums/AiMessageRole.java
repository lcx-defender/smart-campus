package com.lcx.campus.ai.domain.enums;

import com.lcx.campus.enums.IntegerCodeEnum;

import java.util.Arrays;

public enum AiMessageRole implements IntegerCodeEnum {
    USER(0), ASSISTANT(1), SYSTEM(2);

    private final Integer code;
    AiMessageRole(Integer code) { this.code = code; }
    @Override public Integer getCode() { return code; }
    public static AiMessageRole fromCode(Integer code) {
        return Arrays.stream(values()).filter(value -> value.code.equals(code)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("未知 AI 消息角色码: " + code));
    }
}
