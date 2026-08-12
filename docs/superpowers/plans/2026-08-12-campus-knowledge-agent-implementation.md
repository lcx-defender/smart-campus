# 校园知识库 Agent 生产化重构 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 将现有 Spring AI 本地实现迁移为基于 LangChain4j 的生产级校园知识库 Agent，支持多实例、多租户、三级知识权限、浏览器管理和可追溯问答。

**Architecture:** 在 `campus` 内采用模块化单体，通过自有 Port 隔离模型、向量索引、文件存储和工作记忆。LangChain4j 负责 DeepSeek 与 Ollama 接入，应用层负责权限、检索、会话和确定性编排。MySQL 保存业务事实和完整会话，Redis Stack 保存知识索引和可重建工作记忆，原始文件使用现有对象存储。

**Tech Stack:** Java 17、Spring Boot 3.4.2、LangChain4j 1.18.0、DeepSeek API、Ollama Qwen Embedding、MySQL、Redis Stack、MyBatis-Plus、Testcontainers、Vue 3、Element Plus、Vitest。

## 全局约束

- 设计依据：`docs/superpowers/specs/2026-08-12-campus-knowledge-agent-design.md`。
- 遵守 `docs/development-standards.md`、`docs/java-coding-standards.md`、`docs/sql-standards.md`、`docs/database-script-versioning.md`。
- 所有业务状态使用 Java 枚举；枚举必须声明 `private final Integer code`，提供 `Integer getCode()` 和 `fromCode(Integer code)`。
- 凡与枚举对接的后端 Controller 入参、Command、Query、DTO、VO、PO 和事件字段必须使用 `Integer`，不得使用枚举、`String` 或基本类型 `int` 作为接口/跨层字段；领域边界显式执行 `Integer ↔ enum` 转换。
- MySQL、JSON、Redis 元数据和前端统一使用整数状态码；禁止 `ordinal()` 和字符串状态。前端 JavaScript 字段必须是通过 `Number.isInteger` 校验的 number，禁止数字字符串、枚举名称、小数和隐式转换。
- 所有查询包含 `tenant_id`；检索前由后端计算校级、角色、部门过滤条件，模型和客户端不能扩大权限。
- 删除会话时物理删除会话、消息、引用和 Redis 工作记忆；独立 `sys_operate_log` 不删除。
- 首期不开放业务工具；仅预留写操作一次性确认协议。
- 每个任务按红—绿—重构执行并独立提交，禁止真实密钥进入仓库。

## 目标目录

```text
campus/src/main/java/com/lcx/campus/ai/
├── api/                 # Controller、DTO
├── application/         # 管理、摄取、检索、问答、会话用例
├── domain/              # 枚举、模型、状态机、权限策略
├── infrastructure/      # llm、parser、persistence、redis、storage
└── port/                # 模型、索引、文件、记忆、工具端口
campus-web/src/api/ai/
campus-web/src/views/ai/knowledge/
campus-web/src/views/ai/chat/
sql/v0.1.0/migrations/
docs/versions/v0.1.0/
```

---

## Task 1: 依赖、配置与 Integer 状态枚举门禁

**Files:**

- Modify: `campus/pom.xml`
- Modify: `campus/src/main/resources/application.yml`
- Modify: `campus/src/main/resources/application-dev.yml`
- Create: `campus/src/main/java/com/lcx/campus/config/AiProperties.java`
- Create: `campus/src/main/java/com/lcx/campus/enums/IntegerCodeEnum.java`
- Create: `campus/src/main/java/com/lcx/campus/ai/domain/enums/*.java`
- Test: `campus/src/test/java/com/lcx/campus/ai/domain/enums/AiStatusEnumContractTest.java`
- Test: `campus/src/test/java/com/lcx/campus/ai/api/AiEnumFieldContractTest.java`
- Test: `campus/src/test/java/com/lcx/campus/config/AiPropertiesTest.java`

- [ ] **Step 1: 编写失败测试**：反射断言每个状态枚举的 `code`、Getter、`fromCode` 均为 `Integer`，状态码唯一；扫描 AI 模块所有与枚举对接的 Controller 入参、Command、Query、DTO、VO、PO 和事件字段，断言字段类型严格为 `Integer`；配置缺少 DeepSeek/Ollama 必填项时启动失败。

