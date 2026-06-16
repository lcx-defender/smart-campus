package com.lcx.campus.exception.auth;

/**
 * 验证码错误异常。
 */
public class WrongCaptchaCodeException extends AuthContextException {

    private static final long serialVersionUID = 1L;

    /**
     * Create a wrong-captcha-code exception.
     *
     * @param message error message
     */
    public WrongCaptchaCodeException(String message) {
        super(message);
    }
}
