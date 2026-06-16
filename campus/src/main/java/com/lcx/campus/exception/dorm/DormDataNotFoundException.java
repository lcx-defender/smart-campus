package com.lcx.campus.exception.dorm;

/**
 * 宿舍业务数据不存在异常。
 */
public class DormDataNotFoundException extends DormBusinessException {

    private static final long serialVersionUID = 1L;

    /**
     * Create a dorm data-not-found exception.
     *
     * @param message error message
     */
    public DormDataNotFoundException(String message) {
        super(message);
    }
}
