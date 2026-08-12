# 校园知识库 Agent 实施说明

## 目标与边界

本版本已将旧 Spring AI、本地向量文件和本地会话文件切换为 LangChain4j 知识库 Agent。首期只开放知识库问答和知识库管理，不开放任何写业务工具；后续写工具必须在每一次执行前取得用户确认。

系统面向生产多实例与多用户：MySQL 保存事实数据和完整会话历史，Redis Stack 提供向量、BM25、短期工作记忆、限流和可重试任务协作。Redis 数据均可从 MySQL 或原文重新构建。

## 请求链路

1. 后端从登录态取得 `tenantId`、`userId`、`identityId`，客户端和模型不能提交或扩大身份范围。
2. 后端计算当前用户的全校、角色、部门可见条件，Redis 查询强制附加租户、知识库、ACTIVE 版本和三级权限过滤。
3. 向量检索与 BM25 使用 RRF 融合，并经过证据门槛；证据不足时直接返回拒答，不调用语言模型。
4. 证据充分时由 DeepSeek 流式生成，SSE 依次返回开始、增量、引用、完成或失败事件。
5. 用户问题、答案和引用持久化到 MySQL；Redis 只保存最近消息，缓存缺失时从 MySQL 重建。

## 模型与基础设施

- 语言模型：DeepSeek OpenAI-compatible API，经 LangChain4j `StreamingChatModel` 和自有 `ChatModelPort` 接入。
- 向量模型：Ollama 部署 `qwen3-embedding:4b`（可配置），经自有 `EmbeddingPort` 接入。
- 知识索引：Redis Stack HASH + RediSearch BM25 + HNSW。索引按版本 stage，校验块数后原子切换 ACTIVE 指针，失败不会覆盖旧版本。
- 历史数据：MySQL 持久化会话、消息、引用、反馈；用户删除会话时在事务中立即物理删除这些领域数据。
- 审计：独立操作日志不随会话删除，且不得复制聊天正文。

## 文档摄取与恢复

支持 PDF、DOCX、TXT、Markdown，单文件默认上限 50MB。后端联合校验扩展名、MIME 和文件签名；无文本扫描 PDF 进入 `OCR_REQUIRED(6)`。摄取任务通过租约支持多实例领取、超时接管、指数退避和死信；解析、切块、向量化、校验、发布状态均持久化，可在进程重启后恢复。

文档更新生成新版本，不提前替换线上 ACTIVE 版本；停用或删除后不能再被检索。索引丢失时可依据 MySQL 文档版本、对象存储原文和摄取任务重新构建。

## 权限与工具安全

知识可见范围支持全校、角色、部门三级。权限过滤条件只由后端根据当前身份计算，模型 Prompt、用户问题和前端参数均不能参与授权判断。所有 MySQL 查询必须携带 `tenant_id`，会话读写还必须携带 `user_id`。

首期 `ToolRegistry` 为空。未来任何写工具调用均需消费一条绑定 `tenantId + userId + toolName + parameterHash + expiresAt` 的确认记录；条件更新保证确认只能使用一次，参数变化后必须重新确认。

## 整数状态协议

所有状态枚举的 `code` 均为 `Integer`，后端 DTO/VO/PO 和接口字段统一使用 `Integer`，前端统一使用经 `Number.isInteger` 校验的 `number`，拒绝数字字符串、枚举名称和小数。

| 类型 | 数值编码 |
| --- | --- |
| 知识库 | `ACTIVE(0)`、`DISABLED(1)`、`DELETING(2)` |
| 文档 | `UPLOADED(0)`、`QUEUED(1)`、`PROCESSING(2)`、`READY(3)`、`ACTIVE(4)`、`FAILED(5)`、`OCR_REQUIRED(6)`、`DISABLED(7)`、`DELETING(8)` |
| 摄取任务 | `PENDING(0)`、`RUNNING(1)`、`SUCCEEDED(2)`、`FAILED(3)`、`DEAD_LETTER(4)` |
| 摄取阶段 | `NONE(0)`、`PARSING(1)`、`CHUNKING(2)`、`EMBEDDING(3)`、`VALIDATING(4)`、`PUBLISHING(5)`、`CLEANING(6)` |
| 会话 | `ACTIVE(0)`、`INTERRUPTED(1)`、`FAILED(2)` |
| 消息 | `PENDING(0)`、`STREAMING(1)`、`COMPLETED(2)`、`FAILED(3)`、`CANCELLED(4)` |
| 消息角色 | `USER(0)`、`ASSISTANT(1)`、`SYSTEM(2)` |
| SSE 事件 | `STARTED(0)`、`DELTA(1)`、`CITATION(2)`、`COMPLETED(3)`、`FAILED(4)`、`REFUSED(5)` |
| 写确认 | `PENDING(0)`、`CONSUMED(1)`、`EXPIRED(2)`、`REJECTED(3)` |
| 记忆清理 | `PENDING(0)`、`RUNNING(1)`、`COMPLETED(2)`、`FAILED(3)` |

## 配置、监控与故障策略

关键环境变量包括 `DEEPSEEK_API_KEY`、`DEEPSEEK_BASE_URL`、`DEEPSEEK_MODEL_NAME`、`OLLAMA_BASE_URL`、`OLLAMA_EMBEDDING_MODEL`，以及 `AI_RETRIEVAL_*`、`AI_INGESTION_*`、`AI_MEMORY_*`。仓库不得保存真实密钥。

Micrometer 指标覆盖拒答、模型错误、越权过滤、记忆清理重试等事件，不记录问题或答案正文。问答按租户和用户限流；Redis 全不可用时采用失败关闭，不绕过授权检索直接调用模型。上线前必须在生产等价环境完成真实 Redis Stack、MySQL、Ollama、DeepSeek 的容量、P95、断流、重启和索引切换演练。

## 浏览器能力与接口

动态菜单组件 `ai/knowledge/index` 提供知识库创建、范围配置、文档上传/更新/停用/删除和解析索引状态查看；`ai/chat/index` 提供多会话、流式问答、停止生成与引用展示。前端完整会话不写 `localStorage`。

主要接口前缀为 `/ai/knowledge-base`、`/ai/knowledge-document`、`/ai/conversations` 和 `/ai/knowledge/answer`。旧 `/ai-chat`、`/ai/pdf`、`/ai/history` 接口已删除。
