package com.lcx.campus.config;

import com.lcx.campus.ai.infrastructure.redis.RedisStackCommandExecutor;
import com.lcx.campus.ai.infrastructure.redis.RedisStackKnowledgeIndex;
import com.lcx.campus.ai.infrastructure.redis.SpringRedisStackCommandExecutor;
import com.lcx.campus.ai.port.EmbeddingPort;
import com.lcx.campus.ai.port.KnowledgeIndexPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;

@Configuration
public class RedisStackIndexConfig {
    @Bean
    public RedisStackCommandExecutor redisStackCommandExecutor(StringRedisTemplate redisTemplate) {
        return new SpringRedisStackCommandExecutor(redisTemplate);
    }

    @Bean
    public KnowledgeIndexPort knowledgeIndexPort(RedisStackCommandExecutor executor, EmbeddingPort embeddingPort) {
        return new RedisStackKnowledgeIndex(executor, embeddingPort.dimension());
    }
}
