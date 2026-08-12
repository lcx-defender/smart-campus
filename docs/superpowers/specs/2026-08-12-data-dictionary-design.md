# 智慧校园数据字典完善设计

## 1. 背景与目标

当前项目已经预留 `sys_dict_type`、`sys_dict_data`、字典 Controller、Service、Mapper、Redis 缓存前缀和字典管理菜单，但尚未形成可用闭环：前端管理页面仅有占位内容，前端 API 与通用字典组件缺失，字典类型 CRUD 不完整，现有业务页面仍维护多套硬编码映射，缓存一致性和接口契约也存在缺口。

本设计参考 RuoYi-Vue3 的“字典类型/字典数据管理 + 服务端缓存 + 前端按需加载 + `DictTag` 回显”模式，结合当前项目的接口风格、响应结构、权限体系和业务常量进行适配。

本次目标是完成以下闭环：

1. 管理员能够维护全平台统一的数据字典。
2. 已登录用户能够按需读取启用的字典项。
3. 前端业务页面能够通过统一工具加载选项、转换标签和展示样式。
4. 字典写操作能够正确维护数据库、Redis 和前端会话缓存的一致性。
5. 现有业务编码、数据库历史数据和后端状态机保持不变。

## 2. 范围与非目标

### 2.1 本期范围

- 字典类型和字典数据的查询、新增、修改、批量删除。
- 字典类型启停、数据项启停、默认项、排序和标签样式。
- Redis 按类型缓存、精确失效、手动刷新和故障降级。
- 前端 Pinia 缓存、`useDict()`、`getDictLabel()` 和 `DictTag`。
- “类型列表 + 数据项抽屉”的字典管理页面。
- 首批高频业务字段的数据字典接入。
- 数据库迁移、初始化数据、自动化测试和中文文档同步。

### 2.2 本期不做

- 租户级、学校级字典或租户覆盖项。
- 字典类型与字典数据 Excel 导出。
- 字典被哪些业务表、字段或页面引用的自动检测。
- 字典接口访问次数、最后使用时间等使用统计。
- 字典版本、发布审批、历史回滚等配置中心能力。
- 管理员自由录入任意 CSS。
- 使用字典替代 Java 枚举、常量或业务状态机。

## 3. 核心原则

### 3.1 全平台统一

字典类型在全平台范围内唯一，不按 `tenantId` 隔离。Redis 缓存键不包含租户信息，所有身份读取同一套启用字典。

### 3.2 数值编码统一

本项目的数据字典只承载取值范围有限的数值枚举，不允许将 `MALE`、`ACTIVE`、`SUCCESS`、`A01` 等英文或混合字符串写入 `dictValue`：

- `dictValue`、对应业务表字段、Java 枚举 `code`、DTO/VO/Query 字段和 JSON 值统一使用整数。
- 所有现有编码的数值及业务含义保持不变，不重新编号。
- Java 枚举常量名使用英文大写下划线形式，例如 `APPROVED`。
- `dictLabel` 和枚举说明使用中文，例如“已通过”。
- 禁止使用 Java 枚举的 `ordinal()` 作为持久化编码。

字典只用于 `0–255` 范围内的状态、类型、级别等小型枚举。行政区划代码、学校/专业/班级主键、HTTP 状态码、超过 255 的行业代码以及字符串状态不纳入本数据字典，应继续使用业务表、独立基础数据表或专用常量模型。

### 3.3 业务规则与展示配置分离

Java 枚举和常量继续负责合法值校验、权限判断、审批流及宿舍状态机。数据字典负责：

- 下拉框、单选框等候选项；
- 编码对应的中文标签；
- 展示顺序；
- 可选的标签样式。

管理员修改字典标签或样式不会改变后端业务含义。

## 4. 总体架构

数据流分为三层：

1. MySQL 中的 `sys_dict_type`、`sys_dict_data` 是事实源。
2. Redis 按 `dictType` 缓存启用且已排序的字典项。
3. 前端 Pinia 缓存当前会话已经加载的字典。

业务页面通过 `useDict()` 按需加载字典；`useDict()` 优先读取 Pinia，未命中时调用后端业务读取接口。表格和详情页通过 `DictTag` 将业务编码转换为标签。

各组件职责如下：

