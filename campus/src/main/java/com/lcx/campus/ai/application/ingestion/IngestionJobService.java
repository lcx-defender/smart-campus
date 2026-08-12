package com.lcx.campus.ai.application.ingestion;

import com.lcx.campus.ai.port.IngestionJobStorePort;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;

@Service
public class IngestionJobService {
    private final IngestionJobStorePort store;
    private final Clock clock;

    public IngestionJobService(IngestionJobStorePort store) {
        this(store, Clock.systemUTC());
    }

    IngestionJobService(IngestionJobStorePort store, Clock clock) {
        this.store = store;
        this.clock = clock;
    }

    public void requireLease(Long jobId, String owner, Duration leaseDuration) {
        if (!store.renew(jobId, owner, clock.instant(), leaseDuration)) {
            throw new IllegalStateException("摄取任务租约已丢失，停止继续发布");
        }
    }
}
