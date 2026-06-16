package com.lcx.campus.domain.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 学生自选宿舍床位请求参数。
 */
@Data
public class DormBedSelfSelectDto {
    /**
     * 床位ID。
     */
    @NotNull(message = "床位ID不能为空")
    private Long bedId;
}
