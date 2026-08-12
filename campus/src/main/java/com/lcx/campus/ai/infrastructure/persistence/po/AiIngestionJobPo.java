package com.lcx.campus.ai.infrastructure.persistence.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("ai_ingestion_job")
public class AiIngestionJobPo {
    @TableId(value = "ingestion_job_id", type = IdType.AUTO)
    private Long ingestionJobId;
    private Long tenantId;
    private Long knowledgeBaseId;
    private Long documentId;
    private Long documentVersionId;
    private Integer versionNo;
    private String contentHash;
    private Integer jobGeneration;
    private Integer status;
    private Integer stage;
    private Integer attemptCount;
    private LocalDateTime nextRunAt;
    private String leaseOwner;
    private LocalDateTime leaseUntil;
    private String errorCode;
    private String errorMessage;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
