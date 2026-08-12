package com.lcx.campus.ai.infrastructure.persistence.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("ai_answer_feedback")
public class AiAnswerFeedbackPo {
    @TableId(value = "answer_feedback_id", type = IdType.AUTO)
    private Long answerFeedbackId;
    private Long tenantId;
    private Long userId;
    private Long conversationId;
}
