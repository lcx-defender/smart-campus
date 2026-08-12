package com.lcx.campus.ai.application.ingestion;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class IngestionJobScheduler {
    private final ObjectProvider<IngestionJobWorker> workerProvider;

    public IngestionJobScheduler(ObjectProvider<IngestionJobWorker> workerProvider) {
        this.workerProvider = workerProvider;
    }

    @Scheduled(fixedDelayString = "${campus.ai.ingestion.poll-interval:2s}")
    public void poll() {
        IngestionJobWorker worker = workerProvider.getIfAvailable();
        if (worker != null) {
            worker.runOne();
        }
    }
}
