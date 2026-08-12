package com.lcx.campus.ai.api.dto.knowledge;

import com.lcx.campus.ai.domain.model.KnowledgeBaseDetails;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class KnowledgeBaseDetailsView {
    private KnowledgeBaseView knowledgeBase;
    private List<Long> roleIds;
    private List<Long> departmentIds;

    public static KnowledgeBaseDetailsView from(KnowledgeBaseDetails details) {
        return new KnowledgeBaseDetailsView(KnowledgeBaseView.from(details.knowledgeBase()),
                details.scope().roleIds(), details.scope().departmentIds());
    }
}
