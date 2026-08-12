package com.lcx.campus.ai.port;

import com.lcx.campus.ai.domain.model.IngestionJob;

public interface IngestionPipelinePort {
    void process(IngestionJob job, String leaseOwner);
}
