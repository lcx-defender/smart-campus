package com.lcx.campus.ai.domain.enums;

import com.lcx.campus.enums.IntegerCodeEnum;

import java.util.Arrays;

public enum AiMessageStatus implements IntegerCodeEnum {
    PENDING(0), STREAMING(1), COMPLETED(2), FAILED(3), CANCELLED(4);

    private final Integer code;

    AiMessageStatus(Integer code) { this.code = code; }

    @Override
    public Integer getCode() { return code; }

    public static AiMessageStatus fromCode(Integer code) {
        return Arrays.stream(values()).filter(value -> value.code.equals(code)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("未知 AI 消息状态码: " + code));
    }
}
