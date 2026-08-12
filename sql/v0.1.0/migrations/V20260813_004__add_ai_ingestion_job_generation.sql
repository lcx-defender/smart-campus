-- 为同一文档版本的失败重试增加任务代次，避免与首次摄取任务的幂等键冲突。
ALTER TABLE `ai_ingestion_job`
    DROP INDEX `uk_ai_ingestion_idempotency`,
    ADD COLUMN `job_generation` int unsigned NOT NULL DEFAULT 1 COMMENT '同一版本任务代次，重试时递增' AFTER `content_hash`,
    ADD UNIQUE INDEX `uk_ai_ingestion_idempotency`
        (`tenant_id`, `document_id`, `version_no`, `content_hash`, `job_generation`);
