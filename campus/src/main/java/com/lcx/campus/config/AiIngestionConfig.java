package com.lcx.campus.config;

import com.lcx.campus.ai.application.ingestion.IngestionJobWorker;
import com.lcx.campus.ai.domain.service.IngestionStateMachine;
import com.lcx.campus.ai.port.IngestionJobStorePort;
import com.lcx.campus.ai.port.IngestionPipelinePort;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.lang.management.ManagementFactory;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.time.Clock;
import java.time.Duration;
import java.util.UUID;

@Configuration
public class AiIngestionConfig {

    @Bean
    @ConditionalOnBean(IngestionPipelinePort.class)
    public IngestionJobWorker ingestionJobWorker(IngestionJobStorePort store,
                                                 IngestionPipelinePort pipeline,
                                                 AiProperties properties) {
        return new IngestionJobWorker(store, pipeline,
                new IngestionStateMachine(properties.ingestion().maxAttempts(), Duration.ofSeconds(10)),
                instanceOwner(), properties.ingestion().leaseDuration(), Clock.systemUTC());
    }

    private String instanceOwner() {
        String host;
        try {
            host = InetAddress.getLocalHost().getHostName();
        } catch (UnknownHostException exception) {
            host = "unknown-host";
        }
        return host + ":" + ManagementFactory.getRuntimeMXBean().getPid() + ":"
                + UUID.randomUUID().toString().substring(0, 8);
    }
}
