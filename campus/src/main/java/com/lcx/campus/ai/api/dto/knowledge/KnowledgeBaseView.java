package com.lcx.campus.ai.api.dto.knowledge;

import com.lcx.campus.ai.domain.model.KnowledgeBase;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class KnowledgeBaseView {
    private Long knowledgeBaseId;
    private String name;
    private String description;
    private Integer status;
    private Integer isSchoolWide;

    public static KnowledgeBaseView from(KnowledgeBase value) {
        return new KnowledgeBaseView(value.knowledgeBaseId(), value.name(), value.description(),
                value.status(), value.isSchoolWide());
    }
}
