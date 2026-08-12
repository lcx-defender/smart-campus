package com.lcx.campus.ai.infrastructure.redis;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lcx.campus.ai.domain.model.ChatGenerationRequest.ChatTurn;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class RedisWorkingMemoryAdapterTest {
    @Test
    void usesTenantUserConversationKeyTtlAndKeepsOnlyRecentMessages() {
        StringRedisTemplate redis = mock(StringRedisTemplate.class);
        @SuppressWarnings("unchecked") ValueOperations<String, String> values = mock(ValueOperations.class);
        when(redis.opsForValue()).thenReturn(values);
        RedisWorkingMemoryAdapter adapter = new RedisWorkingMemoryAdapter(redis, new ObjectMapper(), 2);

        adapter.replace(11L, 101L, 9L, List.of(new ChatTurn(0, "一"), new ChatTurn(1, "二"),
                new ChatTurn(0, "三")), Duration.ofMinutes(30));

        verify(values).set(eq("ai:memory:11:101:9"), argThat(json -> !json.contains("一")
                && json.contains("二") && json.contains("三")), eq(Duration.ofMinutes(30)));
        assertEquals("ai:memory:11:101:9", adapter.key(11L, 101L, 9L));
    }
}
