package com.lcx.campus.domain.vo;

import lombok.Data;

/**
 * 宿舍自动分配预检结果。
 */
@Data
public class DormAssignmentPrecheckVo {
    /**
     * 待分配学生数量。
     */
    private int studentCount;

    /**
     * 可用床位数量。
     */
    private int availableBedCount;

    /**
     * 男生数量。
     */
    private int maleStudentCount;

    /**
     * 女生数量。
     */
    private int femaleStudentCount;

    /**
     * 男生可用床位数量。
     */
    private int maleAvailableBedCount;

    /**
     * 女生可用床位数量。
     */
    private int femaleAvailableBedCount;

    /**
     * 是否允许提交分配。
     */
    private boolean canSubmit;

    /**
     * 预检提示消息。
     */
    private String message;
}
