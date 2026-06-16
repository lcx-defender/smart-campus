package com.lcx.campus.exception.common;

import com.lcx.campus.constant.HttpStatus;

/**
 * 当前用户无权执行操作异常。
 */
public class ForbiddenOperationException extends BusinessException {

    private static final long serialVersionUID = 1L;

    /**
     * Create a forbidden-operation exception.
     *
     * @param message error message
     */
    public ForbiddenOperationException(String message) {
        super(message, HttpStatus.FORBIDDEN);
    }
}