```java
Field code = type.getDeclaredField("code");
assertThat(code.getType()).isEqualTo(Integer.class);
assertThat(type.getMethod("getCode").getReturnType()).isEqualTo(Integer.class);
assertThat(type.getMethod("fromCode", Integer.class).getReturnType()).isEqualTo(type);
```

- [ ] **Step 2: 运行红灯**：`mvn -f campus/pom.xml "-Dtest=AiStatusEnumContractTest,AiEnumFieldContractTest,AiPropertiesTest" test`，预期因类型不存在失败。
- [ ] **Step 3: 固定 LangChain4j 1.18.0**：添加 `langchain4j`、`langchain4j-open-ai`、`langchain4j-ollama`，不引入实验性 agentic 模块。
- [ ] **Step 4: 实现 `AiProperties`**：包含 DeepSeek baseUrl/apiKey/model/timeout、Ollama baseUrl/embeddingModel、检索 TopK/阈值、摄取上限/租约/重试、记忆条数/TTL；配置仅使用环境变量占位符。
- [ ] **Step 5: 实现六个状态枚举**：严格采用设计文档的 `KnowledgeBaseStatus`、`KnowledgeDocumentStatus`、`KnowledgeIngestionStage`、`KnowledgeJobStatus`、`AiConversationStatus`、`AiMessageStatus` 数值。
- [ ] **Step 6: 运行绿灯并提交**：执行 Step 2 命令，预期 PASS；提交 `feat: 建立校园 Agent 配置与状态契约`。

---

## Task 2: MySQL 事实模型与迁移契约

**Files:**

- Create: `sql/v0.1.0/migrations/V20260812_003__create_ai_knowledge_agent_tables.sql`
- Modify: `sql/README.md`
- Test: `campus/src/test/java/com/lcx/campus/ai/infrastructure/persistence/AiSchemaMigrationTest.java`

- [ ] **Step 1: 编写 Testcontainers MySQL 失败测试**：执行版本迁移，断言所有 AI 表有 `tenant_id`，状态列是 `SMALLINT UNSIGNED`，会话子表级联删除，`sys_operate_log` 与会话无外键。
- [ ] **Step 2: 运行红灯**：`mvn -f campus/pom.xml "-Dtest=AiSchemaMigrationTest" test`，预期迁移缺失。
- [ ] **Step 3: 创建知识事实表**：`ai_knowledge_base`、范围角色/部门、`ai_knowledge_document`、版本、块、`ai_ingestion_job`。
- [ ] **Step 4: 创建会话与评估表**：`ai_conversation`、`ai_message`、引用、反馈、评估用例/运行/结果。
- [ ] **Step 5: 建立索引**：主查询以 `tenant_id` 为前导；任务索引覆盖状态/下次执行/租约；消息索引覆盖会话/时间；版本号建立租户内唯一约束。
- [ ] **Step 6: 验证删除语义**：插入会话子数据和独立审计，删除会话后断言子数据为 0、审计为 1。
- [ ] **Step 7: 运行绿灯与规范扫描**：运行测试；`rg -n "(varchar|enum).*status|status.*(varchar|enum)" sql/v0.1.0/migrations/V20260812_003__create_ai_knowledge_agent_tables.sql` 应无匹配；提交 `feat: 新增校园 Agent 数据库事实模型`。

---

## Task 3: 框架无关 Port 与租户持久化

**Files:**

- Create: `campus/src/main/java/com/lcx/campus/ai/port/{ChatModelPort,EmbeddingPort,KnowledgeIndexPort,KnowledgeFileStoragePort,WorkingMemoryPort,AgentToolPort}.java`
- Create: `campus/src/main/java/com/lcx/campus/ai/domain/model/*.java`
- Create: `campus/src/main/java/com/lcx/campus/ai/infrastructure/persistence/{po,mapper,repository}/*.java`
- Test: `campus/src/test/java/com/lcx/campus/ai/architecture/AiArchitectureTest.java`
- Test: `campus/src/test/java/com/lcx/campus/ai/infrastructure/persistence/AiRepositoryTenantIsolationTest.java`

