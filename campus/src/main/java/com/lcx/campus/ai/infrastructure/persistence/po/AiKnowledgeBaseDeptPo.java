package com.lcx.campus.ai.infrastructure.persistence.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("ai_knowledge_base_dept")
public class AiKnowledgeBaseDeptPo {
    @TableId(value = "knowledge_base_dept_id", type = IdType.AUTO)
    private Long knowledgeBaseDeptId;
    private Long tenantId;
    private Long knowledgeBaseId;
    private Long deptId;
    private LocalDateTime createTime;
}
