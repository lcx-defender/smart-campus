package com.lcx.campus.ai.api.dto.document;

import com.lcx.campus.ai.domain.model.KnowledgeDocumentDetails;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class KnowledgeDocumentDetailsView {
    private Long documentId;
    private Long knowledgeBaseId;
    private String name;
    private Integer status;
    private Integer activeVersionNo;
    private List<KnowledgeDocumentVersionView> versions;

    public static KnowledgeDocumentDetailsView from(KnowledgeDocumentDetails value) {
        return new KnowledgeDocumentDetailsView(value.documentId(), value.knowledgeBaseId(), value.name(),
                value.status(), value.activeVersionNo(), value.versions().stream()
                .map(KnowledgeDocumentVersionView::from).toList());
    }
}