- [ ] **Step 1: 编写失败测试**：ArchUnit 禁止 domain/application/port 依赖 LangChain4j、Spring AI、MyBatis、Redis；两个租户同名数据不能互见。
- [ ] **Step 2: 运行红灯**：`mvn -f campus/pom.xml "-Dtest=AiArchitectureTest,AiRepositoryTenantIsolationTest" test`。
- [ ] **Step 3: 定义 Port**：`KnowledgeIndexPort.search` 只接受包含租户、允许角色/部门和授权知识库的 `AuthorizedSearchRequest`，不提供无过滤重载。
- [ ] **Step 4: 实现 PO/Mapper/Repository**：所有与枚举对接的 PO 字段严格为 `Integer`，Repository 边界调用 `fromCode(Integer)`；所有 ID 查询显式附带租户条件。
- [ ] **Step 5: 运行绿灯**：运行 Step 2；扫描 `rg -n "dev\.langchain4j|org\.springframework\.ai" campus/src/main/java/com/lcx/campus/ai/{domain,application,port}` 应无匹配；提交 `feat: 建立 Agent 领域端口与租户持久化`。

---

## Task 4: 知识库管理与三级可见范围

**Files:**

- Create: `campus/src/main/java/com/lcx/campus/ai/api/KnowledgeBaseController.java`
- Create: `campus/src/main/java/com/lcx/campus/ai/api/dto/knowledge/*.java`
- Create: `campus/src/main/java/com/lcx/campus/ai/application/KnowledgeBaseApplicationService.java`
- Create: `campus/src/main/java/com/lcx/campus/ai/domain/service/KnowledgeAccessPolicy.java`
- Test: `campus/src/test/java/com/lcx/campus/ai/{api,application}/KnowledgeBase*Test.java`

- [ ] **Step 1: 编写失败测试**：管理员 CRUD；普通用户 403；跨租户 ID 不存在；DTO/VO 状态字段反射类型为 `Integer`；字符串、小数状态返回 400，整数状态正常；角色/部门必须属于当前租户。
- [ ] **Step 2: 运行红灯**：`mvn -f campus/pom.xml "-Dtest=KnowledgeBaseControllerTest,KnowledgeBaseApplicationServiceTest" test`。
- [ ] **Step 3: 实现 API**：`/ai/knowledge-base` 下分页、详情、新增、修改、状态修改、删除；权限为 `ai:knowledge:list/query/add/edit/remove`。
- [ ] **Step 4: 实现范围策略**：仅从 `SecurityUtils` 和后端角色/部门服务构造不可变授权范围，接口不接受“当前用户角色/部门”。
- [ ] **Step 5: 运行绿灯并提交**：运行 Step 2，提交 `feat: 实现知识库管理与三级可见范围`。

---

## Task 5: 文档上传、版本和对象存储

**Files:**

- Create: `campus/src/main/java/com/lcx/campus/ai/api/KnowledgeDocumentController.java`
- Create: `campus/src/main/java/com/lcx/campus/ai/api/dto/document/*.java`
- Create: `campus/src/main/java/com/lcx/campus/ai/application/KnowledgeDocumentApplicationService.java`
- Create: `campus/src/main/java/com/lcx/campus/ai/infrastructure/storage/ExistingStorageKnowledgeFileAdapter.java`
- Test: `campus/src/test/java/com/lcx/campus/ai/{api,application}/KnowledgeDocument*Test.java`

- [ ] **Step 1: 编写失败测试**：仅接受 PDF/DOCX/TXT/MD；扩展名与 MIME 双检；50MB 上限；上传产生 `UPLOADED(0)` 和 `PENDING(0)`；更新生成新版本且旧版本在新版本发布前保持 ACTIVE。
- [ ] **Step 2: 运行红灯**：`mvn -f campus/pom.xml "-Dtest=KnowledgeDocumentControllerTest,KnowledgeDocumentApplicationServiceTest" test`。
- [ ] **Step 3: 实现管理接口**：分页、上传、更新内容、启停、删除、重试、解析/索引状态；所有枚举对接字段在请求 DTO 和响应 VO 中均声明为 `Integer`，上传立即返回文档、版本和整数状态。
- [ ] **Step 4: 接入对象存储**：Key 包含 tenant/kb/document/version；数据库只存 Key、哈希、大小、MIME、原名；数据库失败补偿删除对象。
- [ ] **Step 5: 实现状态机**：禁用立即从检索排除；删除先置 `DELETING(8)`，清理对象和索引后物理删除。
- [ ] **Step 6: 运行绿灯并提交**：运行 Step 2，提交 `feat: 实现知识文档上传与版本状态机`。

