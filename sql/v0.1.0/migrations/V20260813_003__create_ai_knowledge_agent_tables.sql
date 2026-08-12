-- 校园知识库 Agent 事实模型。
-- 本项目不使用数据库外键；关联完整性、租户隔离和删除顺序由应用服务事务保证。
-- 会话删除由应用服务按 tenant_id、user_id 和 conversation_id 在同一事务中物理删除消息、引用、反馈和会话。
-- sys_operate_log 是独立审计事实，本迁移不修改该表，也不随会话删除。

CREATE TABLE `ai_knowledge_base` (
    `knowledge_base_id` bigint NOT NULL AUTO_INCREMENT COMMENT '知识库ID',
    `tenant_id` bigint NOT NULL COMMENT '租户ID，本轮等同学校ID',
    `name` varchar(100) NOT NULL COMMENT '知识库名称',
    `description` varchar(500) NOT NULL DEFAULT '' COMMENT '知识库说明',
    `status` smallint unsigned NOT NULL DEFAULT 0 COMMENT '状态：0启用 1停用 2删除中',
    `is_school_wide` tinyint unsigned NOT NULL DEFAULT 0 COMMENT '是否全校可见：1是 0否',
    `create_by` bigint NOT NULL COMMENT '创建人用户ID',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` bigint NOT NULL COMMENT '更新人用户ID',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`knowledge_base_id`),
    UNIQUE INDEX `uk_ai_knowledge_base_name` (`tenant_id`, `name`),
    INDEX `idx_ai_knowledge_base_page` (`tenant_id`, `status`, `update_time`, `knowledge_base_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='AI知识库';

CREATE TABLE `ai_knowledge_base_role` (
    `knowledge_base_role_id` bigint NOT NULL AUTO_INCREMENT COMMENT '知识库角色范围ID',
    `tenant_id` bigint NOT NULL COMMENT '租户ID',
    `knowledge_base_id` bigint NOT NULL COMMENT '知识库ID',
    `role_id` bigint NOT NULL COMMENT '可见角色ID',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`knowledge_base_role_id`),
    UNIQUE INDEX `uk_ai_kb_role` (`tenant_id`, `knowledge_base_id`, `role_id`),
    INDEX `idx_ai_kb_role_access` (`tenant_id`, `role_id`, `knowledge_base_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='AI知识库角色可见范围';

CREATE TABLE `ai_knowledge_base_dept` (
    `knowledge_base_dept_id` bigint NOT NULL AUTO_INCREMENT COMMENT '知识库部门范围ID',
    `tenant_id` bigint NOT NULL COMMENT '租户ID',
    `knowledge_base_id` bigint NOT NULL COMMENT '知识库ID',
    `dept_id` bigint NOT NULL COMMENT '可见部门ID',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`knowledge_base_dept_id`),
    UNIQUE INDEX `uk_ai_kb_dept` (`tenant_id`, `knowledge_base_id`, `dept_id`),
    INDEX `idx_ai_kb_dept_access` (`tenant_id`, `dept_id`, `knowledge_base_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='AI知识库部门可见范围';

CREATE TABLE `ai_knowledge_document` (
    `document_id` bigint NOT NULL AUTO_INCREMENT COMMENT '知识文档ID',
    `tenant_id` bigint NOT NULL COMMENT '租户ID',
    `knowledge_base_id` bigint NOT NULL COMMENT '知识库ID',
    `name` varchar(255) NOT NULL COMMENT '文档展示名称',
    `status` smallint unsigned NOT NULL DEFAULT 0 COMMENT '状态：0上传 1排队 2处理 3就绪 4启用 5失败 6需OCR 7停用 8删除中',
    `active_version_no` int unsigned NULL DEFAULT NULL COMMENT '当前启用版本号',
    `create_by` bigint NOT NULL COMMENT '创建人用户ID',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_by` bigint NOT NULL COMMENT '更新人用户ID',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`document_id`),
    INDEX `idx_ai_document_page` (`tenant_id`, `knowledge_base_id`, `status`, `update_time`, `document_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='AI知识文档';

CREATE TABLE `ai_knowledge_document_version` (
    `document_version_id` bigint NOT NULL AUTO_INCREMENT COMMENT '知识文档版本ID',
    `tenant_id` bigint NOT NULL COMMENT '租户ID',
    `knowledge_base_id` bigint NOT NULL COMMENT '知识库ID',
    `document_id` bigint NOT NULL COMMENT '知识文档ID',
    `version_no` int unsigned NOT NULL COMMENT '版本号',
    `status` smallint unsigned NOT NULL DEFAULT 0 COMMENT '版本状态，与KnowledgeDocumentStatus一致',
    `stage` smallint unsigned NOT NULL DEFAULT 0 COMMENT '摄取阶段：0无 1解析 2切块 3向量化 4校验 5发布 6清理',
    `object_key` varchar(500) NOT NULL COMMENT '对象存储Key',
    `original_file_name` varchar(255) NOT NULL COMMENT '原始文件名',
    `content_type` varchar(100) NOT NULL COMMENT '文件MIME类型',
    `file_size` bigint unsigned NOT NULL COMMENT '文件字节数',
    `content_hash` char(64) NOT NULL COMMENT '文件SHA-256',
    `embedding_model` varchar(100) NULL DEFAULT NULL COMMENT '向量模型标识',
    `embedding_dimension` int unsigned NULL DEFAULT NULL COMMENT '向量维度',
    `chunk_count` int unsigned NOT NULL DEFAULT 0 COMMENT '切片数量',
    `index_namespace` varchar(255) NULL DEFAULT NULL COMMENT 'Redis物理索引命名空间',
    `error_code` varchar(64) NULL DEFAULT NULL COMMENT '结构化错误码',
    `error_message` varchar(1000) NULL DEFAULT NULL COMMENT '脱敏错误说明',
    `published_time` datetime NULL DEFAULT NULL COMMENT '发布时间',
    `create_by` bigint NOT NULL COMMENT '创建人用户ID',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`document_version_id`),
    UNIQUE INDEX `uk_ai_document_version` (`tenant_id`, `document_id`, `version_no`),
    INDEX `idx_ai_document_version_status` (`tenant_id`, `knowledge_base_id`, `status`, `stage`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='AI知识文档版本';

CREATE TABLE `ai_knowledge_chunk` (
    `knowledge_chunk_id` bigint NOT NULL AUTO_INCREMENT COMMENT '知识切片记录ID',
    `tenant_id` bigint NOT NULL COMMENT '租户ID',
    `knowledge_base_id` bigint NOT NULL COMMENT '知识库ID',
    `document_id` bigint NOT NULL COMMENT '知识文档ID',
    `document_version_id` bigint NOT NULL COMMENT '知识文档版本ID',
    `version_no` int unsigned NOT NULL COMMENT '版本号',
    `chunk_id` char(64) NOT NULL COMMENT '稳定切片SHA-256标识',
    `ordinal_no` int unsigned NOT NULL COMMENT '文档内顺序',
    `content` mediumtext NOT NULL COMMENT '规范化切片正文',
    `page_number` int unsigned NULL DEFAULT NULL COMMENT 'PDF页码',
    `section_path` varchar(500) NULL DEFAULT NULL COMMENT '标题路径',
    `start_offset` int unsigned NULL DEFAULT NULL COMMENT '起始字符偏移',
    `end_offset` int unsigned NULL DEFAULT NULL COMMENT '结束字符偏移',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`knowledge_chunk_id`),
    UNIQUE INDEX `uk_ai_chunk_id` (`tenant_id`, `chunk_id`),
    INDEX `idx_ai_chunk_document` (`tenant_id`, `knowledge_base_id`, `document_id`, `version_no`, `ordinal_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='AI知识切片事实';

CREATE TABLE `ai_ingestion_job` (
    `ingestion_job_id` bigint NOT NULL AUTO_INCREMENT COMMENT '摄取任务ID',
    `tenant_id` bigint NOT NULL COMMENT '租户ID',
    `knowledge_base_id` bigint NOT NULL COMMENT '知识库ID',
    `document_id` bigint NOT NULL COMMENT '知识文档ID',
    `document_version_id` bigint NOT NULL COMMENT '知识文档版本ID',
    `version_no` int unsigned NOT NULL COMMENT '版本号',
    `content_hash` char(64) NOT NULL COMMENT '幂等内容哈希',
    `status` smallint unsigned NOT NULL DEFAULT 0 COMMENT '任务状态：0待执行 1运行 2成功 3失败 4死信',
    `stage` smallint unsigned NOT NULL DEFAULT 0 COMMENT '当前摄取阶段',
    `attempt_count` int unsigned NOT NULL DEFAULT 0 COMMENT '已尝试次数',
    `next_run_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '下次执行时间',
    `lease_owner` varchar(100) NULL DEFAULT NULL COMMENT '租约实例标识',
    `lease_until` datetime NULL DEFAULT NULL COMMENT '租约到期时间',
    `error_code` varchar(64) NULL DEFAULT NULL COMMENT '结构化错误码',
    `error_message` varchar(1000) NULL DEFAULT NULL COMMENT '脱敏错误说明',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`ingestion_job_id`),
    UNIQUE INDEX `uk_ai_ingestion_idempotency` (`tenant_id`, `document_id`, `version_no`, `content_hash`),
    INDEX `idx_ai_ingestion_job_claim` (`tenant_id`, `status`, `next_run_at`, `lease_until`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='AI知识摄取持久化任务';

CREATE TABLE `ai_conversation` (
    `conversation_id` bigint NOT NULL AUTO_INCREMENT COMMENT 'AI会话ID',
    `tenant_id` bigint NOT NULL COMMENT '租户ID',
    `user_id` bigint NOT NULL COMMENT '会话所属用户ID',
    `title` varchar(100) NOT NULL DEFAULT '新会话' COMMENT '会话标题',
    `status` smallint unsigned NOT NULL DEFAULT 0 COMMENT '状态：0活跃 1中断 2失败',
    `last_message_time` datetime NULL DEFAULT NULL COMMENT '最后消息时间',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`conversation_id`),
    INDEX `idx_ai_conversation_page` (`tenant_id`, `user_id`, `update_time`, `conversation_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='AI会话历史';

CREATE TABLE `ai_message` (
    `message_id` bigint NOT NULL AUTO_INCREMENT COMMENT 'AI消息ID',
    `tenant_id` bigint NOT NULL COMMENT '租户ID',
    `user_id` bigint NOT NULL COMMENT '会话所属用户ID',
    `conversation_id` bigint NOT NULL COMMENT 'AI会话ID',
    `role_code` smallint unsigned NOT NULL COMMENT '消息角色：0用户 1助手 2系统',
    `status` smallint unsigned NOT NULL DEFAULT 0 COMMENT '状态：0待处理 1流式中 2完成 3失败 4取消',
    `content` longtext NOT NULL COMMENT '完整消息正文',
    `error_code` varchar(64) NULL DEFAULT NULL COMMENT '结构化错误码',
    `error_message` varchar(500) NULL DEFAULT NULL COMMENT '脱敏错误说明',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`message_id`),
    INDEX `idx_ai_message_page` (`tenant_id`, `conversation_id`, `create_time`, `message_id`),
    INDEX `idx_ai_message_owner` (`tenant_id`, `user_id`, `conversation_id`, `message_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='AI完整消息历史';

CREATE TABLE `ai_message_citation` (
    `message_citation_id` bigint NOT NULL AUTO_INCREMENT COMMENT '消息引用ID',
    `tenant_id` bigint NOT NULL COMMENT '租户ID',
    `user_id` bigint NOT NULL COMMENT '会话所属用户ID',
    `conversation_id` bigint NOT NULL COMMENT 'AI会话ID',
    `message_id` bigint NOT NULL COMMENT '助手消息ID',
    `knowledge_base_id` bigint NOT NULL COMMENT '知识库ID',
    `document_id` bigint NOT NULL COMMENT '知识文档ID',
    `version_no` int unsigned NOT NULL COMMENT '引用版本号',
    `chunk_id` char(64) NOT NULL COMMENT '引用切片ID',
    `document_name` varchar(255) NOT NULL COMMENT '引用时文档名称快照',
    `page_number` int unsigned NULL DEFAULT NULL COMMENT 'PDF页码',
    `section_path` varchar(500) NULL DEFAULT NULL COMMENT '标题路径',
    `rank_no` int unsigned NOT NULL COMMENT '引用排序',
    `retrieval_score` decimal(10,6) NOT NULL COMMENT '融合检索分数',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`message_citation_id`),
    INDEX `idx_ai_citation_message` (`tenant_id`, `conversation_id`, `message_id`, `rank_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='AI消息引用证据';

CREATE TABLE `ai_answer_feedback` (
    `answer_feedback_id` bigint NOT NULL AUTO_INCREMENT COMMENT '答案反馈ID',
    `tenant_id` bigint NOT NULL COMMENT '租户ID',
    `user_id` bigint NOT NULL COMMENT '反馈用户ID',
    `conversation_id` bigint NOT NULL COMMENT 'AI会话ID',
    `message_id` bigint NOT NULL COMMENT '助手消息ID',
    `feedback_code` smallint unsigned NOT NULL COMMENT '反馈：0无帮助 1有帮助',
    `comment` varchar(500) NOT NULL DEFAULT '' COMMENT '反馈说明',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`answer_feedback_id`),
    UNIQUE INDEX `uk_ai_feedback_user_message` (`tenant_id`, `user_id`, `message_id`),
    INDEX `idx_ai_feedback_conversation` (`tenant_id`, `conversation_id`, `message_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='AI答案用户反馈';

CREATE TABLE `ai_evaluation_case` (
    `evaluation_case_id` bigint NOT NULL AUTO_INCREMENT COMMENT '评估用例ID',
    `tenant_id` bigint NOT NULL COMMENT '租户ID',
    `name` varchar(100) NOT NULL COMMENT '用例名称',
    `question` text NOT NULL COMMENT '评估问题',
    `expected_document_id` bigint NULL DEFAULT NULL COMMENT '期望命中文档ID',
    `expected_section` varchar(500) NULL DEFAULT NULL COMMENT '期望章节',
    `should_refuse` tinyint unsigned NOT NULL DEFAULT 0 COMMENT '是否应拒答：1是 0否',
    `role_ids_json` json NOT NULL COMMENT '模拟角色ID数组',
    `dept_ids_json` json NOT NULL COMMENT '模拟部门ID数组',
    `status` smallint unsigned NOT NULL DEFAULT 0 COMMENT '状态：0启用 1停用',
    `create_by` bigint NOT NULL COMMENT '创建人用户ID',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`evaluation_case_id`),
    INDEX `idx_ai_evaluation_case` (`tenant_id`, `status`, `evaluation_case_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='AI离线评估用例';

CREATE TABLE `ai_evaluation_run` (
    `evaluation_run_id` bigint NOT NULL AUTO_INCREMENT COMMENT '评估运行ID',
    `tenant_id` bigint NOT NULL COMMENT '租户ID',
    `status` smallint unsigned NOT NULL DEFAULT 0 COMMENT '运行状态：0待执行 1运行 2成功 3失败 4死信',
    `model_name` varchar(100) NOT NULL COMMENT '语言模型名称',
    `embedding_model` varchar(100) NOT NULL COMMENT '向量模型名称',
    `total_case_count` int unsigned NOT NULL DEFAULT 0 COMMENT '用例总数',
    `completed_case_count` int unsigned NOT NULL DEFAULT 0 COMMENT '已完成数',
    `metrics_json` json NULL DEFAULT NULL COMMENT '聚合指标',
    `create_by` bigint NOT NULL COMMENT '发起人用户ID',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `finish_time` datetime NULL DEFAULT NULL COMMENT '完成时间',
    PRIMARY KEY (`evaluation_run_id`),
    INDEX `idx_ai_evaluation_run` (`tenant_id`, `status`, `create_time`, `evaluation_run_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='AI离线评估运行';

CREATE TABLE `ai_evaluation_result` (
    `evaluation_result_id` bigint NOT NULL AUTO_INCREMENT COMMENT '评估结果ID',
    `tenant_id` bigint NOT NULL COMMENT '租户ID',
    `evaluation_run_id` bigint NOT NULL COMMENT '评估运行ID',
    `evaluation_case_id` bigint NOT NULL COMMENT '评估用例ID',
    `status` smallint unsigned NOT NULL DEFAULT 0 COMMENT '结果状态：0待执行 1运行 2成功 3失败 4死信',
    `answer` longtext NULL DEFAULT NULL COMMENT '模型答案',
    `retrieved_chunk_ids_json` json NULL DEFAULT NULL COMMENT '检索切片ID数组',
    `recall_at_k` decimal(10,6) NULL DEFAULT NULL COMMENT 'Recall@K',
    `reciprocal_rank` decimal(10,6) NULL DEFAULT NULL COMMENT '倒数排名',
    `citation_correct` tinyint unsigned NULL DEFAULT NULL COMMENT '引用是否正确',
    `refusal_correct` tinyint unsigned NULL DEFAULT NULL COMMENT '拒答是否正确',
    `supported` tinyint unsigned NULL DEFAULT NULL COMMENT '答案是否被证据支持',
    `latency_ms` bigint unsigned NULL DEFAULT NULL COMMENT '总耗时毫秒',
    `error_message` varchar(1000) NULL DEFAULT NULL COMMENT '脱敏错误说明',
    `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`evaluation_result_id`),
    UNIQUE INDEX `uk_ai_evaluation_result` (`tenant_id`, `evaluation_run_id`, `evaluation_case_id`),
    INDEX `idx_ai_evaluation_result_status` (`tenant_id`, `evaluation_run_id`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='AI离线评估结果';
