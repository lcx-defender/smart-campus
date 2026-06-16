package com.lcx.campus.exception.dorm;

/**
 * 宿舍业务数据重复异常。
 */
public class DormDuplicateDataException extends DormBusinessException {

    private static final long serialVersionUID = 1L;

    /**
     * Create a dorm duplicate-data exception.
     *
     * @param message error message
     */
    public DormDuplicateDataException(String message) {
        super(message);
    }
}
