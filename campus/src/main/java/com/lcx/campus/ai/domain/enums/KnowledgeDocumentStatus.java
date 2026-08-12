package com.lcx.campus.ai.domain.enums;

import com.lcx.campus.enums.IntegerCodeEnum;

import java.util.Arrays;

public enum KnowledgeDocumentStatus implements IntegerCodeEnum {
    UPLOADED(0), QUEUED(1), PROCESSING(2), READY(3), ACTIVE(4),
    FAILED(5), OCR_REQUIRED(6), DISABLED(7), DELETING(8);

    private final Integer code;

    KnowledgeDocumentStatus(Integer code) { this.code = code; }

    @Override
    public Integer getCode() { return code; }

    public static KnowledgeDocumentStatus fromCode(Integer code) {
        return Arrays.stream(values()).filter(value -> value.code.equals(code)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("未知知识文档状态码: " + code));
    }
}
