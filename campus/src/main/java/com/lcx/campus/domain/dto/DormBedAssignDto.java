package com.lcx.campus.domain.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 宿舍床位分配请求参数。
 */
@Data
public class DormBedAssignDto {
    /**
     * 学生用户ID。
     */
    @NotNull(message = "学生ID不能为空")
    private Long studentId;

    /**
     * 床位ID。
     */
    @NotNull(message = "床位ID不能为空")
    private Long bedId;

    /**
     * 分配原因。
     */
    private String reason;
}
