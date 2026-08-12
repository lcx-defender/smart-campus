package com.lcx.campus.ai.infrastructure.llm;

import com.lcx.campus.ai.domain.model.FloatVector;
import com.lcx.campus.ai.port.EmbeddingPort;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;

import java.util.ArrayList;
import java.util.List;

public class OllamaEmbeddingAdapter implements EmbeddingPort {
    private final EmbeddingModel model;
    private final int batchSize;

    public OllamaEmbeddingAdapter(EmbeddingModel model, int batchSize) {
        if (batchSize < 1) {
            throw new IllegalArgumentException("Embedding 批大小必须大于 0");
        }
        this.model = model;
        this.batchSize = batchSize;
    }

    @Override
    public List<FloatVector> embedAll(List<String> texts) {
        List<FloatVector> vectors = new ArrayList<>();
        for (int start = 0; start < texts.size(); start += batchSize) {
            int end = Math.min(texts.size(), start + batchSize);
            List<TextSegment> segments = texts.subList(start, end).stream().map(TextSegment::from).toList();
            List<Embedding> embeddings = model.embedAll(segments).content();
            if (embeddings.size() != segments.size()) {
                throw new IllegalStateException("Ollama 返回的向量数量与请求不一致");
            }
            embeddings.forEach(embedding -> {
                if (embedding.dimension() != dimension()) {
                    throw new IllegalStateException("Ollama 返回的向量维度不一致");
                }
                vectors.add(new FloatVector(embedding.vector()));
            });
        }
        return List.copyOf(vectors);
    }

    @Override
    public String modelName() {
        return model.modelName();
    }

    @Override
    public int dimension() {
        return model.dimension();
    }
}
