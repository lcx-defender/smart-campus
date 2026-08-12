package com.lcx.campus.ai.port;

import com.lcx.campus.ai.domain.model.FloatVector;

import java.util.List;

public interface EmbeddingPort {

    List<FloatVector> embedAll(List<String> texts);

    String modelName();

    int dimension();
}
