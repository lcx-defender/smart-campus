package com.lcx.campus.ai.application.ingestion;

import com.lcx.campus.ai.domain.model.FloatVector;
import com.lcx.campus.ai.domain.model.IndexChunk;
import com.lcx.campus.ai.domain.model.IndexNamespace;
import com.lcx.campus.ai.domain.model.IndexValidation;
import com.lcx.campus.ai.domain.model.KnowledgeChunk;
import com.lcx.campus.ai.port.EmbeddingPort;
import com.lcx.campus.ai.port.KnowledgeIndexPort;

import java.util.ArrayList;
import java.util.List;

public class KnowledgeIndexingService {
    private final EmbeddingPort embedding;
    private final KnowledgeIndexPort index;

    public KnowledgeIndexingService(EmbeddingPort embedding, KnowledgeIndexPort index) {
        this.embedding = embedding;
        this.index = index;
    }

    public IndexValidation stageAndActivate(IndexNamespace namespace, List<KnowledgeChunk> chunks,
                                            Integer isSchoolWide, List<Long> roleIds, List<Long> departmentIds) {
        List<FloatVector> vectors = embedding.embedAll(chunks.stream().map(KnowledgeChunk::content).toList());
        List<IndexChunk> indexChunks = new ArrayList<>();
        for (int i = 0; i < chunks.size(); i++) {
            KnowledgeChunk chunk = chunks.get(i);
            indexChunks.add(new IndexChunk(chunk.chunkId(), chunk.content(), vectors.get(i), chunk.pageNumber(),
                    chunk.sectionPath(), isSchoolWide, roleIds, departmentIds));
        }
        index.stage(namespace, indexChunks);
        IndexValidation validation = index.validate(namespace, chunks.size());
        if (!validation.valid()) {
            return validation;
        }
        index.activate(namespace);
        return validation;
    }
}
