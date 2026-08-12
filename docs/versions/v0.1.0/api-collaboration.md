# 前后端协作说明

## 平台定位

本项目按智慧校园综合服务平台进行前后端协作。前后端接口、权限标识、菜单路由和页面文案应围绕可复用的校园基础能力设计，包括账号身份、组织权限、学生/教师/职工档案、宿舍资源、请假审批、日志审计、文件服务和 AI 服务。迎新仅作为可组合业务场景之一，不应成为接口命名、模块边界和文案描述的唯一前提。

## 校园知识库 Agent 数据契约

- 知识库、文档、摄取任务、会话和消息的状态均由后端枚举定义，接口字段统一传 JSON integer，不传枚举名称或数字字符串。
- 当前数据库迁移为 `sql/v0.1.0/migrations/V20260813_003__create_ai_knowledge_agent_tables.sql`。接口不得接受客户端提供的 `tenantId`、当前角色或当前部门作为授权依据。
- 用户删除会话时，后端应用事务物理删除会话、消息、引用和反馈；独立操作审计继续保留。
- 知识库管理接口统一位于 `/ai/knowledge-base`：`POST /page`、`GET /{knowledgeBaseId}`、`POST /`、`PUT /{knowledgeBaseId}`、`PUT /{knowledgeBaseId}/status`、`DELETE /{knowledgeBaseId}`。
- 权限依次为 `ai:knowledge:list/query/add/edit/remove`。前端可提交知识库配置中的 `roleIds`、`departmentIds`，但后端会验证其属于当前租户；前端不得提交 `tenantId`、当前用户角色或当前用户部门。
- `status` 与 `isSchoolWide` 必须是 JSON integer；数字字符串和小数会在反序列化阶段被拒绝。`isSchoolWide = 1` 时后端清空角色、部门范围，避免产生歧义配置。
- 文档接口位于 `/ai/knowledge-base/{knowledgeBaseId}/document`，支持分页、详情、上传、更新内容、启停、重试和删除；状态请求及响应中的 `status/stage/jobStatus` 均为 JSON integer。
- 上传使用 `multipart/form-data` 的 `file` 字段，只接受 PDF、DOCX、TXT、MD，最大 50MB。上传响应立即返回 `documentId/documentVersionId/versionNo/status/stage/jobStatus`，前端通过详情接口刷新解析和索引状态。
- 知识问答检索范围不接受客户端传入的当前角色、部门或租户。后端从登录身份构造过滤条件，模型和用户问题都不能改变权限范围；引用信息包含文档、版本、页码/章节和 chunkId。
- 会话接口位于 `/ai/conversation`，支持创建、本人会话分页、重命名、消息分页和删除。客户端不传 `tenantId/userId`；删除成功表示 MySQL 会话历史已立即物理删除，操作审计仍保留。
- `POST /ai/conversation/{conversationId}/answer` 返回 `text/event-stream`；事件 `type/messageStatus` 均为 JSON integer，顺序为 started、delta、citation、completed/failed，证据不足返回 refused 且不调用模型。
- 所有未来业务写工具都需要针对本次参数逐次确认，确认不可复用；首期不暴露任何可执行写工具。
- 前端 SSE 解析支持 UTF-8 中文跨分片和单分片多事件；收到的 `type/messageStatus` 必须经 `Number.isInteger` 校验，断流或用户取消后不自动重新提交问题。

## 基础约定

开发环境：

- 前端请求基础路径：`/dev-api`
- Vite 代理目标：`http://localhost:8088`
- 后端默认端口：`8088`

生产环境：

- 前端请求基础路径：`/prod-api`
- 代理目标需要按部署环境修改，当前 `vite.config.js` 中仍是 `http://your_ip:8088` 占位值。

## 认证

1. 前端调用登录接口获取 token。
2. token 保存到 Cookie。
3. Axios 请求拦截器把 token 写入请求头 `Authorization`。
4. 后端 JWT 过滤器解析 token，并结合 Spring Security 完成认证授权。
5. 后端返回 `code = 401` 时，前端跳转到 `/login`。

## 响应结构

前端请求封装当前按以下结构处理：

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

- `code === 200`：成功，前端返回 `result.data`。
- `code === 401`：未登录或登录失效，前端提示并跳转登录页。
- 其他 code：前端读取 `message` 提示错误。
- Blob 响应：前端直接返回原始响应，用于下载或导出。

## 分页与排序

- 分页请求统一使用 `pageNo`、`pageSize`。
- 后端统一限制 `pageSize` 最大值为 `1000`，超过上限时按 `1000` 处理。
- 如接口支持排序，排序字段必须是后端查询对象中声明的字段或其下划线字段名；非法排序字段会被后端忽略。

## 动态路由协作

前端路由守卫在首次进入需要登录的页面时：

