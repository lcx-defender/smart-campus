# 后端说明：campus

## 校园知识库 Agent 重构基线

- 使用 LangChain4j `1.18.1` 的核心、OpenAI-compatible 与 Ollama 模块；旧 Spring AI、本地会话 JSON 和本地向量实现已经移除。
- 新增 `campus.ai` 类型安全配置。DeepSeek API Key 必须通过 `DEEPSEEK_API_KEY` 环境变量提供，仓库不保存真实密钥。
- 新增知识库、文档摄取、任务、会话和消息状态枚举。所有枚举显式使用 `Integer code`，非法 code 通过 `fromCode(Integer)` 拒绝。
- 与枚举对接的 Controller 入参、Command、Query、DTO、VO、PO 和事件字段统一使用 `Integer`，领域边界显式转换为枚举。
- 新增 `V20260813_003__create_ai_knowledge_agent_tables.sql`，包含知识、摄取、会话、引用、反馈和评估共 14 张事实表。AI 表不使用数据库外键，会话删除由应用服务事务显式完成，独立操作审计不受影响。
- 新增 `/ai/knowledge-base` 知识库管理接口。应用层通过 Port 获取当前登录用户的 `tenantId/userId/identityId`，客户端不能提交授权身份上下文。
- 知识库可见范围支持全校、角色和部门三级。角色归属通过 `sys_identity_role.tenant_id` 校验；部门归属沿 `sys_dept.parent_id` 追溯至当前学校根节点；主记录和范围关系在同一事务内写入。
- 知识文档支持 PDF、DOCX、TXT、Markdown，扩展名、MIME 与 PDF/DOCX 文件签名联合校验，单文件上限 50MB。对象存储 Key 由后端按租户/知识库/文档/版本生成，数据库只记录 Key、SHA-256 和文件元数据。
- 文档上传立即创建整数状态的文档版本和持久化摄取任务；更新内容创建新版本，不提前替换已发布版本。`V20260813_004__add_ai_ingestion_job_generation.sql` 支持失败任务按代次重试。
- 摄取 Worker 使用候选查询加条件更新原子领取任务，写入实例 owner 与租约；解析和模型调用不占用数据库长事务。租约过期可由其他实例接管，失败按指数退避，达到上限转 `DEAD_LETTER(4)`。
- 文档解析使用 PDFBox 与 POI：PDF 按页保留页码，DOCX/Markdown 保留标题路径，TXT 仅接受严格 UTF-8 并保留字符偏移。无可提取文本的 PDF 标记为 `OCR_REQUIRED(6)`。
- 切块优先保留解析段落边界，超长段落使用固定重叠窗口；`chunkId` 由租户、文档、版本、序号和规范化正文生成 SHA-256，相同输入可重复得到同一结果。
- Embedding 已通过 LangChain4j `OllamaEmbeddingModel` 接入本地千问向量模型，批量结果会校验数量与维度。Redis Stack 使用原生 `FT.CREATE` 构建 HASH + BM25 + HNSW 索引，物理索引名包含租户、知识库、文档、版本和向量维度。
- 索引发布遵循 stage、块数校验、ACTIVE 指针切换；校验失败不切换旧 ACTIVE。索引字段包含租户、知识库、文档、版本、整数状态、角色、部门、正文、向量和页码/章节定位。
- 检索请求只能由后端当前身份构造，Redis 查询强制包含 `tenant + knowledgeBase + ACTIVE + (schoolWide OR role OR department)`；用户问题与 Prompt 不参与授权条件生成。
- 向量与 BM25 结果按 chunkId 使用 RRF 融合，并限制单文档占比；无结果或低于证据门槛时返回空证据，由 Agent 层输出 `INSUFFICIENT_EVIDENCE`，不允许模型编造答案。
- 完整会话历史保存在 MySQL，所有读写条件强制包含当前 `tenant_id + user_id`；Redis 只缓存最近 N 条工作记忆并设置 TTL，缓存缺失或故障时从 MySQL 重建。
- 用户删除会话时，消息、引用、反馈和会话在同一 MySQL 事务中物理删除，独立操作审计不删除且不复制消息正文；Redis 清理失败会写入 `ai_memory_cleanup_job` 由多实例 Worker 重试。
- DeepSeek 通过 LangChain4j `OpenAiStreamingChatModel` 和自有 `ChatModelPort` 接入，固定执行会话归属校验、授权检索、证据门槛、流式生成、引用持久化和工作记忆刷新；证据不足时不调用模型。
- 首期写工具注册表为空。未来每次写工具调用都必须消费一条绑定租户、用户、工具名和参数哈希且未过期的 `ai_tool_confirmation`，条件更新保证只能消费一次。
- 问答按 `tenantId + userId` 使用 Redis 固定窗口限流，Redis 全不可用时请求失败，不绕过授权检索降级到模型常识；Micrometer 记录拒答、模型错误、越权过滤和记忆清理重试，不记录聊天正文。

