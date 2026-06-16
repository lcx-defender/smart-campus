package com.lcx.campus.exception.common;

/**
 * 数据写入或状态变更失败异常。
 */
public class DataOperationException extends BusinessException {

    private static final long serialVersionUID = 1L;

    /**
     * Create a data-operation exception.
     *
     * @param message error message
     */
    public DataOperationException(String message) {
        super(message);
    }
}
