# 开发与运行

## 校园知识库 Agent 本地配置

AI 会话历史以 MySQL 为事实源，Redis 工作记忆只保存由 `campus.ai.memory.recent-message-count` 和 `ttl` 限制的近期消息，不得保存完整会话。会话物理删除的 Redis 补偿迁移为 `V20260813_006__add_ai_memory_cleanup_job.sql`，应按脚本版本顺序执行，不修改已发布迁移。

浏览器知识库管理菜单由 `V20260813_008__add_ai_menu_permissions.sql` 增加，该脚本只新增菜单与权限，不自动绑定角色。前端验证命令为 `npm.cmd test -- --run src/views/ai/knowledge/index.spec.js src/utils/ai/status.spec.js` 与 `npm.cmd run build`。

约 100 万知识切片的检索 P95 与 DeepSeek 首 Token P95 必须在接近生产规格的 Redis Stack、网络和模型环境执行，不以单元测试结果代替；目标分别为 `< 1s` 与 `< 3s`，报告作为上线验收产物保存。

启动 Agent 能力前应配置以下环境变量，示例值均为占位符：

```text
DEEPSEEK_API_KEY=<your-deepseek-api-key>
DEEPSEEK_BASE_URL=https://api.deepseek.com/v1
DEEPSEEK_MODEL_NAME=deepseek-chat
OLLAMA_BASE_URL=http://localhost:11434
OLLAMA_EMBEDDING_MODEL=qwen3-embedding:4b
```

`DEEPSEEK_API_KEY` 为空时配置校验会阻止应用启动。其他检索、摄取和工作记忆参数位于 `campus.ai`，可通过对应环境变量覆盖。禁止将真实 Key、Token 或生产地址写入 YAML、测试和文档。

状态枚举及所有后端枚举对接字段统一为 `Integer`；前端使用经 `Number.isInteger` 校验的整数 number，不兼容数字字符串或枚举名称。

现有 `v0.1.0` 数据库应依次执行 `V20260813_003__create_ai_knowledge_agent_tables.sql`、`V20260813_004__add_ai_ingestion_job_generation.sql` 和 `V20260813_005__add_ai_ingestion_global_claim_index.sql`。它们分别创建 AI 事实表、增加任务重试代次和全局调度索引；均不修改 `sys_operate_log`，也不创建数据库外键。执行前应备份数据库。

摄取调度默认每 2 秒轮询一次，可通过 `campus.ai.ingestion.poll-interval` 覆盖。只有存在 `IngestionPipelinePort` 实现时才装配 Worker；每个实例使用独立 owner，长阶段必须调用租约续期服务，续期失败立即停止发布。

PDFBox 首次运行可能扫描系统字体并建立本地缓存；生产容器应使用可写且持久的字体缓存目录或在镜像构建阶段预热，避免首个 PDF 任务承担缓存初始化耗时。解析器测试命令为 `mvn -f campus/pom.xml "-Dtest=KnowledgeDocumentParserTest,KnowledgeChunkerTest" test`。

知识索引依赖 Redis Stack 的 RediSearch 模块，普通 Redis 不支持 `FT.CREATE/FT.SEARCH`。部署前应确认 Redis Stack 可用、Ollama 已拉取 `OLLAMA_EMBEDDING_MODEL`，并保证模型维度稳定；模型或维度变更会创建新的物理索引，不能复用旧向量索引。

知识库管理开发验证至少运行：

```text
mvn -f campus/pom.xml "-Dtest=KnowledgeBaseControllerTest,KnowledgeBaseApplicationServiceTest,AiRepositoryTenantIsolationTest,AiArchitectureTest" test
```

部门范围校验依赖 `sys_dept` 的学校根节点 ID 与当前 `tenantId` 一致；角色范围校验依赖角色已通过 `sys_identity_role` 绑定到当前租户身份。不要通过客户端参数或模型输出替代这两类后端校验。

## 项目定位

`smart-campus` 当前定位为智慧校园综合服务平台，后端 `campus` 和前端 `campus-web` 的开发、运行、测试和文档维护都以项目根目录为工作区。后续需求不再默认限定为新生迎新场景；涉及迎新能力时，应作为学生事务、宿舍生活、AI 咨询等校园服务模块的具体用例处理。

## 环境依赖

后端：

- JDK 17
- Maven
- MySQL
- Redis
- 可选：Ollama
- 可选：阿里云 OSS
- 可选：OpenAI 兼容模型服务，例如通义千问兼容接口

前端：

- Node.js，建议 18 或更高版本
- npm

## 后端启动

```bash
cd campus
mvn spring-boot:run
```

或者使用 IDE 运行：

```text
com.lcx.campus.CampusApplication
```

后端默认端口：

```text
8088
```

