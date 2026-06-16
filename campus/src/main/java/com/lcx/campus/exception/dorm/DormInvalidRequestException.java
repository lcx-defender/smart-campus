package com.lcx.campus.exception.dorm;

/**
 * 宿舍业务非法参数异常。
 */
public class DormInvalidRequestException extends DormBusinessException {

    private static final long serialVersionUID = 1L;

    /**
     * Create a dorm invalid-request exception.
     *
     * @param message error message
     */
    public DormInvalidRequestException(String message) {
        super(message);
    }
}
