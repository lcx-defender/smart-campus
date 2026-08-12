package com.lcx.campus.ai.infrastructure.redis;

import com.lcx.campus.ai.domain.model.FloatVector;
import com.lcx.campus.ai.domain.model.IndexChunk;
import com.lcx.campus.ai.domain.model.IndexNamespace;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RedisStackKnowledgeIndexIntegrationTest {
    @Test
    void oldActiveNamespaceChangesOnlyAfterValidationAndActivation() {
        RedisStackCommandExecutor executor = mock(RedisStackCommandExecutor.class);
        when(executor.count(any())).thenReturn(1L);
        RedisStackKnowledgeIndex index = new RedisStackKnowledgeIndex(executor, 3);
        IndexNamespace namespace = new IndexNamespace(11L, 5L, 20L, 2);
        index.stage(namespace, List.of(new IndexChunk("c1", "校规", new FloatVector(new float[]{1, 2, 3}),
                1, "第一章", 0, List.of(7L), List.of(21L))));

        assertTrue(index.validate(namespace, 1).valid());
        index.activate(namespace);

        verify(executor).activate(namespace, "ai:idx:11:5:20:2:d3");
        assertEquals("ai:idx:11:5:20:2:d3", index.indexName(namespace));
    }
}