启动前需要准备：

1. 启动 MySQL，并导入 `sql/v0.1.0/baseline/campus.sql`。
2. 启动 Redis。
3. 基于 `campus/src/main/resources/application-template.yaml` 准备本地配置。
4. 配置数据库、Redis、AI、OSS 等必要参数。

不要把真实密钥、真实密码或生产地址提交到仓库。

## 数据库脚本

后端数据库脚本位于根目录 `sql/`，按版本拆分为：

- `sql/v0.0.0/baseline/campus.sql`：身份与宿舍重构前完整结构。
- `sql/v0.0.0/migrations/`：从 `v0.0.0` 演进到 `v0.1.0` 的正式增量脚本。
- `sql/v0.1.0/baseline/campus.sql`：当前最新完整数据库脚本，新环境初始化优先导入。

数据库脚本维护规范见 [数据库脚本版本管理规范](./database-script-versioning.md)。每次数据库结构、字典、菜单、权限或初始化数据发生正式变更时，都需要在 `migrations/` 放入本次实际执行的增量脚本；完整基线由项目负责人手动导出更新。

## 前端启动

```bash
cd campus-web
npm install
npm run dev
```

前端 Vite 配置默认端口为 `80`，并会尝试自动打开浏览器。如果端口被占用，可以修改 `campus-web/vite.config.js` 的 `server.port`，或临时使用其他方式启动。

开发环境代理：

```text
/dev-api -> http://localhost:8088
```

## 构建

后端：

```bash
cd campus
mvn package
```

前端：

```bash
cd campus-web
npm run build
```

前端本地预览构建产物：

```bash
cd campus-web
npm run preview
```

## 测试

后端：

```bash
cd campus
mvn test
```

前端已配置 Vitest 测试脚本。修改前端时应执行：

```bash
cd campus-web
npm test
npm run build
```

## 常见问题

### 前端 401 或跳回登录页

检查：

- Cookie 中是否有 token。
- 请求头是否携带 `Authorization`。
- 后端 token 是否过期。
- 后端 Redis 是否可用。
- 当前账号是否拥有对应菜单或按钮权限。

### 前端接口访问失败

检查：

- 后端是否运行在 `8088`。
- `VITE_APP_BASE_API` 是否为 `/dev-api`。
- `vite.config.js` 代理是否指向正确后端。
- 浏览器网络面板中请求路径是否被正确重写。

### 后端启动失败

检查：

- JDK 是否为 17。
- MySQL、Redis 是否可连接。
- `application.yml` 中引用的占位配置是否已提供。
- OSS 或 AI 配置是否为空但被启动流程实际使用。

### 文档或 README 显示乱码

当前仓库中部分历史文档在终端输出中出现编码异常。本次新增的 `docs/` 文档按 UTF-8 中文维护；后续如修复历史文档，需要确认编辑器编码为 UTF-8。

## 2026-05-24 数据库脚本补充

- 本轮新增增量脚本 `sql/v0.0.0/migrations/V20260524_001__multi_tenant_user_identity.sql`、`sql/v0.0.0/migrations/V20260524_002__dorm_resource_occupancy_assignment.sql` 和 `sql/v0.0.0/migrations/V20260524_003__dorm_rule_batch_staff_identity.sql`，用于在导入 `sql/v0.0.0/baseline/campus.sql` 后按文件名顺序执行并演进到 `v0.1.0`。
- 执行顺序必须先用户身份重构，再宿舍入住关系重构。
- 2026-05-29 已在 `V20260524_003__dorm_rule_batch_staff_identity.sql` 和 `sql/v0.1.0/baseline/campus.sql` 补齐公寓管理按钮权限初始化，包括楼栋、房间、床位的新增、修改、删除和查询权限。
- 当前不由 AI 维护完整基线脚本，最新版完整数据库由开发者从服务器手动导出并放入 `sql/v0.1.0/baseline/campus.sql`。

## 2026-05-30 调试与验证补充

- 修改后端写接口时，需要检查成功响应是否返回业务化 `message`，并运行 `ControllerMessageContractTest` 防止新增默认成功消息。
- 修改前端页面调用接口时，API 响应成功/失败提示应交给 `src/utils/request.js`，页面只保留本地校验、取消确认和下载导出等非统一响应场景的提示。
- 前端没有测试脚本时，至少运行 `npm run build`；后端至少运行相关单测，跨前后端协议修改后运行 `mvn test`。

## 2026-05-30 Result 调用规范补充

- 后端禁止新增 `Result.success(data)` 形式，带返回值必须写成 `Result.success("查询成功", data)` 或更具体的业务消息。
- `ControllerMessageContractTest` 会扫描 Controller，防止重新引入单参数据返回。
- `ResultMessageTest` 会校验 `Result` 不暴露 `success(Object data)` 重载。

