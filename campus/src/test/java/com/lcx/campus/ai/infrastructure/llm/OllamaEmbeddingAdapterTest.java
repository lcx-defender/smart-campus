package com.lcx.campus.ai.infrastructure.llm;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.output.Response;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class OllamaEmbeddingAdapterTest {
    @Test
    void batchesTextsAndValidatesDimension() {
        EmbeddingModel model = mock(EmbeddingModel.class);
        when(model.modelName()).thenReturn("qwen3-embedding:4b");
        when(model.dimension()).thenReturn(3);
        when(model.embedAll(anyList())).thenReturn(Response.from(List.of(
                Embedding.from(new float[]{1, 2, 3}), Embedding.from(new float[]{4, 5, 6}))));
        OllamaEmbeddingAdapter adapter = new OllamaEmbeddingAdapter(model, 2);

        assertEquals(2, adapter.embedAll(List.of("a", "b")).size());
        assertEquals(3, adapter.dimension());
        assertEquals("qwen3-embedding:4b", adapter.modelName());
    }
}