---

## Task 6: 多实例摄取任务与故障恢复

**Files:**

- Create: `campus/src/main/java/com/lcx/campus/ai/application/ingestion/{IngestionJobService,IngestionJobWorker,IngestionJobScheduler}.java`
- Create: `campus/src/main/java/com/lcx/campus/ai/domain/service/IngestionStateMachine.java`
- Test: `campus/src/test/java/com/lcx/campus/ai/application/ingestion/{IngestionJobWorkerTest,IngestionJobLeaseIntegrationTest}.java`

- [ ] **Step 1: 编写失败测试**：两个实例只能有一个领取任务；租约过期可接管；指数退避；超过上限 `DEAD_LETTER(4)`；重试创建新任务。
- [ ] **Step 2: 运行红灯**：`mvn -f campus/pom.xml "-Dtest=IngestionJobWorkerTest,IngestionJobLeaseIntegrationTest" test`。
- [ ] **Step 3: 原子领取**：使用 `FOR UPDATE SKIP LOCKED` 或条件更新写入 `RUNNING(1)`、owner、lease；外部调用不得位于数据库长事务。
- [ ] **Step 4: 阶段幂等**：按解析、切块、Embedding、校验、发布、清理推进；幂等键为 tenant/document/version/contentHash；长阶段续租，失租停止发布。
- [ ] **Step 5: 错误分类**：超时/限流可重试；损坏/不支持不可重试；扫描 PDF 转 `OCR_REQUIRED(6)`。
- [ ] **Step 6: 运行绿灯并提交**：运行 Step 2，提交 `feat: 实现可恢复的知识摄取任务`。

---

## Task 7: 解析与结构化切块

**Files:**

- Create: `campus/src/main/java/com/lcx/campus/ai/port/KnowledgeDocumentParser.java`
- Create: `campus/src/main/java/com/lcx/campus/ai/infrastructure/parser/{Pdf,Docx,PlainText,Markdown}KnowledgeDocumentParser.java`
- Create: `campus/src/main/java/com/lcx/campus/ai/application/ingestion/KnowledgeChunker.java`
- Test: `campus/src/test/java/com/lcx/campus/ai/infrastructure/parser/KnowledgeDocumentParserTest.java`
- Test: `campus/src/test/java/com/lcx/campus/ai/application/ingestion/KnowledgeChunkerTest.java`
- Test data: `campus/src/test/resources/ai/documents/*`

- [ ] **Step 1: 编写失败测试**：PDF 保留页码，DOCX/Markdown 保留标题路径，TXT 保留行区间；优先标题/段落切分；超长段落滑窗；扫描 PDF 被识别。
- [ ] **Step 2: 运行红灯**：`mvn -f campus/pom.xml "-Dtest=KnowledgeDocumentParserTest,KnowledgeChunkerTest" test`。
- [ ] **Step 3: 实现解析器**：PDFBox 按页，POI 按 Heading，Markdown 按标题，TXT 只接受可靠 UTF-8；规范化文本但保留条款编号。
- [ ] **Step 4: 确定性切块**：chunkId 使用 tenant/document/version/ordinal/normalizedText 的 SHA-256，保留页码、标题路径、字符区间。
- [ ] **Step 5: 运行绿灯并提交**：重复输入应得到相同 chunkId；提交 `feat: 实现知识文档解析与结构化切块`。

---

## Task 8: Ollama 与 Redis Stack 蓝绿索引

**Files:**

