package com.lcx.campus.ai.port;

import java.time.Duration;

public interface AiRateLimitPort {
    boolean allowAnswer(Long tenantId, Long userId, int limit, Duration window);
}