## 2026-05-30 表单与后端校验补充

- 新增或修改前端必填表单项时，应同步检查后端 DTO/PO 校验注解与 Controller `@Validated` 分组，避免只在前端拦截。
- 新增教师场景中，`teacherId` 教师工号必须由前端提交，并由后端 `Teacher.addTeacher` 分组进行非空白校验。

## 2026-08-12 宿舍公寓管理验证补充

- `campus-web/src/utils/permission.js` 已删除，公寓管理和字典管理页面不再进行按钮级前端权限隐藏；接口权限仍由后端 `@PreAuthorize` 强制校验。
- 前端构建验证命令为 `cd campus-web && npm run build`。
- 端到端手工验收需要准备可登录的后端、MySQL 和 Redis：从空数据依次新增楼栋、房间和床位，确认楼栋聚合结构刷新后可作为自选规则和自动分配的宿舍范围来源；该步骤不使用模板配置中的连接信息代替真实运行环境。

## 2026-08-12 数据字典运行与验证

- 现有 `v0.1.0` 开发库按顺序执行 `sql/v0.1.0/migrations/V20260812_001__numeric_data_dictionary.sql`；脚本会校验存量数据可否安全转为 `0~255` 数值。
- 2026-08-12 通过 MySQL MCP 确认 `sys_dict_type`、`sys_dict_data` 均为 0 行；迁移脚本不处理旧字典内容，仅调整结构并直接初始化首批字典。
- 2026-08-12 开放 `campus` schema 的 `SCHEMA_DDL_PERMISSIONS` 后已通过 MySQL MCP 执行该脚本：16 条结构及字段类型变更全部成功，初始化 11 个字典类型和 41 个字典项。验收确认目标字段均为无符号数值类型，两个字典索引已建立，重复编码和非法字典项数均为 0。
- 后端修改后执行 `cd campus && mvn test`；前端修改后执行 `cd campus-web && npm test && npm run build`。
- 字典业务读取在 Redis 不可用时会回源 MySQL，但完整联调仍建议启动 Redis，以验证缓存清理和刷新流程。

## 2026-08-12 宿舍操作权限实施

- 执行 `sql/v0.1.0/migrations/V20260812_002__complete_dorm_operation_permissions.sql`，在“公寓管理”下幂等新增 `dorm:bed:self-config` 与 `dorm:bed:assign` 两个按钮权限。
- 脚本执行前必须确认 `perms = 'dorm:building:list'` 且 `menu_type = 'C'` 的父菜单唯一；脚本不创建角色、不写入角色权限关系。
- 学生自选床位接口不再配置菜单权限，但仍必须登录并通过后端学生身份、自选规则、入住关系和床位状态校验。
- 宿管角色由管理员在角色管理中创建，并按岗位职责绑定上述按钮权限。

## 2026-08-12 前端权限工具清理

- 删除未接通权限数据源的 `campus-web/src/utils/permission.js`，并移除字典管理、公寓管理页面中的 `checkPermi` 条件渲染。
- 前端操作按钮直接展示；需要授权的接口继续由后端 `@PreAuthorize` 强制校验。
- 使用源码契约测试防止重新引入 `checkPermi`、`checkRole` 或 `utils/permission` 引用。

## 2026-08-12 日志排序验证

- `OperateLogServiceImpl` 与 `LoginInfoServiceImpl` 的分页查询必须保持最新日志优先，并使用主键倒序作为同时间记录的稳定排序条件。
- 修改日志查询时运行 `LogListOrderingTest`，防止分页查询恢复为无序或旧日志优先。

## 2026-08-13 校园知识库 Agent 运行与验证

- 基础设施需要 MySQL、Redis Stack 和 Ollama；语言模型使用 DeepSeek API。至少配置 `DEEPSEEK_API_KEY`，其他模型、检索、摄取和记忆参数可通过 `application.yml` 中的环境变量覆盖。
- 数据库按文件名顺序执行 `sql/v0.1.0/migrations/V20260813_003` 至 `V20260813_008`；多实例共享同一 MySQL、Redis Stack 和对象存储。
- 生产环境必须让 Redis 提供 RediSearch 模块；普通 Redis 不能执行向量与 BM25 索引命令。
- 后端验证：`mvn -f campus/pom.xml test`、`mvn -f campus/pom.xml package -DskipTests`。
- 前端验证：进入 `campus-web` 后运行 `npm.cmd test -- --run`、`npm.cmd run build`。
- 上线前另行执行真实依赖集成与容量验收，覆盖跨租户/角色/部门隔离、百万块检索 P95、DeepSeek 断流、Ollama/Redis/MySQL 重启、摄取租约接管和 ACTIVE 索引无空窗切换。
