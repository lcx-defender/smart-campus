# SaaS 多租户账号与身份模型规划

## 目标

本规划独立于宿舍管理模块，用于重新设计校园系统中的账号、租户、身份和业务档案关系。

最新结论：

- 保留现有 `sys_user` 表和 `User` Java 类名。
- 保留现有 `teacher`、`student` 表和 `Teacher`、`Student` Java 类名。
- 新增 `staff` 表和 `Staff` Java 类，用于宿管、后勤、安保、行政等职工身份。
- 新增 `user_identity` 表，表示某个账号在某个学校租户下的某一种身份。
- `sys_user` 只表示登录账号，不再保存 `user_type`。
- 身份类型只保存在 `user_identity.user_type`。
- 登录后如果账号存在多个身份，需要由用户选择当前身份。
- Token、权限、业务查询和操作日志需要携带 `user_id + tenant_id + identity_id + user_type`。

## 为什么调整昨天的方案

昨天曾讨论过“删除 `sys_user`，让 `teacher`、`student`、`staff` 各自承载账号字段”的方案。结合 SaaS 多租户和多身份场景后，该方案不再推荐。

典型场景：

- 用户曾在 A 学校作为学生使用系统。
- 后续在 B 学校担任教师。
- 退休后又在 C 学校担任职工或宿管。

如果只在 `sys_user` 上保存一个固定 `user_type`，或者把账号字段分散到 `teacher`、`student`、`staff` 中，就会出现以下问题：

- 同一个自然人的多个身份难以表达。
- 登录时无法清晰区分当前进入哪个学校、使用哪个身份。
- 教师权限、学生数据、职工权限可能互相污染。
- 历史记录无法准确表达“当时以哪个身份在什么学校操作”。
- 账号密码、手机号、头像、封禁状态等账号级能力会被拆散。

因此，最终模型应拆成四层：

```text
sys_user       登录账号
tenant/school  学校租户
user_identity 账号在租户下的身份
teacher/student/staff 具体身份档案
```

## 核心概念

### 登录账号：`sys_user`

`sys_user` 表示一个可以登录系统的账号，负责认证和账号通用信息。

建议继续保存：

| 字段 | 说明 |
| --- | --- |
| `user_id` | 账号 ID |
| `identity` | 身份证号或统一身份标识 |
| `nickname` | 账号昵称 |
| `email` | 邮箱 |
| `phone` | 手机号 |
| `sex` | 性别 |
| `avatar` | 头像 |
| `password` | BCrypt 密码 |
| `user_status` | 账号状态 |
| `login_ip` | 最近登录 IP |
| `login_location` | 最近登录地点 |
| `create_time` | 创建时间 |
| `update_time` | 更新时间 |

注意：

- `sys_user` 不保存 `user_type`。
- 当前身份必须以 `user_identity.user_type` 为准。
- 默认身份通过 `user_identity.is_default` 表达。
- 权限、菜单、业务数据隔离都不能依赖 `sys_user`。

### 学校租户

当前项目已有 `sys_dept`，并通过学校、学院、专业、班级等层级组织数据。

为了 SaaS 多租户隔离，建议明确一个租户字段：

```text
tenant_id
```

如果当前系统中学校 ID 已经能承担租户含义，可以先使用：

```text
university_id
```

但文档和代码中应明确它在 SaaS 场景下代表“学校租户”。后续如果要支持集团、校区或非学校租户，再单独抽象 `tenant` 表。

### 租户身份：`user_identity`

新增 `user_identity` 表，表示“某账号在某学校下以某种身份使用系统”。

建议字段：

