package com.lcx.campus.ai.domain.model;

import java.time.LocalDateTime;

public record ConversationMessage(Long messageId, Long conversationId, Integer roleCode, Integer status,
                                  String content, String errorCode, String errorMessage,
                                  LocalDateTime createTime, LocalDateTime updateTime) {
}
