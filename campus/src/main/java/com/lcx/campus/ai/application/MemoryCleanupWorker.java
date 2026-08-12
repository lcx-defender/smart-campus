package com.lcx.campus.ai.application;

import com.lcx.campus.ai.port.MemoryCleanupPort;
import com.lcx.campus.ai.port.WorkingMemoryPort;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class MemoryCleanupWorker {
    private final MemoryCleanupPort jobs;
    private final WorkingMemoryPort memory;

    public MemoryCleanupWorker(MemoryCleanupPort jobs, WorkingMemoryPort memory) {
        this.jobs = jobs; this.memory = memory;
    }

    @Scheduled(fixedDelayString = "${campus.ai.memory.cleanup-interval:10s}")
    public void runOnce() {
        jobs.claimDue().ifPresent(job -> {
            try {
                memory.delete(job.tenantId(), job.userId(), job.conversationId());
                jobs.complete(job.jobId());
            } catch (RuntimeException exception) {
                jobs.retry(job.jobId(), job.attemptCount(), exception.getMessage());
            }
        });
    }
}