| 字段 | 说明 |
| --- | --- |
| `identity_id` | 身份 ID，主键 |
| `user_id` | 关联 `sys_user.user_id` |
| `tenant_id` | 租户 ID，现阶段可使用学校 ID |
| `user_type` | 身份类型：`0` 系统管理员、`1` 教师、`2` 学生、`3` 职工 |
| `profile_id` | 对应身份档案主键；当前可等于档案表 `user_id`，后续可改为独立主键 |
| `display_name` | 当前身份显示名称 |
| `identity_status` | 身份状态：正常、停用、历史、退休等 |
| `start_time` | 身份开始时间 |
| `end_time` | 身份结束时间 |
| `is_default` | 是否默认身份 |
| `create_time` | 创建时间 |
| `update_time` | 更新时间 |
| `remark` | 备注 |

唯一性建议：

- 同一 `user_id + tenant_id + user_type + profile_id` 唯一。
- 同一账号可以在多个学校拥有身份。
- 同一账号可以在同一学校拥有多个身份，但登录时必须明确选择其中一个。
- 同一账号最多只能有一个默认身份；如果默认身份跨租户存在，登录后仍应展示确认或允许切换。

## 用户类型枚举

建议保留当前编码，并扩展职工：

| 编码 | 含义 | 说明 |
| --- | --- | --- |
| `0` | 系统管理员 | 平台或学校管理员，具体权限由角色决定 |
| `1` | 教师 | 教师业务身份 |
| `2` | 学生 | 学生业务身份 |
| `3` | 职工 | 宿管、后勤、安保、行政等非教师职工 |

后端 `UserType` 枚举需要增加 `STAFF("3", "职工")`。

## 业务档案表

### 教师：`teacher`

保留现有 `teacher` 表名和 `Teacher` 类名。

现阶段可继续使用 `teacher.user_id` 作为主键和逻辑外键，但建议新增：

| 字段 | 说明 |
| --- | --- |
| `identity_id` | 关联 `user_identity.identity_id` |
| `tenant_id` | 学校租户 ID |

教师专有字段继续保存在 `teacher`：

- `teacher_id`
- `teacher_name`
- `dept_id`
- `title`
- `office`
- `position_status`

### 学生：`student`

保留现有 `student` 表名和 `Student` 类名。

现阶段可继续使用 `student.user_id` 作为主键和逻辑外键，但建议新增：

| 字段 | 说明 |
| --- | --- |
| `identity_id` | 关联 `user_identity.identity_id` |
| `tenant_id` | 学校租户 ID，可与 `university_id` 先保持一致 |

学生专有字段继续保存在 `student`：

- `student_id`
- `student_name`
- `university_id`
- `institute_id`
- `major_id`
- `class_id`
- `current_grade`
- `academic_status`

### 职工：`staff`

新增 `staff` 表和 `Staff` 类。

建议字段：

| 字段 | 说明 |
| --- | --- |
| `user_id` | 逻辑关联 `sys_user.user_id` |
| `identity_id` | 关联 `user_identity.identity_id` |
| `tenant_id` | 学校租户 ID |
| `staff_id` | 职工编号 |
| `staff_name` | 职工姓名 |
| `university_id` | 所属学校，可与 `tenant_id` 一致 |
| `dept_id` | 所属部门，可为空；宿管可只归属学校 |
| `staff_type` | 职工类型，例如宿管、后勤、安保、行政 |
| `position` | 岗位 |
| `position_status` | 在职、离职、退休等 |
| `create_time` | 创建时间 |
| `update_time` | 更新时间 |
| `remark` | 备注 |

宿管不应放入 `teacher` 表，应作为 `staff` 身份，并通过角色菜单获得宿舍管理权限。

### 系统管理员

如果系统管理员没有复杂档案，可以不新增独立 `admin` 表，只通过 `user_identity.user_type = 0` 和角色权限表达。

如果后续系统管理员也需要学校归属、岗位、联系方式扩展，可以新增 `admin` 或 `sys_admin_profile`，但不是本次必须项。

## 登录流程

### 认证

登录第一步只认证账号：

```text
账号/手机号/邮箱/身份证号 + 密码 -> sys_user
```

认证通过后查询身份：

```text
select * from user_identity
where user_id = ?
  and identity_status = 正常
```

