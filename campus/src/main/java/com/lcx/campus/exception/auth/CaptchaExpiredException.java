package com.lcx.campus.exception.auth;

/**
 * 验证码已过期异常。
 */
public class CaptchaExpiredException extends AuthContextException {

    private static final long serialVersionUID = 1L;

    /**
     * Create a captcha-expired exception.
     *
     * @param message error message
     */
    public CaptchaExpiredException(String message) {
        super(message);
    }
}
