package com.lcx.campus.ai.infrastructure.persistence.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("ai_knowledge_base_role")
public class AiKnowledgeBaseRolePo {
    @TableId(value = "knowledge_base_role_id", type = IdType.AUTO)
    private Long knowledgeBaseRoleId;
    private Long tenantId;
    private Long knowledgeBaseId;
    private Long roleId;
    private LocalDateTime createTime;
}
