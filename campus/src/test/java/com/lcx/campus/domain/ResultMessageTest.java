package com.lcx.campus.domain;

import com.lcx.campus.domain.vo.Result;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class ResultMessageTest {

    @Test
    void successWithSingleStringSetsResponseMessage() {
        Result result = Result.success("操作成功");

        assertEquals("操作成功", result.getMessage());
    }

    @Test
    void successDoesNotExposeSingleObjectOverload() {
        boolean hasSingleObjectOverload = Arrays.stream(Result.class.getDeclaredMethods())
                .filter(method -> method.getName().equals("success"))
                .map(Method::getParameterTypes)
                .anyMatch(parameterTypes -> parameterTypes.length == 1 && parameterTypes[0].equals(Object.class));

        assertFalse(hasSingleObjectOverload, "Result.success(Object data) 容易与 success(String message) 混淆，不允许保留");
    }
}