- Create: `campus/src/main/java/com/lcx/campus/config/AiModelConfig.java`
- Create: `campus/src/main/java/com/lcx/campus/ai/infrastructure/llm/OllamaEmbeddingAdapter.java`
- Create: `campus/src/main/java/com/lcx/campus/ai/infrastructure/redis/{RedisStackKnowledgeIndex,RedisStackCommandExecutor}.java`
- Create: `campus/src/main/java/com/lcx/campus/ai/application/ingestion/KnowledgeIndexingService.java`
- Test: `campus/src/test/java/com/lcx/campus/ai/infrastructure/{llm/OllamaEmbeddingAdapterTest,redis/RedisStackKnowledgeIndexIntegrationTest}.java`

- [ ] **Step 1: 编写失败测试**：Mock Ollama 批量请求/维度/超时；Redis Stack Testcontainer 验证新索引校验前旧版本可用，切换后新版本可见，旧版本异步清理。
- [ ] **Step 2: 运行红灯**：`mvn -f campus/pom.xml "-Dtest=OllamaEmbeddingAdapterTest,RedisStackKnowledgeIndexIntegrationTest" test`。
- [ ] **Step 3: LangChain4j 接入 Ollama**：用 `OllamaEmbeddingModel`，Adapter 转自有向量类型；模型或维度变化必须新建物理命名空间。
- [ ] **Step 4: 建 Redis Schema**：使用 Spring Data Redis 原始 `FT.CREATE/FT.SEARCH`；字段含租户、KB、文档、版本、数值状态、角色、部门、正文、向量、定位信息；Key/Alias 含租户和物理版本。
- [ ] **Step 5: 蓝绿发布**：stage → 块数/元数据/抽样检索校验 → alias/ACTIVE 指针切换 → 清理；任一失败不影响旧 ACTIVE。
- [ ] **Step 6: 运行绿灯并提交**：运行 Step 2，提交 `feat: 接入 Ollama 与 Redis Stack 知识索引`。

---

## Task 9: 强制授权混合检索与证据门槛

**Files:**

- Create: `campus/src/main/java/com/lcx/campus/ai/application/retrieval/{AuthorizedRetrievalService,HybridRetrievalService}.java`
- Create: `campus/src/main/java/com/lcx/campus/ai/domain/service/{ReciprocalRankFusion,EvidenceGate}.java`
- Test: `campus/src/test/java/com/lcx/campus/ai/{application/retrieval,domain/service}/*Test.java`

- [ ] **Step 1: 编写失败测试**：校级、教师、学生、宿管部门、其他租户数据隔离；Prompt 注入不改变过滤；固定排名的 RRF 结果确定；低分拒答。
- [ ] **Step 2: 运行红灯**：`mvn -f campus/pom.xml "-Dtest=AuthorizedRetrievalServiceTest,ReciprocalRankFusionTest,EvidenceGateTest" test`。
- [ ] **Step 3: 强制过滤**：当前身份 → 后端授权范围 → 不可变搜索请求 → Redis；查询同时约束 tenant、ACTIVE 版本和三级范围。
- [ ] **Step 4: 混合排序**：向量与 BM25 各取 TopK，按 chunkId 去重，以 `1/(60+rank)` 做 RRF，再做文档多样性限制。
- [ ] **Step 5: 证据与引用**：无命中、低分或无法消解冲突时返回 `INSUFFICIENT_EVIDENCE`；命中保留文档、版本、页码/章节和 chunkId。
- [ ] **Step 6: 运行绿灯并提交**：运行 Step 2，提交 `feat: 实现授权混合检索与证据门槛`。

---

## Task 10: 会话历史、工作记忆与物理删除

**Files:**

- Create: `campus/src/main/java/com/lcx/campus/ai/api/AiConversationController.java`
- Create: `campus/src/main/java/com/lcx/campus/ai/application/{ConversationApplicationService,ConversationContextService}.java`
- Create: `campus/src/main/java/com/lcx/campus/ai/infrastructure/redis/RedisWorkingMemoryAdapter.java`
- Test: `campus/src/test/java/com/lcx/campus/ai/application/{ConversationApplicationServiceTest,ConversationDeletionIntegrationTest}.java`
- Test: `campus/src/test/java/com/lcx/campus/ai/infrastructure/redis/RedisWorkingMemoryAdapterTest.java`

