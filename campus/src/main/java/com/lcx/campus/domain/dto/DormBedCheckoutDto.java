package com.lcx.campus.domain.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 宿舍退宿请求参数。
 */
@Data
public class DormBedCheckoutDto {
    /**
     * 学生用户ID。
     */
    @NotNull(message = "学生ID不能为空")
    private Long studentId;

    /**
     * 退宿原因。
     */
    private String reason;
}
