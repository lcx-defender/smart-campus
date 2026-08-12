-- Redis 工作记忆删除失败的持久化补偿任务；会话域 MySQL 数据仍在请求事务中立即物理删除。
CREATE TABLE `ai_memory_cleanup_job` (
    `memory_cleanup_job_id` bigint NOT NULL AUTO_INCREMENT COMMENT '工作记忆清理任务ID',
    `tenant_id` bigint NOT NULL COMMENT '租户ID',
    `user_id` bigint NOT NULL COMMENT '用户ID',
    `conversation_id` bigint NOT NULL COMMENT '已删除会话ID',
    `status` smallint unsigned NOT NULL DEFAULT 0 COMMENT '状态：0待执行 1运行 2完成 3失败',
    `attempt_count` int unsigned NOT NULL DEFAULT 0 COMMENT '尝试次数',
    `next_run_at` datetime NOT NULL COMMENT '下次执行时间',
    `last_error` varchar(500) NULL DEFAULT NULL COMMENT '脱敏错误说明',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`memory_cleanup_job_id`),
    INDEX `idx_ai_memory_cleanup_claim` (`status`, `next_run_at`, `memory_cleanup_job_id`),
    INDEX `idx_ai_memory_cleanup_owner` (`tenant_id`, `user_id`, `conversation_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='AI工作记忆清理补偿任务';
