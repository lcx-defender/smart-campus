package com.lcx.campus.ai.infrastructure.persistence.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("ai_memory_cleanup_job")
public class AiMemoryCleanupJobPo {
    @TableId(value = "memory_cleanup_job_id", type = IdType.AUTO)
    private Long memoryCleanupJobId;
    private Long tenantId;
    private Long userId;
    private Long conversationId;
    private Integer status;
    private Integer attemptCount;
    private LocalDateTime nextRunAt;
    private String lastError;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
