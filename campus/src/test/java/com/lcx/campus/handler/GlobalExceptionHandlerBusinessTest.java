package com.lcx.campus.handler;

import com.lcx.campus.constant.HttpStatus;
import com.lcx.campus.domain.vo.Result;
import com.lcx.campus.exception.common.InvalidRequestException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerBusinessTest {

    @Test
    void handleBaseExceptionShouldUseBusinessCodeAndMessage() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();

        Result result = handler.handleBaseException(new InvalidRequestException("参数非法"));

        assertThat(result.getCode()).isEqualTo(HttpStatus.FAIL);
        assertThat(result.getMessage()).isEqualTo("参数非法");
    }
}