1. 调用后端 `/getRouters`。
2. 后端返回当前用户可访问菜单和组件路径。
3. 前端 `permission` store 将 `component` 字符串映射到 `src/views/**/*.vue`。
4. 前端把动态路由追加到 `/service` 下。
5. 侧边栏读取 `sidebarRouters` 展示菜单。

后端返回的组件路径必须和前端 `src/views` 下的相对路径一致，例如 `system/user/index`。

## 主要接口分组

| 业务 | 前端 API 文件 | 后端 Controller |
| --- | --- | --- |
| 登录与验证码 | `api/login.js` | `LoginController`、`CaptchaController` |
| 用户管理 | `api/system/user.js` | `UserController` |
| 角色管理 | `api/system/role.js` | `RoleController` |
| 菜单管理 | `api/system/menu.js` | `MenuController` |
| 部门管理 | `api/system/dept.js` | `DeptController` |
| 学生管理 | `api/campus/student.js` | `StudentController` |
| 教师管理 | `api/campus/teacher.js` | `TeacherController` |
| 请假管理 | `api/campus/leaveInfo.js` | `LeaveInfoController` |
| 宿舍管理 | `api/campus/dorm.js` | `DormBuildingController`、`DormRoomController`、`DormBedController`、`DormSelfSelectRuleController`、`DormAssignmentBatchController` |
| 登录日志 | `api/monitor/loginInfo.js` | `LoginInfoController` |
| 操作日志 | `api/monitor/operateLog.js` | `OperateLogController` |
| 在线用户 | `api/monitor/onlineUser.js` | `UserOnlineController` |
| 上传 | `api/upload.js` | `FileUploadController` |
| 知识库管理 | `api/ai/knowledge.js` | `KnowledgeBaseController`、`KnowledgeDocumentController` |
| 知识问答与会话 | `api/ai/conversation.js` | `KnowledgeAnswerController`、`AiConversationController` |

## 宿舍模块关键路径

- 楼栋：`/dorm/building`
- 房间：`/dorm/room`
- 床位：`/dorm/bed`

公寓资源建档接口：

- `POST /dorm/building/add`
- `PUT /dorm/building/edit`
- `DELETE /dorm/building/{buildingIds}`
- `POST /dorm/room/pageList`
- `POST /dorm/room/add`
- `PUT /dorm/room/edit`
- `DELETE /dorm/room/{roomIds}`
- `POST /dorm/bed/add`
- `POST /dorm/bed/batchGenerate`
- `PUT /dorm/bed/edit`
- `PUT /dorm/bed/lock/{bedId}`
- `PUT /dorm/bed/unlock/{bedId}`
- `DELETE /dorm/bed/{bedIds}`

床位核心接口：

- `POST /dorm/bed/pageList`
- `GET /dorm/bed/self-select/list`
- `POST /dorm/bed/batchGenerate`
- `POST /dorm/bed/self-select/open`
- `POST /dorm/bed/self-select/close`
- `POST /dorm/bed/self-select/choose`
- `POST /dorm/bed/assign`
- `POST /dorm/bed/batchAssign`
- `POST /dorm/bed/checkout`
- `POST /dorm/bed/change`
- `POST /dorm/bed/record/pageList`

如果调整宿舍模块接口、状态枚举、权限标识或字段名，需要同步更新：

- `docs/versions/v0.1.0/backend.md`
- `docs/versions/v0.1.0/frontend.md`
- `docs/versions/v0.1.0/api-collaboration.md`
- `campus/docs/frontend-dorm-api.md`（如果继续保留该历史文档）


## 2026-05-24 接口协作补充

- 后端登录态现在包含当前身份上下文：`identityId`、`tenantId`、`currentUserType`、`displayName`。前端后续涉及权限、租户、宿舍操作时应优先使用当前身份上下文。
- `sys_user` 已不再包含账号级 `userType`。前端用户管理、个人中心、教师/学生管理页面不得再向账号接口提交 `userType` 字段。
- 用户角色绑定建议传 `identityId`，旧的 `userId` 绑定会落到账号默认可用身份。
- 宿舍床位列表中的入住学生信息来自 `dorm_bed_occupancy`，不是 `dorm_bed.student_id`。
- 宿舍分配、退宿、调宿原因允许为空；分配记录操作类型为数字枚举。
- 自选规则、自动分配批次和楼栋聚合详情接口已补齐；前端新增公寓管理、自选规则、自动分配、分配记录四个宿舍管理页面。
- 2026-05-29 补齐公寓管理建档闭环：前端可在公寓管理页面新增楼栋、房间、床位，批量生成床位，并按按钮权限控制操作入口。

## 2026-05-24 继续实施接口补充

