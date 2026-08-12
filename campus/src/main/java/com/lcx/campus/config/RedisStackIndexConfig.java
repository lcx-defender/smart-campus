package com.lcx.campus.config;

import com.lcx.campus.ai.application.retrieval.AuthorizedRetrievalService;
import com.lcx.campus.ai.application.retrieval.HybridRetrievalService;
import com.lcx.campus.ai.application.KnowledgeAnswerApplicationService;
import com.lcx.campus.ai.port.ChatModelPort;
import com.lcx.campus.ai.infrastructure.redis.RedisStackCommandExecutor;
import com.lcx.campus.ai.infrastructure.redis.RedisStackKnowledgeIndex;
import com.lcx.campus.ai.infrastructure.redis.SpringRedisStackCommandExecutor;
import com.lcx.campus.ai.port.EmbeddingPort;
import com.lcx.campus.ai.port.KnowledgeIndexPort;
import com.lcx.campus.ai.port.CurrentAiUserPort;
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
        return new RedisStackKnowledgeIndex(executor, embeddingPort.dimension(), embeddingPort);
    }

    @Bean
    public HybridRetrievalService hybridRetrievalService(AiProperties properties) {
        return new HybridRetrievalService(60, properties.retrieval().minEvidenceScore());
    }

    @Bean
    public AuthorizedRetrievalService authorizedRetrievalService(CurrentAiUserPort currentUser,
                                                                 KnowledgeIndexPort index,
                                                                 HybridRetrievalService hybridRetrieval,
                                                                 AiProperties properties) {
        return new AuthorizedRetrievalService(currentUser, index, hybridRetrieval,
                properties.retrieval().finalTopK());
    }

    @Bean
    public KnowledgeAnswerApplicationService knowledgeAnswerApplicationService(AuthorizedRetrievalService retrieval,
                                                                               ChatModelPort chatModel) {
        return new KnowledgeAnswerApplicationService(retrieval, chatModel);
    }
}
