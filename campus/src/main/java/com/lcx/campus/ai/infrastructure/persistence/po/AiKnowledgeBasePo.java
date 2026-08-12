package com.lcx.campus.ai.infrastructure.persistence.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("ai_knowledge_base")
public class AiKnowledgeBasePo {
    @TableId(value = "knowledge_base_id", type = IdType.AUTO)
    private Long knowledgeBaseId;
    private Long tenantId;
    private String name;
    private String description;
    private Integer status;
    private Integer isSchoolWide;
    private Long createBy;
    private LocalDateTime createTime;
    private Long updateBy;
    private LocalDateTime updateTime;
}
