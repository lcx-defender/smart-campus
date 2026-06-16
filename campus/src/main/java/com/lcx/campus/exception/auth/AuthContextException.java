package com.lcx.campus.exception.auth;

import com.lcx.campus.constant.HttpStatus;
import com.lcx.campus.exception.BaseException;

/**
 * 登录用户上下文缺失或失效异常。
 */
public class AuthContextException extends BaseException {

    private static final long serialVersionUID = 1L;

    /**
     * Create an authentication context exception.
     *
     * @param message error message
     */
    public AuthContextException(String message) {
        super(message, HttpStatus.UNAUTHORIZED);
    }
}
