package com.lcx.campus.ai.application.evaluation;

import java.util.List;

public class KnowledgeEvaluationService {
    public EvaluationMetrics evaluate(List<String> retrievedChunkIds, String expectedChunkId,
                                      boolean refused, boolean shouldRefuse) {
        int rank = retrievedChunkIds.indexOf(expectedChunkId) + 1;
        double recall = rank > 0 ? 1.0 : 0.0;
        double reciprocalRank = rank > 0 ? 1.0 / rank : 0.0;
        return new EvaluationMetrics(recall, reciprocalRank, refused == shouldRefuse ? 1.0 : 0.0);
    }
    public record EvaluationMetrics(double recallAtK, double reciprocalRank, double refusalAccuracy) { }
}
