package com.lcx.campus.ai.domain.model;

import java.time.LocalDateTime;

public record Conversation(Long conversationId, Long tenantId, Long userId, String title, Integer status,
                           LocalDateTime lastMessageTime, LocalDateTime createTime, LocalDateTime updateTime) {
}
