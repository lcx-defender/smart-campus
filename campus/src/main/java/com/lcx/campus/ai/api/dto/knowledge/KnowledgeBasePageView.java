package com.lcx.campus.ai.api.dto.knowledge;

import com.lcx.campus.ai.domain.model.KnowledgeBasePage;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class KnowledgeBasePageView {
    private Long total;
    private Long pages;
    private List<KnowledgeBaseView> list;

    public static KnowledgeBasePageView from(KnowledgeBasePage page) {
        return new KnowledgeBasePageView(page.total(), page.pages(),
                page.list().stream().map(KnowledgeBaseView::from).toList());
    }
}