### 身份选择

如果账号只有一个可用身份：

- 后端可以直接进入该身份。
- Token 写入该身份上下文。

如果账号有多个可用身份：

- 后端返回身份列表。
- 前端展示身份选择页。
- 用户选择后，调用身份确认接口获取正式 Token。

身份展示示例：

```text
张三
- A大学 / 学生 / 2018级软件工程 / 历史
- B大学 / 教师 / 信息学院 / 当前
- C大学 / 职工 / 宿管 / 当前
```

### Token 内容

Token 和 Redis 登录态建议包含：

| 字段 | 说明 |
| --- | --- |
| `user_id` | 登录账号 ID |
| `identity_id` | 当前身份 ID |
| `tenant_id` | 当前学校租户 ID |
| `user_type` | 当前身份类型 |
| `display_name` | 当前身份名称 |
| `permissions` | 当前身份权限 |
| `roles` | 当前身份角色 |

`LoginUser` 可以继续持有 `User user`，但必须补充：

- `identityId`
- `tenantId`
- `currentUserType`
- `displayName`

后续业务代码不能通过 `loginUser.getUser().getUserType()` 判断当前身份；开发期应直接删除该字段，统一使用登录态中的当前身份上下文。

## 角色和权限

当前 `sys_user_role` 按 `user_id` 绑定角色。多租户多身份场景下，角色必须绑定身份，否则同一个人在不同学校的权限会串。

推荐方案：

```text
sys_identity_role
- identity_id
- tenant_id
- user_id
- role_id
```

当前仍处于开发阶段，不需要兼容旧表名，建议直接裁撤 `sys_user_role`，改为语义更清晰的 `sys_identity_role`。

约束建议：

- 主键：`identity_id + role_id`
- 普通索引：`user_id`
- 普通索引：`tenant_id`

权限加载流程：

```text
当前 identity_id -> sys_identity_role -> role -> menu
```

而不是：

```text
user_id -> sys_user_role -> role -> menu
```

## 业务数据隔离

后续业务表应优先保存：

```text
tenant_id
identity_id
user_id
user_type
```

字段含义：

- `tenant_id`：这条数据属于哪个学校。
- `identity_id`：当时以哪个身份创建或操作。
- `user_id`：自然账号是谁。
- `user_type`：当时身份类型，便于审计展示。

不是所有表都必须同时保存四个字段，但以下类型建议保存完整上下文：

- 操作日志。
- 登录日志。
- 宿舍分配记录。
- 宿舍退宿、调宿记录。
- 审批记录。
- 业务办理记录。
- 跨身份可能参与的业务数据。

对于学生宿舍入住关系这类明确只关联学生身份的数据，应保存：

```text
student_identity_id
student_user_id
tenant_id
```

这样学生毕业后成为教师或职工，原学生宿舍历史仍然指向当时的学生身份。

## 后端需要修改的逻辑清单

### 实体和 DTO

- `User.java`
  - 保持映射 `sys_user`。
  - 删除 `userType` 字段；用户类型不再属于账号表。

- `Teacher.java`
  - 保持映射 `teacher`。
  - 增加 `identityId`、`tenantId` 字段。

- `Student.java`
  - 保持映射 `student`。
  - 增加 `identityId`、`tenantId` 字段。

- 新增 `Staff.java`
  - 映射 `staff`。
  - 保存职工专有字段。

- 新增 `UserIdentity.java`
  - 映射 `user_identity`。
  - 作为多租户多身份核心实体。

- `LoginUser.java`
  - 保留 `User user`。
  - 增加当前身份上下文：`identityId`、`tenantId`、`currentUserType`、`displayName`。

- `StudentUser.java`、`TeacherUser.java`
  - 增加 `identityId`、`tenantId`。

- 新增 `StaffUser.java`
  - 用于职工分页、新增、编辑、导入、导出。

### Mapper

- `UserMapper`
  - 继续查询 `sys_user`。
  - 登录认证仍以账号表为准。