| 单元 | 职责 |
| --- | --- |
| `sys_dict_type` | 维护字典名称、类型编码、状态和备注 |
| `sys_dict_data` | 维护标签、编码、排序、启停、默认项和回显样式 |
| 字典 Service | 校验、事务、查询、缓存读取与失效 |
| Redis | 缓存启用且已排序的数据项 |
| Pinia 字典 Store | 避免同一浏览器会话重复请求 |
| `useDict()` | 按需加载一个或多个字典类型 |
| `DictTag` | 将编码回显为普通文本或 Element Plus 标签 |
| 字典管理页面 | 维护类型和数据项，不配置业务规则 |

## 5. 数据模型设计

### 5.1 `sys_dict_type`

在现有字段基础上增加：

- `status tinyint unsigned NOT NULL DEFAULT 1`：`1` 正常、`0` 停用。

约束：

- `dict_name`、`dict_type` 非空。
- `dict_type` 保持全局唯一。
- `dict_type` 写入前执行 `trim` 并转换为小写。
- 类型编码采用小写下划线格式，例如 `sys_user_sex`。

类型列表查询同时返回该类型的数据项数量。该数量仅表示 `sys_dict_data` 中的配置数量，不表示业务引用数量。

### 5.2 `sys_dict_data`

在现有字段基础上增加：

- `dict_sort smallint unsigned NOT NULL DEFAULT 0`：显示顺序，升序排列，同序时按 `dict_code` 升序。

同步调整：

- `dict_value tinyint unsigned NOT NULL`：字典编码，取值范围 `0–255`。
- `is_default tinyint unsigned NOT NULL DEFAULT 0`：`0` 否、`1` 是。
- `dict_status tinyint unsigned NOT NULL DEFAULT 1`：`0` 停用、`1` 正常。

保留现有字段名 `dict_status`，不改为若依的 `status`。

约束与索引：

- `dict_label`、`dict_value`、`dict_type` 非空。
- 唯一索引：`(dict_type, dict_value)`。
- 查询索引：`(dict_type, dict_status, dict_sort)`。
- `dict_label` 写入前执行 `trim`；`dict_value` 只接受 `0–255` 的整数。
- `is_default`、`dict_status` 只接受 `0`、`1`。
- 同一类型最多一个启用的默认项，由服务层事务保证。
- `list_class` 仅允许空值、`primary`、`success`、`info`、`warning`、`danger`。

### 5.3 字段类型对照

| 字段 | MySQL 类型 | Java 类型 | JSON 类型 |
| --- | --- | --- | --- |
| `sys_dict_type.status` | `tinyint unsigned` | `Integer` | number |
| `sys_dict_data.dict_code` | `bigint` | `Long` | number |
| `sys_dict_data.dict_sort` | `smallint unsigned` | `Integer` | number |
| `sys_dict_data.dict_label` | `varchar(100)` | `String` | string |
| `sys_dict_data.dict_value` | `tinyint unsigned` | `Integer` | number |
| `sys_dict_data.dict_type` | `varchar(100)` | `String` | string |
| `sys_dict_data.is_default` | `tinyint unsigned` | `Integer` | number |
| `sys_dict_data.dict_status` | `tinyint unsigned` | `Integer` | number |
| `sys_dict_data.list_class` | `varchar(20)` | `String` | string |
| `sys_dict_data.css_class` | `varchar(100)` | `String` | string |

审计字段继续沿用 `String`、`LocalDateTime` 等现有类型。

### 5.4 样式字段

- `list_class` 是可选的 Element Plus 标签语义样式，只影响 `DictTag` 的颜色和外观。
- `css_class` 保留数据库字段，第一期不在管理页面开放编辑。
- 两个字段均为空时，字典仍正常用于查询、表单选项和中文回显，默认显示普通文本。

## 6. 首批初始化字典

| 字典类型 | 用途 | 既有编码来源 |
| --- | --- | --- |
| `sys_normal_disable` | 通用启停 | 现有 `1/0` |
| `sys_user_sex` | 性别 | `SexType` |
| `sys_user_status` | 用户状态 | `UserStatus` |
| `campus_leave_type` | 请假类型 | `LeaveType` |
| `campus_approval_status` | 审批状态 | `ApprovalStatus` |
| `campus_academic_status` | 学籍状态 | 学生页面现有映射 |
| `campus_position_status` | 职位状态 | `PositionStatus` 与现有页面编码 |
| `dorm_building_gender` | 宿舍楼性别属性 | `DormConstants` |
| `dorm_resource_status` | 楼栋、房间状态 | `DormConstants` |
| `dorm_bed_status` | 床位状态 | `DormConstants` |
| `dorm_assignment_operate_type` | 分配记录操作类型 | `DormConstants` |

