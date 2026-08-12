package com.lcx.campus.ai.api.dto.conversation;

import jakarta.validation.constraints.Size;

public record ConversationSaveRequest(@Size(max = 100) String title) {
}
