-- 每次写工具调用前均需用户确认；令牌绑定租户、用户、工具和参数哈希并一次性消费。
CREATE TABLE `ai_tool_confirmation` (
    `tool_confirmation_id` bigint NOT NULL AUTO_INCREMENT COMMENT '写工具确认ID',
    `tenant_id` bigint NOT NULL COMMENT '租户ID',
    `user_id` bigint NOT NULL COMMENT '确认用户ID',
    `tool_name` varchar(100) NOT NULL COMMENT '工具名称',
    `parameter_hash` char(64) NOT NULL COMMENT '规范化参数SHA-256',
    `impact_summary` varchar(500) NOT NULL COMMENT '本次写操作影响说明',
    `status` smallint unsigned NOT NULL DEFAULT 0 COMMENT '状态：0待确认 1已消费 2过期 3拒绝',
    `expires_at` datetime NOT NULL COMMENT '确认过期时间',
    `consumed_at` datetime NULL DEFAULT NULL COMMENT '消费或拒绝时间',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`tool_confirmation_id`),
    INDEX `idx_ai_tool_confirmation_consume` (`tenant_id`, `user_id`, `tool_confirmation_id`, `status`, `expires_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='AI写工具逐次确认';
