package com.lcx.campus.ai.infrastructure.redis;

import com.lcx.campus.ai.domain.model.AuthorizedSearchRequest;
import com.lcx.campus.ai.domain.model.IndexChunk;
import com.lcx.campus.ai.domain.model.IndexNamespace;
import com.lcx.campus.ai.domain.model.IndexValidation;
import com.lcx.campus.ai.domain.model.RetrievalCandidate;
import com.lcx.campus.ai.port.KnowledgeIndexPort;
import com.lcx.campus.ai.port.EmbeddingPort;

import java.util.List;

public class RedisStackKnowledgeIndex implements KnowledgeIndexPort {
    private final RedisStackCommandExecutor executor;
    private final int dimension;
    private final EmbeddingPort embedding;

    public RedisStackKnowledgeIndex(RedisStackCommandExecutor executor, int dimension) {
        this(executor, dimension, null);
    }

    public RedisStackKnowledgeIndex(RedisStackCommandExecutor executor, int dimension, EmbeddingPort embedding) {
        this.executor = executor;
        this.dimension = dimension;
        this.embedding = embedding;
    }

    @Override
    public void stage(IndexNamespace namespace, List<IndexChunk> chunks) {
        String prefix = keyPrefix(namespace);
        executor.createIndex(indexName(namespace), prefix, dimension);
        for (IndexChunk chunk : chunks) {
            if (chunk.vector().values().length != dimension) {
                throw new IllegalArgumentException("索引向量维度与物理命名空间不一致");
            }
            executor.put(prefix + chunk.chunkId(), namespace, chunk);
        }
    }

    @Override
    public IndexValidation validate(IndexNamespace namespace, int expectedChunkCount) {
        long actual = executor.count(indexName(namespace));
        return actual == expectedChunkCount
                ? new IndexValidation(true, (int) actual, "OK")
                : new IndexValidation(false, (int) actual, "块数量不一致");
    }

    @Override
    public void activate(IndexNamespace namespace) {
        executor.activate(namespace, indexName(namespace));
    }

    @Override
    public List<RetrievalCandidate> search(AuthorizedSearchRequest request) {
        if (embedding == null) {
            throw new IllegalStateException("未配置查询向量模型");
        }
        return executor.search(request, embedding.embedAll(List.of(request.query())).get(0));
    }

    @Override
    public void deleteNamespace(IndexNamespace namespace) {
        executor.delete(indexName(namespace));
    }

    public String indexName(IndexNamespace namespace) {
        return "ai:idx:%d:%d:%d:%d:d%d".formatted(namespace.tenantId(), namespace.knowledgeBaseId(),
                namespace.documentId(), namespace.versionNo(), dimension);
    }

    private String keyPrefix(IndexNamespace namespace) {
        return "ai:chunk:%d:%d:%d:%d:d%d:".formatted(namespace.tenantId(), namespace.knowledgeBaseId(),
                namespace.documentId(), namespace.versionNo(), dimension);
    }
}
