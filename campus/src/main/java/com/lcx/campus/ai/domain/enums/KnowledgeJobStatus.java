package com.lcx.campus.ai.domain.enums;

import com.lcx.campus.enums.IntegerCodeEnum;

import java.util.Arrays;

public enum KnowledgeJobStatus implements IntegerCodeEnum {
    PENDING(0), RUNNING(1), SUCCEEDED(2), FAILED(3), DEAD_LETTER(4);

    private final Integer code;

    KnowledgeJobStatus(Integer code) { this.code = code; }

    @Override
    public Integer getCode() { return code; }

    public static KnowledgeJobStatus fromCode(Integer code) {
        return Arrays.stream(values()).filter(value -> value.code.equals(code)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("未知知识任务状态码: " + code));
    }
}
