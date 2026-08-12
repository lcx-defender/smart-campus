-- 多实例 Worker 跨租户领取任务时使用的全局调度索引；业务查询仍使用 tenant_id 前导索引。
ALTER TABLE `ai_ingestion_job`
    ADD INDEX `idx_ai_ingestion_global_claim`
        (`status`, `next_run_at`, `lease_until`, `ingestion_job_id`);
