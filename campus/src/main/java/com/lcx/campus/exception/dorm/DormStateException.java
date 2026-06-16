package com.lcx.campus.exception.dorm;

/**
 * 宿舍业务状态不允许异常。
 */
public class DormStateException extends DormBusinessException {

    private static final long serialVersionUID = 1L;

    /**
     * Create a dorm state exception.
     *
     * @param message error message
     */
    public DormStateException(String message) {
        super(message);
    }
}
