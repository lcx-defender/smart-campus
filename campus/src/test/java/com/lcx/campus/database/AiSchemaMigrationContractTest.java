package com.lcx.campus.database;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AiSchemaMigrationContractTest {

    private static final String MIGRATION_RELATIVE_PATH =
            "sql/v0.1.0/migrations/V20260813_003__create_ai_knowledge_agent_tables.sql";
    private static final String JOB_GENERATION_MIGRATION_RELATIVE_PATH =
            "sql/v0.1.0/migrations/V20260813_004__add_ai_ingestion_job_generation.sql";
    private static final String GLOBAL_CLAIM_INDEX_MIGRATION_RELATIVE_PATH =
            "sql/v0.1.0/migrations/V20260813_005__add_ai_ingestion_global_claim_index.sql";

    @Test
    void migrationCreatesAllKnowledgeConversationAndEvaluationFacts() throws IOException {
        String sql = normalizedSql();
        List<String> requiredTables = List.of(
                "ai_knowledge_base", "ai_knowledge_base_role", "ai_knowledge_base_dept",
                "ai_knowledge_document", "ai_knowledge_document_version", "ai_knowledge_chunk",
                "ai_ingestion_job", "ai_conversation", "ai_message", "ai_message_citation",
                "ai_answer_feedback", "ai_evaluation_case", "ai_evaluation_run", "ai_evaluation_result");

        requiredTables.forEach(table -> assertTrue(sql.contains("create table `" + table + "`"), table));
    }

    @Test
    void migrationUsesNumericEnumCodesAndTenantLeadingIndexes() throws IOException {
        String sql = normalizedSql();

        assertTrue(sql.contains("`status` smallint unsigned"));
        assertTrue(sql.contains("`stage` smallint unsigned"));
        assertTrue(sql.contains("idx_ai_ingestion_job_claim` (`tenant_id`, `status`, `next_run_at`, `lease_until`)"));
        assertTrue(sql.contains("idx_ai_message_page` (`tenant_id`, `conversation_id`, `create_time`, `message_id`)"));
        assertTrue(sql.contains("uk_ai_document_version` (`tenant_id`, `document_id`, `version_no`)"));
        assertFalse(sql.matches("(?s).*`(status|stage)`\\s+(varchar|char|enum).*"));
    }

    @Test
    void migrationAvoidsForeignKeysAndKeepsAuditIndependent() throws IOException {
        String sql = normalizedSql();

        assertFalse(sql.contains("foreign key"));
        assertFalse(sql.contains("references `sys_operate_log`"));
        assertFalse(sql.contains("alter table `sys_operate_log`"));
        assertTrue(sql.contains("会话删除由应用服务按 tenant_id、user_id 和 conversation_id 在同一事务中物理删除"));
    }

    @Test
    void retryMigrationAddsGenerationToIdempotencyKey() throws IOException {
        String sql = Files.readString(findProjectRoot().resolve(JOB_GENERATION_MIGRATION_RELATIVE_PATH))
                .toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");

        assertTrue(sql.contains("add column `job_generation` int unsigned not null default 1"));
        assertTrue(sql.contains("`content_hash`, `job_generation`)"));
        assertFalse(sql.contains("foreign key"));
    }

    @Test
    void globalClaimMigrationSupportsMultiInstanceScheduling() throws IOException {
        String sql = Files.readString(findProjectRoot().resolve(GLOBAL_CLAIM_INDEX_MIGRATION_RELATIVE_PATH))
                .toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");

        assertTrue(sql.contains("idx_ai_ingestion_global_claim"));
        assertTrue(sql.contains("(`status`, `next_run_at`, `lease_until`, `ingestion_job_id`)"));
        assertFalse(sql.contains("foreign key"));
    }

    private String normalizedSql() throws IOException {
        return Files.readString(findProjectRoot().resolve(MIGRATION_RELATIVE_PATH))
                .toLowerCase(Locale.ROOT)
                .replaceAll("\\s+", " ");
    }

    private Path findProjectRoot() {
        Path current = Path.of("").toAbsolutePath();
        while (current != null && !Files.exists(current.resolve("sql"))) {
            current = current.getParent();
        }
        if (current == null) {
            throw new IllegalStateException("未找到项目根目录");
        }
        return current;
    }
}
