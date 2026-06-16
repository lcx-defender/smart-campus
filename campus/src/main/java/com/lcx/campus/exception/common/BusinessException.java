package com.lcx.campus.exception.common;

import com.lcx.campus.exception.BaseException;

/**
 * 通用业务异常基类。
 */
public class BusinessException extends BaseException {

    private static final long serialVersionUID = 1L;

    /**
     * Create a common business exception.
     *
     * @param message error message
     */
    public BusinessException(String message) {
        super(message);
    }

    /**
     * Create a common business exception with response code.
     *
     * @param message error message
     * @param code response code
     */
    public BusinessException(String message, Integer code) {
        super(message, code);
    }

    /**
     * Create a common business exception with original cause.
     *
     * @param message error message
     * @param cause original exception
     */
    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}
