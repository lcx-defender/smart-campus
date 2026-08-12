package com.lcx.campus.ai.application.ingestion;

import com.lcx.campus.ai.domain.model.IngestionJob;
import com.lcx.campus.ai.domain.service.IngestionStateMachine;
import com.lcx.campus.ai.port.IngestionJobStorePort;
import com.lcx.campus.ai.port.IngestionPipelinePort;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class IngestionJobWorkerTest {
    @Test
    void externalPipelineRunsAfterAtomicClaimAndSuccessKeepsOwnerGuard() {
        IngestionJobStorePort store = mock(IngestionJobStorePort.class);
        IngestionPipelinePort pipeline = mock(IngestionPipelinePort.class);
        IngestionJob job = new IngestionJob(1L, 11L, 5L, 20L, 30L, 1, "hash", 1, 0);
        Instant now = Instant.parse("2026-08-13T00:00:00Z");
        when(store.claim("node-a", now, Duration.ofMinutes(2))).thenReturn(Optional.of(job));
        IngestionJobWorker worker = new IngestionJobWorker(store, pipeline,
                new IngestionStateMachine(3, Duration.ofSeconds(10)), "node-a",
                Duration.ofMinutes(2), Clock.fixed(now, ZoneOffset.UTC));

        worker.runOne();

        verify(pipeline).process(job, "node-a");
        verify(store).succeed(1L, "node-a");
    }
}
