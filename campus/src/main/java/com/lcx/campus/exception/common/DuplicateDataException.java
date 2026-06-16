package com.lcx.campus.exception.common;

/**
 * 数据重复异常。
 */
public class DuplicateDataException extends BusinessException {

    private static final long serialVersionUID = 1L;

    /**
     * Create a duplicate-data exception.
     *
     * @param message error message
     */
    public DuplicateDataException(String message) {
        super(message);
    }
}
