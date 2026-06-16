package com.lcx.campus.domain.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * 宿舍床位批量分配请求参数。
 */
@Data
public class DormBedBatchAssignDto {
    /**
     * 学生用户ID列表。
     */
    @NotEmpty(message = "学生ID不能为空")
    private List<Long> studentIds;

    /**
     * 候选床位ID列表。
     */
    @NotEmpty(message = "候选床位ID不能为空")
    private List<Long> bedIds;

    /**
     * 批次编号。
     */
    private String batchNo;

    /**
     * 分配原因。
     */
    private String reason;
}