- [ ] **Step 1: 编写失败测试**：只访问本人同租户会话；MySQL 保存完整历史，Redis 仅最近 N 条/摘要；Redis 丢失可重建；删除后会话子数据和 Redis 消失、审计保留。
- [ ] **Step 2: 运行红灯**：`mvn -f campus/pom.xml "-Dtest=ConversationApplicationServiceTest,ConversationDeletionIntegrationTest,RedisWorkingMemoryAdapterTest" test`。
- [ ] **Step 3: 实现会话 API**：创建、分页、重命名、消息分页、删除；条件恒含 tenant+user+conversation；状态使用数值枚举。
- [ ] **Step 4: 实现工作记忆**：Key 为 `ai:memory:{tenantId}:{userId}:{conversationId}`，带 TTL；Redis 错误从 MySQL 重建，不把 Redis 当事实源。
- [ ] **Step 5: 实现删除**：MySQL 事务物理删除后删 Redis；Redis 失败进入清理任务且接口不再可读；审计不复制消息正文。
- [ ] **Step 6: 运行绿灯并提交**：运行 Step 2，提交 `feat: 实现隔离会话历史与可重建记忆`。

---

## Task 11: DeepSeek 流式问答与确认协议

**Files:**

- Create: `campus/src/main/java/com/lcx/campus/ai/infrastructure/llm/DeepSeekChatModelAdapter.java`
- Create: `campus/src/main/java/com/lcx/campus/ai/application/KnowledgeAnswerApplicationService.java`
- Create: `campus/src/main/java/com/lcx/campus/ai/application/prompt/KnowledgeAnswerPromptFactory.java`
- Create: `campus/src/main/java/com/lcx/campus/ai/api/KnowledgeAnswerController.java`
- Create: `campus/src/main/java/com/lcx/campus/ai/domain/model/ToolConfirmationRequest.java`
- Test: `campus/src/test/java/com/lcx/campus/ai/{infrastructure/llm,application,api}/*Answer*Test.java`

- [ ] **Step 1: 编写失败测试**：正常流、429、超时、断流、取消、低证据和注入；事件顺序为 started → delta → citation → completed/failed；消息数值状态落库。
- [ ] **Step 2: 运行红灯**：`mvn -f campus/pom.xml "-Dtest=DeepSeekChatModelAdapterTest,KnowledgeAnswerApplicationServiceTest,KnowledgeAnswerControllerTest" test`。
- [ ] **Step 3: LangChain4j 接入 DeepSeek**：用 `OpenAiStreamingChatModel` 配置 baseUrl/key/model/timeout，Adapter 只暴露自有 Port，日志脱敏。
- [ ] **Step 4: 固定编排**：鉴权 → PENDING 消息 → 上下文 → 授权检索 → 证据门槛 → Prompt → 流式生成 → 保存答案/引用 → 工作记忆；低证据不调用模型。
- [ ] **Step 5: SSE 合约**：`POST /ai/conversation/{id}/answer` 返回 `text/event-stream`；所有枚举对接的事件载荷字段在后端声明为 `Integer`，JSON 输出整数；引用不泄漏未授权元数据。
- [ ] **Step 6: 预留写确认**：确认记录含用户、租户、工具、参数哈希、影响、过期时间且一次性消费；首期工具注册表为空，模型输出无法触发写操作。
- [ ] **Step 7: 运行绿灯并提交**：运行 Step 2，提交 `feat: 实现 DeepSeek 流式知识问答`。

---

## Task 12: 浏览器知识库管理

**Files:**

- Create: `campus-web/src/api/ai/knowledge.js`
- Create: `campus-web/src/views/ai/knowledge/index.vue`
- Create: `campus-web/src/views/ai/knowledge/components/*.vue`
- Create: `campus-web/src/utils/ai/status.js`
- Test: `campus-web/src/views/ai/knowledge/index.spec.js`
- Test: `campus-web/src/utils/ai/status.spec.js`
- Create: `sql/v0.1.0/migrations/V20260812_004__add_ai_menu_permissions.sql`

