package com.lcx.campus.exception.common;

/**
 * 非法请求参数异常。
 */
public class InvalidRequestException extends BusinessException {

    private static final long serialVersionUID = 1L;

    /**
     * Create an invalid-request exception.
     *
     * @param message error message
     */
    public InvalidRequestException(String message) {
        super(message);
    }
}
