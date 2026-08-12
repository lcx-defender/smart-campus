package com.lcx.campus.ai.domain.service;

import com.lcx.campus.ai.domain.model.RetrievalCandidate;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EvidenceGateTest {
    @Test
    void rejectsEmptyAndLowScoreEvidence() {
        EvidenceGate gate = new EvidenceGate(0.5);
        assertFalse(gate.hasEnoughEvidence(List.of()));
        assertFalse(gate.hasEnoughEvidence(List.of(new RetrievalCandidate("a", 1L, 1, "", 1, "", 0.4))));
        assertTrue(gate.hasEnoughEvidence(List.of(new RetrievalCandidate("a", 1L, 1, "", 1, "", 0.7))));
    }
}
