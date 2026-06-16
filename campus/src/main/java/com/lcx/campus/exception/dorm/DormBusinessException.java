package com.lcx.campus.exception.dorm;

import com.lcx.campus.exception.common.BusinessException;

/**
 * 宿舍业务异常。
 */
public class DormBusinessException extends BusinessException {

    private static final long serialVersionUID = 1L;

    /**
     * Create a dorm business exception.
     *
     * @param message error message
     */
    public DormBusinessException(String message) {
        super(message);
    }

    /**
     * Create a dorm business exception with response code.
     *
     * @param message error message
     * @param code response code
     */
    public DormBusinessException(String message, Integer code) {
        super(message, code);
    }
}
