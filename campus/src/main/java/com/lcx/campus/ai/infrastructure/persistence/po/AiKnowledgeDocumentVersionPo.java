package com.lcx.campus.ai.infrastructure.persistence.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("ai_knowledge_document_version")
public class AiKnowledgeDocumentVersionPo {
    @TableId(value = "document_version_id", type = IdType.AUTO)
    private Long documentVersionId;
    private Long tenantId;
    private Long knowledgeBaseId;
    private Long documentId;
    private Integer versionNo;
    private Integer status;
    private Integer stage;
    private String objectKey;
    private String originalFileName;
    private String contentType;
    private Long fileSize;
    private String contentHash;
    private String embeddingModel;
    private Integer embeddingDimension;
    private Integer chunkCount;
    private String indexNamespace;
    private String errorCode;
    private String errorMessage;
    private LocalDateTime publishedTime;
    private Long createBy;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
