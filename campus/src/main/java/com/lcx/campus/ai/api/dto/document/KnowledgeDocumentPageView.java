package com.lcx.campus.ai.api.dto.document;

import com.lcx.campus.ai.domain.model.KnowledgeDocumentPage;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class KnowledgeDocumentPageView {
    private Long total;
    private Long pages;
    private List<KnowledgeDocumentDetailsView> list;

    public static KnowledgeDocumentPageView from(KnowledgeDocumentPage value) {
        return new KnowledgeDocumentPageView(value.total(), value.pages(), value.list().stream()
                .map(KnowledgeDocumentDetailsView::from).toList());
    }
}