- 身份接口：`GET /user/identity/list` 查询当前账号可用身份；`POST /user/identity/switch/{identityId}` 切换身份并返回新 token。
- 职工接口：`POST /staff/pageList`、`POST /staff/addStaff`、`PUT /staff/editStaff`。
- 楼栋聚合接口：`GET /dorm/building/{buildingId}/tree`。
- 公寓管理权限标识：`dorm:building:list/add/edit/remove`、`dorm:room:list/add/edit/remove`、`dorm:bed:list/add/edit/remove`，需要与数据库菜单权限、前端按钮和后端 `@PreAuthorize` 保持一致。
- 自选规则接口：`POST /dorm/self-select-rule/pageList`、`POST /dorm/self-select-rule/add`、`PUT /dorm/self-select-rule/edit`、`DELETE /dorm/self-select-rule/{ruleId}`。
- 自选规则权限标识：`dorm:self-select-rule:list`、`dorm:self-select-rule:add`、`dorm:self-select-rule:edit`、`dorm:self-select-rule:remove`，需要与数据库菜单权限和后端 `@PreAuthorize` 保持一致。
- 自动分配接口：`POST /dorm/assignment-batch/pageList`、`POST /dorm/assignment-batch/precheck`、`POST /dorm/assignment-batch/execute`、`GET /dorm/assignment-batch/{batchId}`、`POST /dorm/assignment-batch/export`。
- 学生端选宿仍使用 `GET /dorm/bed/self-select/list` 和 `POST /dorm/bed/self-select/choose`，后端已接入自选规则过滤和 Redis 短锁。

## 2026-05-30 前后端消息协作约定

- 后端 `Result.message` 是前端操作提示的唯一来源。写操作成功时应返回清晰业务消息，不应只返回默认 `success`。
- 前端通过 `campus-web/src/utils/request.js` 响应拦截器统一展示写操作成功提示和错误提示，页面组件不得再对同一 API 响应重复弹窗。
- 查询、分页、树选择、验证码、路由等读取类接口不作为成功提示来源，避免页面加载和搜索时出现无意义提示。
- Blob 下载/导出、表单本地校验、用户取消确认、文件本地校验、未使用统一 request 的流式聊天请求，可由页面或对应 API 模块自行提示。

## 2026-05-30 Result 数据响应约定

- 后端不再提供 `Result.success(Object data)`。
- 返回数据时统一使用 `Result.success(String message, Object data)`，返回纯操作消息时使用 `Result.success(String message)`。
- 前端仍按统一结构读取 `code`、`message`、`data`，读取类接口虽然包含查询消息，但不会由响应拦截器弹成功提示。

## 2026-05-30 教师新增参数约定

- `POST /teacher/addTeacher` 新增教师时，前端必须提交非空 `teacherId` 教师工号。
- 后端对新增教师启用分组校验；`teacherId` 为空或仅包含空白字符时，请求会被参数校验拦截，不再进入 `teacher` 表插入流程。

## 2026-08-12 数据字典协作约定

- 业务页读取启用字典项：`GET /dict-data/type/{dictType}`，只要用户已认证即可调用。
- 响应 `data` 为数组，元素结构为 `{ value: number, label: string, listClass: string, defaultOption: boolean }`。
- 前后端、数据库与 Java 枚举之间传递数值 `value`，不传递 `"0"` 等数字字符串，也不使用 `MALE`、`ACTIVE` 等枚举常量名作为业务值。
- 中文 `label` 和 `listClass` 只用于展示，不参与状态机判断；按钮可用性等业务判断必须使用数值编码。
- 字典管理写接口完成后会清理后端缓存，前端管理页同时清理对应 Pinia 缓存，业务页下次加载时获取新值。

## 2026-08-12 宿舍操作权限协作约定

- 学生查询可选床位 `GET /dorm/bed/self-select/list`、提交选床 `POST /dorm/bed/self-select/choose` 只要求已登录，不需要菜单权限；后端根据当前登录身份识别学生，前端无需传学生编号代替身份认证。
- 宿管开放或关闭自选功能使用 `dorm:bed:self-config`。
- 宿管办理分配、批量分配、退宿和调宿使用 `dorm:bed:assign`。
- `dorm:bed:self-config` 与 `dorm:bed:assign` 均作为按钮权限挂在“公寓管理”下；项目不提供 `dorm:bed:self-select` 菜单项。
- 当前前端未接入完整按钮权限集合，不根据 `system:*` 或 `dorm:*` 标识隐藏操作按钮；所有受控操作必须由后端 `@PreAuthorize` 强制鉴权，前端正确展示后端返回的无权限提示。

## 2026-08-12 日志分页排序约定

- 操作日志和登录日志分页接口均由后端默认按时间倒序返回，前端无需再次反转当前页数据。
- 操作日志以 `createTime`、登录日志以 `loginTime` 从新到旧排列；时间相同时按各自主键倒序。
