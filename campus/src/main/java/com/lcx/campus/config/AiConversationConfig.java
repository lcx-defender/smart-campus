package com.lcx.campus.config;

import com.lcx.campus.ai.application.ConversationContextService;
import com.lcx.campus.ai.port.ConversationStorePort;
import com.lcx.campus.ai.port.WorkingMemoryPort;
import com.lcx.campus.ai.application.ToolRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConversationConfig {
    @Bean
    public ConversationContextService conversationContextService(ConversationStorePort store,
                                                                 WorkingMemoryPort memory,
                                                                 AiProperties properties) {
        return new ConversationContextService(store, memory, properties.memory().recentMessageCount(),
                properties.memory().ttl());
    }

    @Bean
    public ToolRegistry toolRegistry() { return new ToolRegistry(); }
}
