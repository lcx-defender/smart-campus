package com.lcx.campus.ai.infrastructure.redis;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lcx.campus.ai.domain.model.ChatGenerationRequest.ChatTurn;
import com.lcx.campus.ai.port.WorkingMemoryPort;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

@Component
public class RedisWorkingMemoryAdapter implements WorkingMemoryPort {
    private static final TypeReference<List<ChatTurn>> TURN_LIST = new TypeReference<>() { };
    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;
    private final int recentMessageCount;

    public RedisWorkingMemoryAdapter(StringRedisTemplate redis, ObjectMapper objectMapper,
                                     com.lcx.campus.config.AiProperties properties) {
        this(redis, objectMapper, properties.memory().recentMessageCount());
    }

    public RedisWorkingMemoryAdapter(StringRedisTemplate redis, ObjectMapper objectMapper, int recentMessageCount) {
        this.redis = redis;
        this.objectMapper = objectMapper;
        this.recentMessageCount = recentMessageCount;
    }

    @Override
    public Optional<List<ChatTurn>> get(Long tenantId, Long userId, Long conversationId) {
        String json = redis.opsForValue().get(key(tenantId, userId, conversationId));
        if (json == null) return Optional.empty();
        try { return Optional.of(objectMapper.readValue(json, TURN_LIST)); }
        catch (Exception exception) { throw new IllegalStateException("AI 工作记忆反序列化失败", exception); }
    }

    @Override
    public void replace(Long tenantId, Long userId, Long conversationId, List<ChatTurn> turns, Duration ttl) {
        int from = Math.max(0, turns.size() - recentMessageCount);
        try {
            redis.opsForValue().set(key(tenantId, userId, conversationId),
                    objectMapper.writeValueAsString(turns.subList(from, turns.size())), ttl);
        } catch (Exception exception) { throw new IllegalStateException("AI 工作记忆写入失败", exception); }
    }

    @Override
    public void delete(Long tenantId, Long userId, Long conversationId) {
        redis.delete(key(tenantId, userId, conversationId));
    }

    public String key(Long tenantId, Long userId, Long conversationId) {
        return "ai:memory:%d:%d:%d".formatted(tenantId, userId, conversationId);
    }
}
