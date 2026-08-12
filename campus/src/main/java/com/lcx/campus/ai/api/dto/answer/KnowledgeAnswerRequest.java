package com.lcx.campus.ai.api.dto.answer;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

public record KnowledgeAnswerRequest(@NotBlank @Size(max = 4000) String question,
                                     @NotEmpty List<Long> knowledgeBaseIds) {
    public KnowledgeAnswerRequest { knowledgeBaseIds = knowledgeBaseIds == null ? List.of() : List.copyOf(knowledgeBaseIds); }
}
