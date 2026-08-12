package com.lcx.campus.ai.migration;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class LegacyAiRemovalTest {

    private static final List<String> FORBIDDEN_PRODUCTION_MARKERS = List.of(
            "org.springframework.ai",
            "SimpleVectorStore",
            "InMemoryChatMemory",
            "InMemoryChatHistoryRepository",
            "chat-pdf.json",
            "chat-history.json",
            "customer-service-history.json"
    );

    @Test
    void productionSourcesAndPomDoNotContainLegacyAiImplementation() throws IOException {
        Path projectRoot = Path.of(System.getProperty("user.dir"));
        String pom = Files.readString(projectRoot.resolve("pom.xml"));
        assertThat(pom).doesNotContain("spring-ai");

        try (var files = Files.walk(projectRoot.resolve("src/main"))) {
            List<Path> productionFiles = files.filter(Files::isRegularFile).toList();
            for (Path file : productionFiles) {
                String source = Files.readString(file);
                assertThat(source)
                        .as("旧 AI 标记不得残留在生产文件 %s", file)
                        .doesNotContain(FORBIDDEN_PRODUCTION_MARKERS.toArray(String[]::new));
            }
        }
    }

    @Test
    void langChain4jAdaptersAreAvailable() throws ClassNotFoundException {
        assertThat(Class.forName("com.lcx.campus.ai.infrastructure.llm.DeepSeekChatModelAdapter")).isNotNull();
        assertThat(Class.forName("com.lcx.campus.ai.infrastructure.llm.OllamaEmbeddingAdapter")).isNotNull();
    }
}