初始化时逐项核对代码和现有数据，保持编码数值和业务含义不变。字典表、业务表、Java 枚举、接口和前端统一使用数值类型，不再进行数字字符串归一化。

统一显示文案：

- 性别 `2` 显示“保密”。
- 审批 `1` 显示“已通过”。
- 审批 `2` 显示“已驳回”。
- 审批 `3` 显示“已撤销”。

这些文案调整不修改后端枚举常量名、编码数值或校验逻辑；参与字典的枚举 `code` 类型统一调整为 `Integer`。

### 6.1 首批业务字段类型统一

本次实施同步将首批字典对应字段统一为数值类型：

| 业务字段 | MySQL 类型 | Java 类型 |
| --- | --- | --- |
| `sys_user.sex` | `tinyint unsigned` | `Integer` |
| `sys_user.user_status` | `tinyint unsigned` | `Integer` |
| `sys_role.role_status` | `tinyint unsigned` | `Integer` |
| `sys_dept.status` | `tinyint unsigned` | `Integer` |
| `leave_info.leave_type` | `tinyint unsigned` | `Integer` |
| `leave_info.approval_status` | `tinyint unsigned` | `Integer` |
| `student.academic_status` | `tinyint unsigned` | `Integer` |
| `teacher.position_status` | `tinyint unsigned` | `Integer` |
| `staff.position_status` | `tinyint unsigned` | `Integer` |
| `dorm_building.building_gender` | `tinyint unsigned` | `Integer` |
| `dorm_building.status` | `tinyint unsigned` | `Integer` |
| `dorm_room.status` | `tinyint unsigned` | `Integer` |
| `dorm_bed.status` | `tinyint unsigned` | `Integer` |
| `dorm_bed_assignment_record.operate_type` | `tinyint unsigned` | `Integer` |

对应 PO、DTO、VO、Query、Java 枚举和常量同步改为 `Integer`。`LeaveInfoQuery` 当前与 PO 类型不一致的问题一并修正。`PositionStatus` 增加明确的整数 `code`，不使用枚举声明顺序推导编码。

实施前必须对各字段执行数据检查，确认不存在空字符串、非数字、负数或大于 255 的值；检查不通过时迁移中止并先完成数据订正，不允许依赖 MySQL 隐式转换吞掉异常值。

## 7. 后端接口设计

沿用当前项目的 `/dict-type`、`/dict-data` 路径和 `Result`、`PageVo` 响应结构。

### 7.1 字典类型

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| `POST` | `/dict-type/pageList` | `system:dict:list` | 分页查询类型，支持名称、编码、状态 |
| `GET` | `/dict-type/{dictId}` | `system:dict:query` | 查询详情 |
| `POST` | `/dict-type` | `system:dict:add` | 新增类型 |
| `PUT` | `/dict-type` | `system:dict:edit` | 修改类型 |
| `DELETE` | `/dict-type/{dictIds}` | `system:dict:remove` | 批量删除类型 |
| `POST` | `/dict-type/refresh-cache` | `system:dict:remove` | 重建全部字典缓存 |
| `GET` | `/dict-type/options` | `system:dict:list` | 管理页面的类型选择项 |

现有 GET + `@RequestBody` 的分页接口调整为 POST，和项目其他分页接口保持一致。

### 7.2 字典数据

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| `POST` | `/dict-data/pageList` | `system:dict:list` | 按类型、标签、状态分页查询 |
| `GET` | `/dict-data/{dictCode}` | `system:dict:query` | 查询详情 |
| `GET` | `/dict-data/type/{dictType}` | 已认证用户 | 获取启用且已排序的业务字典项 |
| `POST` | `/dict-data` | `system:dict:add` | 新增数据项 |
| `PUT` | `/dict-data` | `system:dict:edit` | 修改数据项 |
| `DELETE` | `/dict-data/{dictCodes}` | `system:dict:remove` | 批量删除数据项 |

业务读取接口不要求 `system:dict:query`，否则普通学生、教师无法加载页面选项；它仍需要通过系统认证。类型不存在、类型停用或没有启用项时，成功返回空数组，不抛出“数据不存在”。

## 8. 事务与业务规则

