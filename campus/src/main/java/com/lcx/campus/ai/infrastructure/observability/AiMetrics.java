package com.lcx.campus.ai.infrastructure.observability;

import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class AiMetrics {
    private final MeterRegistry registry;
    public AiMetrics(MeterRegistry registry) { this.registry = registry; }
    public void refusal(String tenant) { registry.counter("campus.ai.answer.refused", "tenant", tenant).increment(); }
    public void modelError(String code) { registry.counter("campus.ai.model.error", "code", code).increment(); }
    public void authorizationFiltered() { registry.counter("campus.ai.retrieval.authorization_filtered").increment(); }
    public void memoryCleanupRetry() { registry.counter("campus.ai.memory.cleanup_retry").increment(); }
}
