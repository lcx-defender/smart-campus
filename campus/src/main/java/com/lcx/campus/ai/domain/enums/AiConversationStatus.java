package com.lcx.campus.ai.domain.enums;

import com.lcx.campus.enums.IntegerCodeEnum;

import java.util.Arrays;

public enum AiConversationStatus implements IntegerCodeEnum {
    ACTIVE(0), INTERRUPTED(1), FAILED(2);

    private final Integer code;

    AiConversationStatus(Integer code) { this.code = code; }

    @Override
    public Integer getCode() { return code; }

    public static AiConversationStatus fromCode(Integer code) {
        return Arrays.stream(values()).filter(value -> value.code.equals(code)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("未知 AI 会话状态码: " + code));
    }
}