- 新增、修改类型时校验 `dict_type` 全局唯一。
- 删除类型前检查该类型下是否存在数据项；存在时拒绝删除，管理员须先删除数据项。
- 不检测类型或数据项是否被业务字段、页面使用，也不记录使用次数。
- 修改类型编码时，在同一事务内同步更新所属数据项，并使新旧类型缓存同时失效。
- 新增或修改数据项时校验所属类型存在。
- 同一类型的 `dict_value` 必须唯一。
- `dict_value`、`dict_sort`、状态和默认标记必须通过数值范围校验，禁止由字符串隐式转换。
- 修改数据项所属类型时，同时使原类型和新类型缓存失效。
- 将数据项设为启用默认项时，在同一事务内取消该类型其他默认项。
- 批量写操作必须原子执行，任一校验失败则整体回滚。
- 已有 `dictValue` 允许管理员修改，但前端给出历史数据回显风险提示；本期不做引用检测或强制禁止。
- 管理写操作自动填写当前用户名和创建/更新时间，并记录操作日志。

## 9. Redis 缓存设计

缓存键沿用前缀 `sys_dict_type:`，完整格式为 `sys_dict_type:{dictType}`。缓存值只包含类型正常、数据项正常且按 `dict_sort`、`dict_code` 排序的数据。

读取采用 cache-aside：

1. 尝试读取 Redis。
2. 未命中时查询数据库。
3. 将查询结果回填 Redis。
4. 返回结果。

写操作采用精确失效：

- 数据项新增、修改、删除：删除对应类型键。
- 数据项换类型：删除原类型与新类型键。
- 类型改名：删除原类型与新类型键。
- 类型停用或删除：删除对应类型键。
- 手动刷新全部缓存：先通过数据库读取现有类型列表，再逐键删除和重建，不使用 Redis `KEYS` 全量扫描。

字典规模较小，第一期不设置 TTL。Redis 读取、删除或回填失败时记录日志并降级查询数据库，不因 Redis 暂时不可用阻断主要业务页面。数据库仍是唯一事实源。

应用启动时可以尝试预热全部正常类型的缓存，但预热属于可降级操作：Redis 异常或单个类型加载失败时记录日志，不得阻止 Spring Boot 启动。未成功预热的类型在首次业务读取时按 cache-aside 流程加载。

## 10. 前端设计

### 10.1 管理页面

使用现有 `campus-web/src/views/system/dict/index.vue`，实现“类型列表 + 数据项抽屉”，不增加独立字典数据路由。

类型列表支持：

- 名称、编码、状态查询；
- 分页、选择、新增、修改、批量删除；
- 刷新服务端缓存；
- 展示编号、名称、编码、状态、数据项数量、备注、创建时间；
- 点击编码或“数据项”按钮打开抽屉。

数据项抽屉支持：

- 展示当前字典名称和编码；
- 按标签和状态查询；
- 分页、新增、修改、批量删除；
- 编辑标签、编码、排序、默认项、状态、`listClass`、备注；
- 固定 `listClass` 选项和实时预览；
- 修改既有 `dictValue` 时展示风险提示；
- 不显示或编辑 `cssClass`。

### 10.2 通用能力

- `campus-web/src/api/system/dict.js`：封装类型、数据项和业务读取接口。
- `campus-web/src/store/dict.js`：以 `dictType` 为键缓存当前会话数据。
- `campus-web/src/utils/dict.js`：提供 `useDict(...dictTypes)` 和 `getDictLabel()`，输入与返回值均按数值编码处理。
- `campus-web/src/constants/dictTypes.js`：集中维护字典类型常量。
- `campus-web/src/components/DictTag/index.vue`：完成标签回显。

`DictTag` 支持单个数字和数字数组，只使用严格数值比较；不接受英文编码、数字字符串或逗号分隔字符串。没有匹配项时显示原始值。`listClass` 为空时显示普通文本，否则显示对应的 Element Plus 标签。

管理员刷新服务端缓存后，同时清空当前浏览器的 Pinia 字典缓存。某类型的数据项写入成功后清除对应前端缓存，使后续访问重新加载。

### 10.3 首批业务接入

- 用户、学生、教师：性别、用户状态、学籍状态、职位状态。
- 请假：请假类型、审批状态。
- 角色、部门：通用启停状态。
- 宿舍楼栋、房间、床位、分配记录：替换展示标签和筛选选项，不修改提交编码和后端状态机。

菜单类型、是否外链等直接控制系统行为的选项继续使用代码常量。

## 11. 异常处理与降级

