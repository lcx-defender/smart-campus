package com.lcx.campus.ai.domain.service;

import com.lcx.campus.ai.domain.model.RetrievalCandidate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ReciprocalRankFusion {
    private final int rankConstant;

    public ReciprocalRankFusion(int rankConstant) {
        this.rankConstant = rankConstant;
    }

    public List<RetrievalCandidate> fuse(List<RetrievalCandidate> vectorResults,
                                        List<RetrievalCandidate> keywordResults, int limit) {
        Map<String, Double> scores = new HashMap<>();
        Map<String, RetrievalCandidate> candidates = new LinkedHashMap<>();
        accumulate(vectorResults, scores, candidates);
        accumulate(keywordResults, scores, candidates);
        double maximumScore = 2.0 / (rankConstant + 1);
        return candidates.values().stream()
                .map(candidate -> new RetrievalCandidate(candidate.chunkId(), candidate.knowledgeBaseId(), candidate.documentId(),
                        candidate.versionNo(), candidate.content(), candidate.pageNumber(), candidate.sectionPath(),
                        scores.get(candidate.chunkId()) / maximumScore))
                .sorted((left, right) -> {
                    int score = Double.compare(right.score(), left.score());
                    return score != 0 ? score : left.chunkId().compareTo(right.chunkId());
                })
                .limit(limit).toList();
    }

    private void accumulate(List<RetrievalCandidate> source, Map<String, Double> scores,
                            Map<String, RetrievalCandidate> candidates) {
        for (int i = 0; i < source.size(); i++) {
            RetrievalCandidate candidate = source.get(i);
            candidates.putIfAbsent(candidate.chunkId(), candidate);
            scores.merge(candidate.chunkId(), 1.0 / (rankConstant + i + 1), Double::sum);
        }
    }
}
