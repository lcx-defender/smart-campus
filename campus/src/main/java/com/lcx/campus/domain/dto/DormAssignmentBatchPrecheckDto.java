package com.lcx.campus.domain.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * 宿舍自动分配批次预检请求参数。
 */
@Data
public class DormAssignmentBatchPrecheckDto {
    /**
     * 批次名称。
     */
    private String batchName;

    /**
     * 年级。
     */
    private String grade;

    /**
     * 专业ID列表。
     */
    private List<Long> majorIds;

    /**
     * 学生用户ID列表。
     */
    @NotEmpty(message = "学生范围不能为空")
    private List<Long> studentIds;

    /**
     * 床位ID列表。
     */
    @NotEmpty(message = "床位范围不能为空")
    private List<Long> bedIds;

    /**
     * 自动分配策略。
     */
    private String strategy;

    /**
     * 是否允许跨专业补位。
     */
    private Boolean allowCrossMajorFill;

    /**
     * 分配原因。
     */
    private String reason;
}
