package com.lcx.campus.ai.domain.service;

import com.lcx.campus.ai.domain.model.RetrievalCandidate;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReciprocalRankFusionTest {
    @Test
    void mergesByChunkIdWithDeterministicRanking() {
        RetrievalCandidate a = candidate("a", 1L);
        RetrievalCandidate b = candidate("b", 2L);
        var result = new ReciprocalRankFusion(60).fuse(List.of(a, b), List.of(b, a), 10);
        assertEquals(List.of("a", "b"), result.stream().map(RetrievalCandidate::chunkId).toList());
        assertTrue(result.get(0).score() > 0.98 && result.get(0).score() <= 1.0);
    }

    private RetrievalCandidate candidate(String id, Long documentId) {
        return new RetrievalCandidate(id, documentId, 1, id, 1, "s", 0);
    }
}