- [ ] **Step 1: 编写失败测试**：整数 `status: 4` 正确显示；`"4"`、`"ACTIVE"`、`4.5`、`null` 均报协议错误；API 请求参数、表单模型和 SSE 状态均保持整数 number；管理员可管理 KB、范围和文档并看阶段/错误；无权限按钮隐藏。
- [ ] **Step 2: 运行红灯**：在 `campus-web` 运行 `npm.cmd test -- --run src/views/ai/knowledge/index.spec.js src/utils/ai/status.spec.js`。
- [ ] **Step 3: 状态映射**：前端以冻结数值 Map 映射设计文档全部状态，统一通过 `assertIntegerEnumCode(value, fieldName)` 使用 `Number.isInteger` 校验；请求和响应不执行字符串转数字的隐式兼容。
- [ ] **Step 4: 管理页面**：知识库列表/表单、三级范围编辑、文档表、上传/更新/启停/删除、版本/阶段/块数/模型/错误详情；有界轮询并在页面隐藏时停止。
- [ ] **Step 5: 菜单权限**：幂等增加 AI 助手、知识库管理、知识问答和 `ai:knowledge:*` 权限，不覆盖现有授权。
- [ ] **Step 6: 运行绿灯**：运行 Step 2 与 `npm.cmd run build`；提交 `feat: 新增知识库浏览器管理能力`。

---

## Task 13: 浏览器多会话问答

**Files:**

- Create: `campus-web/src/api/ai/{conversation,answer}.js`
- Create: `campus-web/src/utils/ai/sse.js`
- Create: `campus-web/src/views/ai/chat/index.vue`
- Create: `campus-web/src/views/ai/chat/components/*.vue`
- Test: `campus-web/src/utils/ai/sse.spec.js`
- Test: `campus-web/src/views/ai/chat/index.spec.js`

- [ ] **Step 1: 编写失败测试**：中文断片、多事件同包、异常和取消；增量答案、引用、拒答；删除确认后立即清空。
- [ ] **Step 2: 运行红灯**：在 `campus-web` 运行 `npm.cmd test -- --run src/utils/ai/sse.spec.js src/views/ai/chat/index.spec.js`。
- [ ] **Step 3: POST SSE 客户端**：`fetch` + `ReadableStream` + `AbortController`；不自动重复提交可能已生成的请求。
- [ ] **Step 4: 问答页面**：新建/重命名/删除会话，流式消息、停止/重试、引用定位；完整消息不进 localStorage。
- [ ] **Step 5: 删除文案**：明确“会话历史立即永久删除，操作审计仍保留”。
- [ ] **Step 6: 运行绿灯**：运行 Step 2 与 `npm.cmd run build`；提交 `feat: 新增多会话知识问答界面`。

---

## Task 14: 评估、观测、限流与故障演练

**Files:**

- Create: `campus/src/main/java/com/lcx/campus/ai/application/evaluation/KnowledgeEvaluationService.java`
- Create: `campus/src/main/java/com/lcx/campus/ai/infrastructure/{observability/AiMetrics,guard/AiRateLimiter}.java`
- Test: `campus/src/test/java/com/lcx/campus/ai/{evaluation,resilience,security,performance}/*.java`

- [ ] **Step 1: 编写失败测试**：有/无答案、冲突、跨角色/部门/租户、注入、过期版本；DeepSeek 429/超时、Ollama 故障、Redis 重启、Worker 崩溃、断流。
- [ ] **Step 2: 运行红灯**：`mvn -f campus/pom.xml "-Dtest=KnowledgeEvaluationIntegrationTest,AiFailureModeIntegrationTest,KnowledgeAgentSecurityTest" test`。
- [ ] **Step 3: 离线评估**：保存 Recall@K、MRR、引用准确率、拒答准确率、答案支持率和耗时，使用与线上一致的授权链。
- [ ] **Step 4: 指标追踪**：摄取、Ollama、Redis P95、DeepSeek 首 Token/Token/错误、拒答、越权过滤、删除清理；Trace 串联 request/conversation/message/job，正文脱敏。
- [ ] **Step 5: 限流降级**：按 tenant+user 限问答，按租户限摄取；Ollama 故障不影响已索引问答；Redis 全不可用时明确失败，不做未授权降级搜索。
- [ ] **Step 6: 性能基线**：约 100 万模拟块验证检索 P95 < 1s；可控 DeepSeek Mock 验证服务编排不破坏首 Token P95 < 3s，报告作为构建产物。
- [ ] **Step 7: 运行绿灯并提交**：运行 Step 2，提交 `feat: 强化 Agent 评估观测与生产韧性`。

