package com.lcx.campus.ai.domain.service;

import com.lcx.campus.ai.domain.model.RetrievalCandidate;

import java.util.List;

public class EvidenceGate {
    private final double minimumScore;

    public EvidenceGate(double minimumScore) {
        this.minimumScore = minimumScore;
    }

    public boolean hasEnoughEvidence(List<RetrievalCandidate> candidates) {
        return !candidates.isEmpty() && candidates.get(0).score() >= minimumScore;
    }
}
