package com.lcx.campus.ai.domain.enums;

import com.lcx.campus.enums.IntegerCodeEnum;
import java.util.Arrays;

public enum AnswerEventType implements IntegerCodeEnum {
    STARTED(0), DELTA(1), CITATION(2), COMPLETED(3), FAILED(4), REFUSED(5);
    private final Integer code;
    AnswerEventType(Integer code) { this.code = code; }
    @Override public Integer getCode() { return code; }
    public static AnswerEventType fromCode(Integer code) {
        return Arrays.stream(values()).filter(value -> value.code.equals(code)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("未知回答事件码: " + code));
    }
}
