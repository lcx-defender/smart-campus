package com.lcx.campus.domain.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * 宿舍床位开放或关闭自选请求参数。
 */
@Data
public class DormBedOpenSelfSelectDto {
    /**
     * 床位ID列表。
     */
    @NotEmpty(message = "床位ID不能为空")
    private List<Long> bedIds;
}
