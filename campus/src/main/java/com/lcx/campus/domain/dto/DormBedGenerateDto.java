package com.lcx.campus.domain.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 宿舍床位批量生成请求参数。
 */
@Data
public class DormBedGenerateDto {
    /**
     * 房间ID。
     */
    @NotNull(message = "房间ID不能为空")
    private Long roomId;
}
