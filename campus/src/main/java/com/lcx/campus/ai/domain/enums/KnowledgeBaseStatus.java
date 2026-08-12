package com.lcx.campus.ai.domain.enums;

import com.lcx.campus.enums.IntegerCodeEnum;

import java.util.Arrays;

public enum KnowledgeBaseStatus implements IntegerCodeEnum {
    ACTIVE(0), DISABLED(1), DELETING(2);

    private final Integer code;

    KnowledgeBaseStatus(Integer code) { this.code = code; }

    @Override
    public Integer getCode() { return code; }

    public static KnowledgeBaseStatus fromCode(Integer code) {
        return Arrays.stream(values()).filter(value -> value.code.equals(code)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("未知知识库状态码: " + code));
    }
}