---

## Task 15: 切换旧实现与同步文档

**Files:**

- Delete: `campus/src/main/java/com/lcx/campus/config/ChatAiConfig.java`
- Delete: `campus/src/main/java/com/lcx/campus/repository/InMemoryChatHistoryRepository.java`
- Delete: `campus/src/main/java/com/lcx/campus/repository/LocalPdfFileRepository.java`
- Delete: `campus/src/main/java/com/lcx/campus/controller/{ChatController,ChatHistoryController,CustomerServiceController}.java`
- Modify: `campus/pom.xml`
- Create: `docs/versions/v0.1.0/knowledge-agent.md`
- Modify: `docs/versions/v0.1.0/{backend,frontend,api-collaboration,development,README}.md`
- Modify: `docs/README.md`
- Test: `campus/src/test/java/com/lcx/campus/ai/migration/LegacyAiRemovalTest.java`

- [ ] **Step 1: 编写失败测试**：生产源码/classpath 不含 Spring AI、内存记忆、SimpleVectorStore、三个本地 JSON 名称；新 Adapter Bean 可启动。
- [ ] **Step 2: 运行红灯**：`mvn -f campus/pom.xml "-Dtest=LegacyAiRemovalTest" test`。
- [ ] **Step 3: 切换**：确认前端只调用新 `/ai/**` 后删除旧 Controller/Repository/Config 和 Spring AI 依赖，保留新解析器需要的 PDFBox/POI。
- [ ] **Step 4: 同步中文文档**：说明架构、配置、全部状态数值表、权限、索引重建、任务恢复、会话删除/审计保留、SSE、监控和故障处理。
- [ ] **Step 5: 完整后端验证**：`mvn -f campus/pom.xml test`；`mvn -f campus/pom.xml package -DskipTests`；旧实现 `rg` 扫描无匹配。
- [ ] **Step 6: 完整前端验证**：在 `campus-web` 运行 `npm.cmd test -- --run` 和 `npm.cmd run build`。
- [ ] **Step 7: 最终枚举门禁**：运行 `AiStatusEnumContractTest` 和 `AiEnumFieldContractTest`；`rg -n "private final (int|String) code|\.ordinal\(\)" campus/src/main/java/com/lcx/campus/ai campus/src/main/java/com/lcx/campus/enums` 无违规匹配；前端测试证明数字字符串、枚举名称和小数均被拒绝。
- [ ] **Step 8: 安全验收**：运行 Schema、越权、会话删除和 Redis 蓝绿集成测试，确认跨租户/角色/部门不可见、会话物理删除、审计保留、切换无空窗。
- [ ] **Step 9: 提交**：`refactor: 完成校园知识库 Agent 生产化切换`。

## 最终验收清单

- [ ] Spring AI 本地内存、JSON 会话和 `SimpleVectorStore` 已移除。
- [ ] DeepSeek/Ollama 仅通过自有 Port 接入，Redis Stack 支持向量 + BM25 和蓝绿发布。
- [ ] MySQL 保存完整历史，Redis 工作记忆可重建；会话物理删除且审计保留。
- [ ] 三级权限由后端强制过滤，模型和客户端不能扩大范围。
- [ ] 所有状态枚举 `code` 均为 `Integer`；后端所有枚举对接字段均为 `Integer`；前端均为经 `Number.isInteger` 校验的整数 number，全链路不接受字符串或小数状态码。
- [ ] 四种文档可摄取，扫描 PDF 进入 `OCR_REQUIRED(6)`。
- [ ] 浏览器端知识管理、多会话流式问答和引用定位可用。
- [ ] 质量、安全、故障、后端、前端和构建验证全部通过。
