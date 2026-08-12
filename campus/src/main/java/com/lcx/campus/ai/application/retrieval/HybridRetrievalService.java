package com.lcx.campus.ai.application.retrieval;

import com.lcx.campus.ai.domain.model.RetrievalCandidate;
import com.lcx.campus.ai.domain.service.EvidenceGate;
import com.lcx.campus.ai.domain.service.ReciprocalRankFusion;

import java.util.List;

public class HybridRetrievalService {
    private final ReciprocalRankFusion fusion;
    private final EvidenceGate evidenceGate;

    public HybridRetrievalService(int rankConstant, double minimumScore) {
        this.fusion = new ReciprocalRankFusion(rankConstant);
        this.evidenceGate = new EvidenceGate(minimumScore);
    }

    public List<RetrievalCandidate> merge(List<RetrievalCandidate> vector,
                                          List<RetrievalCandidate> keyword, int finalTopK) {
        List<RetrievalCandidate> fused = fusion.fuse(vector, keyword, finalTopK * 2);
        return selectEvidence(fused, finalTopK);
    }

    public List<RetrievalCandidate> selectEvidence(List<RetrievalCandidate> fused, int finalTopK) {
        List<RetrievalCandidate> diverse = limitPerDocument(fused, finalTopK, 3);
        return evidenceGate.hasEnoughEvidence(diverse) ? diverse : List.of();
    }

    private List<RetrievalCandidate> limitPerDocument(List<RetrievalCandidate> candidates,
                                                       int totalLimit, int documentLimit) {
        java.util.Map<Long, Integer> counts = new java.util.HashMap<>();
        return candidates.stream().filter(candidate -> {
            int count = counts.getOrDefault(candidate.documentId(), 0);
            if (count >= documentLimit) return false;
            counts.put(candidate.documentId(), count + 1);
            return true;
        }).limit(totalLimit).toList();
    }
}
