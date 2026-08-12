package com.lcx.campus.ai.port;

import com.lcx.campus.ai.domain.model.AuthorizedSearchRequest;
import com.lcx.campus.ai.domain.model.IndexChunk;
import com.lcx.campus.ai.domain.model.IndexNamespace;
import com.lcx.campus.ai.domain.model.IndexValidation;
import com.lcx.campus.ai.domain.model.RetrievalCandidate;

import java.util.List;

public interface KnowledgeIndexPort {

    void stage(IndexNamespace namespace, List<IndexChunk> chunks);

    IndexValidation validate(IndexNamespace namespace, int expectedChunkCount);

    void activate(IndexNamespace namespace);

    List<RetrievalCandidate> search(AuthorizedSearchRequest request);

    void deleteNamespace(IndexNamespace namespace);
}
