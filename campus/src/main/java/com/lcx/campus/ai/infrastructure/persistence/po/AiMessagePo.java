package com.lcx.campus.ai.infrastructure.persistence.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("ai_message")
public class AiMessagePo {
    @TableId(value = "message_id", type = IdType.AUTO)
    private Long messageId;
    private Long tenantId;
    private Long userId;
    private Long conversationId;
    private Integer roleCode;
    private Integer status;
    private String content;
    private String errorCode;
    private String errorMessage;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
