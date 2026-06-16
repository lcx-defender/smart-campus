package com.lcx.campus.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 宿舍床位调宿请求参数。
 */
@Data
public class DormBedChangeDto {
    /**
     * 学生用户ID。
     */
    @NotNull(message = "学生ID不能为空")
    private Long studentId;

    /**
     * 目标床位ID。
     */
    @NotNull(message = "目标床位ID不能为空")
    private Long targetBedId;

    /**
     * 调宿原因。
     */
    @NotBlank(message = "调宿原因不能为空")
    private String reason;
}