- 新增 `UserIdentityMapper`
  - 查询账号可用身份列表。
  - 查询默认身份。
  - 按 `identity_id` 查询当前身份上下文。

- `TeacherMapper`
  - 现有 join `sys_user` 可保留。
  - 需要支持按 `identity_id` 查询教师档案。

- `StudentMapper`
  - 现有 join `sys_user` 可保留。
  - 需要支持按 `identity_id` 查询学生档案。

- 新增 `StaffMapper`
  - 支持职工分页、详情、按 `identity_id` 查询职工档案。

- `RoleMapper`、`MenuMapper`、`UserRoleMapper`
  - 从按 `user_id` 查询权限逐步调整为按 `identity_id` 查询权限。
  - `UserRole` 可改为 `IdentityRole`，Mapper 可改为 `IdentityRoleMapper`；如果为了少改代码继续沿用类名，也必须确保底层表和语义是 `sys_identity_role`。

### 登录和安全

- `LoginController`
  - 登录成功但存在多个身份时，返回身份列表和临时凭证。
  - 增加身份选择或身份切换接口。

- `UserDetailsServiceImpl`
  - 只负责账号认证不够，需要与身份选择流程配合。
  - 认证阶段加载 `sys_user`。
  - 确认身份后加载当前身份权限。

- `JwtTokenServiceImpl`
  - Token 和 Redis 登录态写入 `identity_id`、`tenant_id`、`user_type`。

- `SecurityUtils`
  - 增加 `getIdentityId()`。
  - 增加 `getTenantId()`。
  - 增加 `getCurrentUserType()`。
  - 旧 `getUserId()` 保留，表示登录账号 ID。

### 用户、教师、学生、职工管理

- `UserController`
  - 账号管理仍管理 `sys_user`。
  - 角色绑定需要转为绑定具体身份。

- `TeacherController`、`TeacherServiceImpl`
  - 新增教师时，需要创建或绑定 `sys_user`，再创建 `user_identity`，最后创建 `teacher` 档案。
  - 编辑教师档案时不要影响同账号的学生或职工身份。

- `StudentController`、`StudentServiceImpl`
  - 新增学生时，需要创建或绑定 `sys_user`，再创建 `user_identity`，最后创建 `student` 档案。
  - 学生毕业后建议把对应 `user_identity.identity_status` 改为历史或结束，而不是删除账号。

- 新增 `StaffController`、`IStaffService`、`StaffServiceImpl`
  - 新增职工时，需要创建或绑定 `sys_user`，再创建 `user_identity`，最后创建 `staff` 档案。
  - 宿管通过职工身份和角色获得宿舍管理权限。

### 租户和部门上下文

- `DeptServiceImpl`
  - 不应只根据 `user_id + user_type` 推导上下文。
  - 应优先根据 `SecurityUtils.getTenantId()` 和 `SecurityUtils.getIdentityId()` 获取当前上下文。
  - 教师上下文来自 `teacher`。
  - 学生上下文来自 `student`。
  - 职工上下文来自 `staff`，允许只有学校没有学院。

### 宿舍模块

宿舍模块后续应按当前身份隔离操作权限和历史记录：

- 宿管作为 `staff` 身份进入系统。
- 宿舍楼栋、房间、床位应归属 `tenant_id`。
- 学生入住关系应绑定学生身份，而不是只绑定 `user_id`。
- 分配、退宿、调宿记录应保存操作者的 `identity_id`、`tenant_id`、`user_id`、`user_type`。
- 学生毕业后成为教师或职工，不影响原学生宿舍历史。

### 日志和在线用户

- 登录日志建议保存 `user_id`，并在身份确认后保存 `identity_id`、`tenant_id`、`user_type`。
- 操作日志必须保存当前身份上下文。
- 在线用户列表展示当前身份，不只是账号昵称。
- 强制下线可以按账号下线，也可以按某个身份会话下线。

