package com.lcx.campus.ai.infrastructure.persistence.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("ai_message_citation")
public class AiMessageCitationPo {
    @TableId(value = "message_citation_id", type = IdType.AUTO)
    private Long messageCitationId;
    private Long tenantId;
    private Long userId;
    private Long conversationId;
    private Long messageId;
    private Long knowledgeBaseId;
    private Long documentId;
    private Integer versionNo;
    private String chunkId;
    private String documentName;
    private Integer pageNumber;
    private String sectionPath;
    private Integer rankNo;
    private BigDecimal retrievalScore;
    private LocalDateTime createTime;
}
