package com.lcx.campus.ai.infrastructure.guard;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import com.lcx.campus.ai.port.AiRateLimitPort;
import java.time.Duration;

@Component
public class AiRateLimiter implements AiRateLimitPort {
    private final StringRedisTemplate redis;
    public AiRateLimiter(StringRedisTemplate redis) { this.redis = redis; }

    @Override
    public boolean allowAnswer(Long tenantId, Long userId, int limit, Duration window) {
        String key = "ai:rate:answer:%d:%d".formatted(tenantId, userId);
        Long count = redis.opsForValue().increment(key);
        if (count != null && count == 1) redis.expire(key, window);
        return count != null && count <= limit;
    }
}