## 数据库落地建议

当前项目仍处于开发阶段，不需要兼容过往正式版本。因此可以直接调整开发库基线脚本和实体模型，不需要设计复杂的历史兼容迁移。

### 第一阶段：目标结构落地

1. 新增 `user_identity` 表。
2. 新增 `staff` 表。
3. 为 `teacher`、`student` 增加 `identity_id`、`tenant_id`。
4. 删除 `sys_user.user_type` 字段。
5. 裁撤 `sys_user_role`，新增 `sys_identity_role`。
6. 为日志、宿舍记录等关键表增加身份上下文字段。
7. 更新 `sql/v0.1.0/baseline/campus.sql`，并为本次结构调整编写正式增量脚本。

### 第二阶段：初始化数据重建

1. 使用新的 `sys_user`、`user_identity`、`teacher`、`student`、`staff` 结构准备开发初始化数据。
2. 系统管理员也通过 `user_identity.user_type = 0` 建立身份。
3. 教师、学生、职工都先创建账号，再创建身份，再创建对应档案。
4. 角色绑定直接写入 `sys_identity_role`。
5. 不再基于旧 `sys_user.user_type` 补齐历史身份。

### 第三阶段：业务切换

1. 登录态写入当前身份上下文。
2. 权限查询切到 `identity_id`。
3. 新增教师、学生、职工时同时写入 `sys_user`、`user_identity`、对应档案表。
4. 业务查询默认加 `tenant_id`。
5. 操作日志和业务记录写入身份上下文。

### 第四阶段：代码清理

1. 删除所有依赖 `User.getUserType()` 的代码。
2. 删除 `UserType` 与 `sys_user` 的绑定语义，`UserType` 只描述 `user_identity.user_type`。
3. 检查所有 `SecurityUtils.getUserId()` 的使用场景，确认是否应改为 `getIdentityId()` 或 `getTenantId()`。
4. 删除或重命名 `UserRole`、`UserRoleMapper` 中容易误导的旧语义。

## 前端规划

登录页认证成功后，可能出现三种情况：

- 无可用身份：提示账号没有可用身份，联系管理员。
- 单一身份：直接进入系统。
- 多个身份：进入身份选择页。

身份选择页应展示：

- 学校名称。
- 身份类型。
- 身份名称。
- 身份状态。
- 组织归属，例如学院、部门、专业、岗位。

进入系统后，顶部用户信息应展示当前身份，并提供切换身份入口。切换身份后，需要重新加载：

- Token 或身份会话。
- 动态路由。
- 菜单权限。
- 当前租户上下文。
- 首页和业务数据。

## 当前执行决策

本轮按以下默认决策执行，后续如业务复杂度增加再扩展：

1. `tenant_id` 直接使用学校 ID，也就是 `university_id`。
2. `teacher.user_id`、`student.user_id` 本轮继续作为主键和 `sys_user.user_id` 的逻辑外键。
3. 同一账号允许在同一学校同时拥有教师和职工身份，但同一账号在同一学校同一类型身份只保留一条。
4. 系统管理员本轮不新增独立档案表，只通过 `user_identity.user_type = 0` 和角色权限表达。

## 文档维护要求

如果后续开始实现本规划，需要同步更新：

- `docs/versions/v0.1.0/backend.md`：认证模型、租户身份、数据表、接口分组。
- `docs/versions/v0.1.0/api-collaboration.md`：登录后身份选择、Token 字段、身份切换接口。
- `docs/versions/v0.1.0/development.md`：数据库初始化和迁移说明。
- `docs/development-standards.md`：账号、租户、身份、权限和业务数据隔离约束。
- `docs/versions/v0.1.0/dorm-management-design.md`：宿舍模块中的 `tenant_id`、学生身份、宿管身份和操作记录字段。
- 相关 OpenSpec 变更文档：建议单独创建 `refactor-multi-tenant-user-identity`，不要并入宿舍模块变更。
