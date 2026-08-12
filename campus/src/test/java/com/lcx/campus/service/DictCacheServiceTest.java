package com.lcx.campus.service;

import com.lcx.campus.domain.vo.DictOptionVo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DictCacheServiceTest {

    private StringRedisTemplate redisTemplate;
    private ValueOperations<String, String> valueOperations;
    private DictCacheService cacheService;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        redisTemplate = mock(StringRedisTemplate.class);
        valueOperations = mock(ValueOperations.class);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        cacheService = new DictCacheService(redisTemplate);
    }

    @Test
    void cachedEmptyListIsAHit() {
        when(valueOperations.get("sys_dict_type:test_type")).thenReturn("[]");

        var result = cacheService.get("test_type");

        assertTrue(result.isPresent());
        assertTrue(result.orElseThrow().isEmpty());
    }

    @Test
    void redisFailureDegradesToCacheMiss() {
        when(valueOperations.get("sys_dict_type:test_type"))
                .thenThrow(new DataAccessResourceFailureException("redis unavailable"));

        assertTrue(cacheService.get("test_type").isEmpty());
    }

    @Test
    void storesOptionsAndEvictsOnlyExactKeys() {
        DictOptionVo option = new DictOptionVo();
        option.setValue(1);
        option.setLabel("正常");
        cacheService.put("type_a", List.of(option));
        cacheService.evictAll(List.of("type_a", "type_b"));

        verify(valueOperations).set("sys_dict_type:type_a", "[{\"defaultOption\":false,\"label\":\"正常\",\"value\":1}]");
        verify(redisTemplate).delete(List.of("sys_dict_type:type_a", "sys_dict_type:type_b"));
        verify(redisTemplate, never()).keys(org.mockito.ArgumentMatchers.anyString());
        assertEquals("sys_dict_type:type_a", cacheService.key("type_a"));
    }
}
