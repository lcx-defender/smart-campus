package com.lcx.campus.exception;

import java.io.Serial;

/**
 * <p>
 * 基础异常类
 * </p>
 *
 * @author 刘传星
 * @since 2025-03-04
 */
public class BaseException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 业务响应码，未指定时由全局异常处理器使用默认失败码。
     */
    private final Integer code;

    /**
     * Create an empty base business exception.
     */
    public BaseException() {
        super();
        this.code = null;
    }

    /**
     * Create a base business exception with message.
     *
     * @param message error message
     */
    public BaseException(String message) {
        super(message);
        this.code = null;
    }

    /**
     * Create a base business exception with message and response code.
     *
     * @param message error message
     * @param code response code
     */
    public BaseException(String message, Integer code) {
        super(message);
        this.code = code;
    }

    /**
     * Create a base business exception with message and cause.
     *
     * @param message error message
     * @param cause original exception
     */
    public BaseException(String message, Throwable cause) {
        super(message, cause);
        this.code = null;
    }

    /**
     * Create a base business exception with message, response code and cause.
     *
     * @param message error message
     * @param code response code
     * @param cause original exception
     */
    public BaseException(String message, Integer code, Throwable cause) {
        super(message, cause);
        this.code = code;
    }

    /**
     * Get business response code.
     *
     * @return response code
     */
    public Integer getCode() {
        return code;
    }
}
