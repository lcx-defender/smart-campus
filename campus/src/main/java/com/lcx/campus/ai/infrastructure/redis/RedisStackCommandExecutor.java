package com.lcx.campus.ai.infrastructure.redis;

import com.lcx.campus.ai.domain.model.AuthorizedSearchRequest;
import com.lcx.campus.ai.domain.model.IndexChunk;
import com.lcx.campus.ai.domain.model.IndexNamespace;
import com.lcx.campus.ai.domain.model.FloatVector;
import com.lcx.campus.ai.domain.model.RetrievalCandidate;

import java.util.List;

public interface RedisStackCommandExecutor {
    void createIndex(String indexName, String keyPrefix, int dimension);

    void put(String key, IndexNamespace namespace, IndexChunk chunk);

    long count(String indexName);

    void activate(IndexNamespace namespace, String indexName);

    List<RetrievalCandidate> search(AuthorizedSearchRequest request, FloatVector queryVector);

    void delete(String indexName);
}
