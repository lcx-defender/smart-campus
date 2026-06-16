package com.lcx.campus.exception.dorm;

/**
 * 宿舍资源不足异常。
 */
public class DormResourceInsufficientException extends DormBusinessException {

    private static final long serialVersionUID = 1L;

    /**
     * Create a dorm resource-insufficient exception.
     *
     * @param message error message
     */
    public DormResourceInsufficientException(String message) {
        super(message);
    }
}
