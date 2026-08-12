package com.lcx.campus.ai.application.retrieval;

import com.lcx.campus.ai.domain.model.AiUserContext;
import com.lcx.campus.ai.domain.model.AuthorizedSearchRequest;
import com.lcx.campus.ai.domain.model.RetrievalCandidate;
import com.lcx.campus.ai.port.CurrentAiUserPort;
import com.lcx.campus.ai.port.KnowledgeIndexPort;

import java.util.List;

public class AuthorizedRetrievalService {
    private final CurrentAiUserPort currentUser;
    private final KnowledgeIndexPort index;
    private final HybridRetrievalService hybridRetrieval;
    private final int finalTopK;

    public AuthorizedRetrievalService(CurrentAiUserPort currentUser, KnowledgeIndexPort index,
                                      HybridRetrievalService hybridRetrieval, int finalTopK) {
        this.currentUser = currentUser;
        this.index = index;
        this.hybridRetrieval = hybridRetrieval;
        this.finalTopK = finalTopK;
    }

    public List<RetrievalCandidate> retrieve(String query, List<Long> knowledgeBaseIds,
                                             int vectorTopK, int keywordTopK) {
        AiUserContext user = currentUser.get();
        AuthorizedSearchRequest request = new AuthorizedSearchRequest(user.tenantId(), user.userId(),
                knowledgeBaseIds, user.roleIds(), user.departmentIds(), query, vectorTopK, keywordTopK);
        return hybridRetrieval.selectEvidence(index.search(request), finalTopK);
    }
}
