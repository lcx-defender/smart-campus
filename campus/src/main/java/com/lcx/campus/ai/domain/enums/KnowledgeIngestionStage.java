package com.lcx.campus.ai.domain.enums;

import com.lcx.campus.enums.IntegerCodeEnum;

import java.util.Arrays;

public enum KnowledgeIngestionStage implements IntegerCodeEnum {
    NONE(0), PARSING(1), CHUNKING(2), EMBEDDING(3), VALIDATING(4), PUBLISHING(5), CLEANING(6);

    private final Integer code;

    KnowledgeIngestionStage(Integer code) { this.code = code; }

    @Override
    public Integer getCode() { return code; }

    public static KnowledgeIngestionStage fromCode(Integer code) {
        return Arrays.stream(values()).filter(value -> value.code.equals(code)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("未知知识摄取阶段码: " + code));
    }
}
