package com.lcx.campus.exception;

import com.lcx.campus.constant.HttpStatus;
import com.lcx.campus.exception.auth.AuthContextException;
import com.lcx.campus.exception.common.DataNotFoundException;
import com.lcx.campus.exception.common.InvalidRequestException;
import com.lcx.campus.exception.dorm.DormBusinessException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class BusinessExceptionHierarchyTest {

    @Test
    void serviceExceptionShouldInheritBaseException() {
        ServiceException exception = new ServiceException("业务失败", HttpStatus.ERROR);

        assertThat(exception).isInstanceOf(BaseException.class);
        assertThat(exception.getMessage()).isEqualTo("业务失败");
        assertThat(exception.getCode()).isEqualTo(HttpStatus.ERROR);
    }

    @Test
    void typedBusinessExceptionsShouldKeepMessageAndCode() {
        BaseException notFound = new DataNotFoundException("数据不存在");
        BaseException invalidRequest = new InvalidRequestException("参数非法");
        BaseException authContext = new AuthContextException("登录上下文失效");
        BaseException dorm = new DormBusinessException("床位不可用");

        assertThat(notFound.getMessage()).isEqualTo("数据不存在");
        assertThat(invalidRequest.getMessage()).isEqualTo("参数非法");
        assertThat(authContext.getCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(dorm.getMessage()).isEqualTo("床位不可用");
    }
}
