package com.lcx.campus.exception.dorm;

import com.lcx.campus.constant.HttpStatus;

/**
 * 宿舍业务无权操作异常。
 */
public class DormForbiddenOperationException extends DormBusinessException {

    private static final long serialVersionUID = 1L;

    /**
     * Create a dorm forbidden-operation exception.
     *
     * @param message error message
     */
    public DormForbiddenOperationException(String message) {
        super(message, HttpStatus.FORBIDDEN);
    }
}
