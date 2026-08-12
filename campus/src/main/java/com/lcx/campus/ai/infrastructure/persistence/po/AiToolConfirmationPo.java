package com.lcx.campus.ai.infrastructure.persistence.po;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("ai_tool_confirmation")
public class AiToolConfirmationPo {
    @TableId(value = "tool_confirmation_id", type = IdType.AUTO)
    private Long toolConfirmationId;
    private Long tenantId;
    private Long userId;
    private String toolName;
    private String parameterHash;
    private String impactSummary;
    private Integer status;
    private LocalDateTime expiresAt;
    private LocalDateTime consumedAt;
    private LocalDateTime createTime;
}
