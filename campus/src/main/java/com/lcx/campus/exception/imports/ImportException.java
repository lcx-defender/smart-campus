package com.lcx.campus.exception.imports;

import com.lcx.campus.exception.common.BusinessException;

/**
 * 数据导入异常。
 */
public class ImportException extends BusinessException {

    private static final long serialVersionUID = 1L;

    /**
     * Create an import exception.
     *
     * @param message error message
     */
    public ImportException(String message) {
        super(message);
    }

    /**
     * Create an import exception with original cause.
     *
     * @param message error message
     * @param cause original exception
     */
    public ImportException(String message, Throwable cause) {
        super(message, cause);
    }
}
