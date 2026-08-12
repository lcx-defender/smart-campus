package com.lcx.campus.ai.infrastructure.persistence.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("ai_knowledge_document")
public class AiKnowledgeDocumentPo {
    @TableId(value = "document_id", type = IdType.AUTO)
    private Long documentId;
    private Long tenantId;
    private Long knowledgeBaseId;
    private String name;
    private Integer status;
    private Integer activeVersionNo;
    private Long createBy;
    private LocalDateTime createTime;
    private Long updateBy;
    private LocalDateTime updateTime;
}