## 项目定位

`campus` 是智慧校园综合服务平台的后端服务，负责提供认证授权、系统管理、校园业务、宿舍资源、请假审批、日志审计、文件上传和 AI 服务等通用能力。迎新相关能力作为校园业务的一部分沉淀在学生管理、宿舍分配和 AI 咨询等模块中，后续新增能力应优先复用账号、身份、权限、租户、审计和文件服务等基础能力。

## 技术栈

- Java 17
- Spring Boot 3.4.2
- Spring Security
- JWT：`io.jsonwebtoken:jjwt`
- Redis：`spring-boot-starter-data-redis`
- MyBatis-Plus + MyBatis XML Mapper
- MySQL + Druid
- LangChain4j：DeepSeek OpenAI-compatible 流式模型与 Ollama Embedding
- PDFBox + Apache POI：PDF、DOCX 文档解析
- x-file-storage + Aliyun OSS
- Lombok、Hutool、Fastjson2、EasyExcel

## 入口与基础配置

- 应用入口：`campus/src/main/java/com/lcx/campus/CampusApplication.java`
- 主配置：`campus/src/main/resources/application.yml`
- 配置模板：`campus/src/main/resources/application-template.yaml`
- Mapper XML：`campus/src/main/resources/mapper/`
- SQL 脚本：根目录 `sql/`，其中 `sql/v0.1.0/baseline/campus.sql` 是当前最新完整开发库脚本，`sql/v0.0.0/baseline/campus.sql` 是身份与宿舍重构前完整结构，`sql/v0.0.0/migrations/` 保存从 `v0.0.0` 演进到 `v0.1.0` 的正式增量脚本。

后端编码规范见 `docs/java-coding-standards.md`；数据库表结构、索引、SQL、MyBatis XML 和迁移脚本规范见 `docs/sql-standards.md`。

`CampusApplication` 启用了：

- `@SpringBootApplication`
- `@MapperScan("com.lcx.campus.mapper")`
- `@EnableFileStorage`

默认服务端口为 `8088`。主配置启用 `dev` profile，并从 `campus.*`、`aliyun-openai.*`、`aliyun-oss.*` 等配置项读取数据库、Redis、AI 和 OSS 参数。

## 主要目录职责

| 路径 | 职责 |
| --- | --- |
| `annotation/` | 自定义注解，例如操作日志注解。 |
| `aspect/` | AOP 切面，例如操作日志切面。 |
| `config/` | Security、MyBatis、文件上传、线程池、AI 等配置。 |
| `constant/` | 业务常量、Redis key、HTTP 状态等。 |
| `controller/` | REST 接口层。 |
| `domain/dto/` | 请求入参对象。 |
| `domain/po/` | 数据库持久化对象。 |
| `domain/query/` | 分页和查询对象。 |
| `domain/vo/` | 响应视图对象。 |
| `enums/` | 用户、性别、菜单、部门、审批、业务操作等枚举。 |
| `exception/` | 业务异常和文件异常。 |
| `filter/` | JWT 认证过滤器等。 |
| `handler/` | 全局异常、安全未登录、无权限、退出成功处理。 |
| `mapper/` | MyBatis-Plus Mapper 接口。 |
| `repository/` | 文件、聊天历史等存储抽象与实现。 |
| `service/` | 业务接口。 |
| `service/impl/` | 业务实现。 |
| `utils/` | 安全、Servlet、文件上传、异步、IP、字符串等工具。 |

## 接口分组

