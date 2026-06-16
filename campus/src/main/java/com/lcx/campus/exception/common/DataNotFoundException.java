package com.lcx.campus.exception.common;

/**
 * 数据未查询到异常。
 */
public class DataNotFoundException extends BusinessException {

    private static final long serialVersionUID = 1L;

    /**
     * Create a data-not-found exception.
     *
     * @param message error message
     */
    public DataNotFoundException(String message) {
        super(message);
    }
}