- 管理写操作返回明确业务错误，数据库唯一约束异常转换为可理解的重复数据提示。
- 业务读取空数据时返回空数组。
- Redis 不可用时回源数据库；Redis 回填失败不影响本次响应。
- `useDict()` 加载失败时返回空选项并提示用户，页面其他内容继续工作。
- 字典加载期间，依赖字典的表单控件显示加载状态并暂时禁用提交。
- `DictTag` 匹配失败时显示原始编码，避免表格或详情出现空白。

## 12. 数据库迁移与文档同步

按当前数据库版本规范新增迁移脚本，不修改已有历史迁移：

1. 对待迁移字段执行数值范围和异常值前置检查。
2. 增加 `sys_dict_type.status`，类型为 `tinyint unsigned`。
3. 将 `sys_dict_data.dict_value`、`is_default`、`dict_status` 改为 `tinyint unsigned`，增加 `smallint unsigned` 类型的 `dict_sort`。
4. 将首批业务字段改为 `tinyint unsigned`。
5. 修正必要的非空约束。
6. 增加唯一索引和查询索引。
7. 插入首批字典类型和数据项。
8. 本次不自动修改 `sql/v0.1.0/baseline/campus.sql`；由项目负责人在版本发布时按数据库脚本版本规范从已升级环境导出并更新基线。

初始化语句以稳定的 `dict_type`、数值 `dict_value` 作为业务标识，不依赖自增主键建立逻辑关系。当前数据库的两张字典表已经确认为空，不设计旧字典内容迁移、清洗或去重兼容；结构调整后直接插入首批字典。其他业务表的历史编码数值和业务含义保持不变。

迁移脚本必须在注释中列出受影响字段、前置检查和回滚方式。回滚时只能恢复字段类型，不能删除迁移后新增或变更的业务数据；正式执行前应备份相关表结构与数据。

实施时同步更新：

- `docs/versions/v0.1.0/backend.md`
- `docs/versions/v0.1.0/frontend.md`
- `docs/versions/v0.1.0/api-collaboration.md`
- `docs/versions/v0.1.0/development.md`
- 涉及的版本 README 或实施记录

## 13. 测试方案

后端测试覆盖：

- 类型与数据项唯一性；
- 状态过滤和排序；
- 默认项互斥；
- 类型存在数据项时的删除保护；
- 类型编码迁移；
- 数据项换类型；
- 批量操作事务回滚；
- Controller 权限、参数和空数组契约；
- Redis 命中、未命中回填、精确失效；
- 类型改名时清理新旧键；
- Redis 故障降级。

前端引入 Vitest 基础测试能力，覆盖：

- `useDict()` 按需加载和 Pinia 复用；
- 数值编码和数字数组的严格匹配；
- 数字字符串、英文编码和越界编码的拒绝处理；
- `getDictLabel()`；
- `DictTag` 普通文本、标签样式和未匹配回退。

页面及回归验证覆盖：

- 类型和数据项完整 CRUD；
- 类型与数据项启停；
- 样式预览和缓存刷新；
- 用户、学生、教师、请假、角色、部门和宿舍页面；
- 业务请求提交统一为 JSON number，编码数值和业务含义保持不变；
- 完整后端测试、前端测试和生产构建。

## 14. 验收标准

1. 管理员可以完整维护字典类型和数据项。
2. 普通已登录用户可以读取启用字典，但不能调用管理接口。
3. 首批接入页面不再维护重复的硬编码标签映射。
4. 修改标签、排序或样式后，缓存失效并在后续读取中生效。
5. 停用类型或数据项不出现在业务选项中。
6. 历史业务编码数值未匹配时仍显示原始值，不出现空白。
7. Redis 暂时不可用时，字典读取能够回源数据库。
8. 现有业务编码数值、中文含义和后端状态机不发生变化；相关字段的数据类型统一为整数。
9. 不提供 Excel 导出、业务引用检测或使用次数统计。

## 15. 与 RuoYi-Vue3 的关系

本设计与若依保持一致的核心模式包括：

- 字典类型和字典数据分层管理；
- 类型、数据项 CRUD 与缓存刷新；
- Redis 字典缓存；
- 前端按需 `useDict()`；
- 会话级字典缓存；
- `DictTag` 标签回显；
- 类型存在数据项时禁止删除。

本项目适配包括：

- 沿用 `/dict-type`、`/dict-data`、`Result`、`PageVo`；
- 沿用 `dictStatus` 字段名；
- 只采用数据项抽屉，不增加独立路由；
- 不实现 Excel 导出；
- `cssClass` 首期不开放；
- 增加精确缓存失效和 Redis 故障降级要求；
- 明确 Java 枚举、常量与字典展示配置的职责边界。