| Controller | 路径前缀 | 说明 |
| --- | --- | --- |
| `CaptchaController` | `/captchaImage` | 验证码。 |
| `LoginController` | 无统一类前缀 | 用户名登录、学号登录、动态路由。 |
| `UserController` | `/user` | 用户增删改查、个人信息、密码、角色绑定、启停。 |
| `RoleController` | `/role` | 角色、角色菜单、角色用户。 |
| `MenuController` | `/menu` | 菜单树、菜单增删改查。 |
| `DeptController` | `/dept` | 部门树和部门管理。 |
| `DictTypeController` | `/dict-type` | 字典类型。 |
| `DictDataController` | `/dict-data` | 字典数据。 |
| `StudentController` | `/student` | 学生分页、新增、批量导入、导出、编辑。 |
| `TeacherController` | `/teacher` | 教师分页、新增、编辑、教师信息。 |
| `LeaveInfoController` | `/leaveInfo` | 请假新增、修改、取消、审批、驳回、查询。 |
| `DormBuildingController` | `/dorm/building` | 宿舍楼栋管理和统计。 |
| `DormRoomController` | `/dorm/room` | 宿舍房间管理。 |
| `DormBedController` | `/dorm/bed` | 床位管理、自选、分配、退宿、调宿、记录。 |
| `FileUploadController` | `/upload` | 图片、附件图、头像上传。 |
| `LoginInfoController` | `/login-info` | 登录日志分页、删除、清空。 |
| `OperateLogController` | `/operate-log` | 操作日志分页、删除、清空。 |
| `UserOnlineController` | `/user-online` | 在线用户查询、强制下线。 |
| `KnowledgeBaseController` | `/ai/knowledge-base` | 知识库及三级可见范围管理。 |
| `KnowledgeDocumentController` | `/ai/knowledge-document` | 文档上传、更新、状态和任务管理。 |
| `AiConversationController` | `/ai/conversations` | 当前用户的多会话与消息历史。 |
| `KnowledgeAnswerController` | `/ai/knowledge/answer` | 授权检索与 SSE 流式问答。 |

## 宿舍床位模块

宿舍模块由 `DormBuilding`、`DormRoom`、`DormBed`、`DormBedAssignmentRecord` 组成，核心能力包括：

- 楼栋管理：分页、详情、新增、修改、删除、入住统计。
- 房间管理：分页、详情、新增、修改、删除。
- 床位管理：分页、详情、新增、批量生成、修改、锁定、解锁、删除。
- 学生自选：管理员开放或关闭床位后，学生选择可用床位。
- 管理员分配：单人分配、批量分配。
- 退宿和调宿：释放或迁移学生床位，并写入记录。
- 分配记录：查询自选、分配、批量分配、退宿、调宿历史。

相关后端已有较完整测试：

- `DormBuildingControllerTest`
- `DormRoomControllerTest`
- `DormBedControllerTest`
- `DormBedDtoValidationTest`
- `DormBedBatchAssignResultVoTest`

## 安全与认证

后端使用 Spring Security 和 JWT。前端请求头使用 `Authorization` 携带 token。Redis 用于保存登录态、在线用户或缓存数据。

需要重点关注的类：

- `config/SecurityConfig.java`
- `filter/JwtAuthenticationTokenFilter.java`
- `service/impl/JwtTokenServiceImpl.java`
- `service/impl/UserDetailsServiceImpl.java`
- `handler/AuthenticationEntryPointImpl.java`
- `handler/AccessDeniedHandlerImpl.java`

## 日志审计

- 操作日志：通过 `@Log` 注解和 `LogAspect` 记录关键接口操作。
- 登录日志：通过异步工具记录登录、退出、失败等信息。
- 在线用户：基于 Redis 登录态支持查询与强制下线。

## AI 能力

校园知识库 Agent 使用 DeepSeek API 生成答案、Ollama 千问模型生成向量、Redis Stack 执行授权向量与 BM25 混合检索。完整架构、状态编码、会话删除、索引恢复、监控和故障策略见 [校园知识库 Agent 实施说明](./knowledge-agent.md)。

## 测试

后端测试位于 `campus/src/test/java`，当前覆盖编码、Security 配置、JWT、宿舍模块 Controller、DTO 校验和 VO 结构。

常用命令：

```bash
cd campus
mvn test
```

如果本地未配置 MySQL、Redis、AI 或 OSS，部分集成测试可能需要额外 profile、mock 或跳过外部依赖。

## 2026-05-24 实施补充

