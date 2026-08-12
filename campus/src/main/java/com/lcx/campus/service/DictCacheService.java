package com.lcx.campus.service;

import com.alibaba.fastjson2.JSON;
import com.lcx.campus.domain.vo.DictOptionVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static com.lcx.campus.constant.RedisConstants.SYS_DICT_KEY;

/**
 * 字典选项缓存边界。Redis 故障时统一降级，由调用方回源数据库。
 */
@Slf4j
@Service
public class DictCacheService {

    private final StringRedisTemplate redisTemplate;

    public DictCacheService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public Optional<List<DictOptionVo>> get(String dictType) {
        try {
            String json = redisTemplate.opsForValue().get(key(dictType));
            if (json == null) {
                return Optional.empty();
            }
            List<DictOptionVo> options = JSON.parseArray(json, DictOptionVo.class);
            return Optional.of(options == null ? Collections.emptyList() : options);
        } catch (RuntimeException exception) {
            log.warn("读取字典缓存失败，回源数据库，dictType={}", dictType, exception);
            return Optional.empty();
        }
    }

    public void put(String dictType, List<DictOptionVo> options) {
        try {
            redisTemplate.opsForValue().set(key(dictType), JSON.toJSONString(options));
        } catch (RuntimeException exception) {
            log.warn("写入字典缓存失败，dictType={}", dictType, exception);
        }
    }

    public void evict(String dictType) {
        try {
            redisTemplate.delete(key(dictType));
        } catch (RuntimeException exception) {
            log.warn("删除字典缓存失败，dictType={}", dictType, exception);
        }
    }

    public void evictAll(Collection<String> dictTypes) {
        if (dictTypes == null || dictTypes.isEmpty()) {
            return;
        }
        List<String> keys = dictTypes.stream().distinct().map(this::key).toList();
        try {
            redisTemplate.delete(keys);
        } catch (RuntimeException exception) {
            log.warn("批量删除字典缓存失败，dictTypes={}", dictTypes, exception);
        }
    }

    String key(String dictType) {
        return SYS_DICT_KEY + dictType;
    }
}