- 用户身份模型已引入 `user_identity`，登录态包含 `identityId`、`tenantId`、`currentUserType`。
- 教师、学生新增时会同步创建身份记录；角色绑定切换为 `sys_identity_role`。
- 前端账号管理已同步移除账号级 `userType` 展示、筛选、编辑和提交；身份类型只存在于 `user_identity` 与登录态上下文。
- 宿舍床位当前入住事实已切换到 `dorm_bed_occupancy`，`dorm_bed.status` 作为资源状态同步维护。
- 分配记录 `operate_type` 使用数字枚举，并补充 `tenant_id`、`student_identity_id`、`batch_no`。
- 详细实施状态见 `docs/versions/v0.1.0/implementation-progress-20260524.md`。

## 2026-05-24 继续实施补充

- 用户身份模块新增身份列表和身份切换接口，切换身份后重新签发 token。
- 职工身份已纳入后端管理接口，新增职工会同步创建账号和身份。
- 宿舍模块新增楼栋聚合详情、自选规则、自动分配批次相关后端接口。
- 学生自选床位已按自选规则过滤，并在提交时使用 Redis 短锁加数据库一致性约束兜底。
- 自动分配批次已补充学生范围表、床位范围表、批次详情和批次记录导出接口；预检会返回学生数、空床数及男女分组统计。
- 分配记录查询已补充分配批次、学生关键词、楼栋、楼层、房间、年级、学院、专业、操作人等筛选字段。

## 2026-05-30 响应消息约定

- `Result.success(String message)` 现在用于返回仅含业务消息的成功响应，避免单字符串被误当作 `data` 导致 `message` 仍为默认 `success`。
- 写操作接口应返回明确业务消息，例如新增、修改、删除、上传、审批、分配、封禁、恢复等操作，供前端 `request` 响应拦截器统一提示。
- 查询接口可继续使用默认 `success` 或携带数据返回；前端不会对普通查询响应弹出成功提示。

## 2026-05-30 响应数据返回约定补充

- `Result.success(Object data)` 已移除，避免 `String` 同时可匹配 `Object` 导致调用语义不清。
- 仅返回消息时使用 `Result.success(String message)`。
- 需要返回数据给前端时，必须使用 `Result.success(String message, Object data)`，所有 Controller 查询接口也应提供明确查询消息。

## 2026-05-30 教师新增校验补充

- `POST /teacher/addTeacher` 新增教师时启用 `User.AddUserGroup` 与 `Teacher.addTeacher` 校验分组。
- 新增教师必须提交 `teacherId` 教师工号，后端使用 `@NotBlank` 校验，避免 `teacher.teacher_id` 非空字段在插入时缺失。

## 2026-08-12 数据字典补充

- `DictTypeController` 和 `DictDataController` 已实现分页、详情、新增、修改、删除及缓存刷新能力，管理接口统一使用 `system:dict:list/query/add/edit/remove` 权限。
- `GET /dict-data/type/{dictType}` 是已认证业务页面的通用读取接口，不要求字典管理权限。
- 字典值、Java 枚举 `code`、业务字段和接口字段统一使用数值；字典数据 `dict_value` 限制为 `0~255`。
- Redis 键为 `sys_dict:{dictType}`；读取异常时回源数据库，写入成功后清理相关类型缓存，Redis 故障不阻断业务读取。
- 数据模型、内置类型和扩展约束见 `docs/versions/v0.1.0/data-dictionary-implementation.md`。

## 2026-08-12 宿舍操作权限补充

- `GET /dorm/bed/self-select/list` 与 `POST /dorm/bed/self-select/choose` 面向当前登录学生开放，不再要求 `dorm:bed:self-select` 菜单权限。
- 学生自选仍由 `DormBedServiceImpl` 校验当前账号的学生身份、已有入住关系、自选规则和床位并发状态，移除菜单权限不会绕过业务校验。
- 自选开放与关闭继续要求 `dorm:bed:self-config`；分配、批量分配、退宿和调宿继续要求 `dorm:bed:assign`。
- 菜单初始化只补充上述两个宿管权限，不创建角色或绑定角色，由管理员在角色管理中自行授权。

## 2026-08-12 日志默认排序补充

- 操作日志分页查询默认按 `create_time DESC, operate_id DESC` 排序，最新操作优先展示。
- 登录日志分页查询默认按 `login_time DESC, info_id DESC` 排序，最新登录记录优先展示。
- 时间相同时继续按日志主键倒序，保证分页结果顺序稳定。
