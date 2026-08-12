# 全平台数据字典实施说明

## 目标与边界

本轮基于项目既有编码实现全平台统一数据字典，覆盖字典类型、字典数据、业务读取、缓存、前端复用及存量页面接入。

- 字典项只新增“编码—中文标签—样式—排序”映射，不改变业务枚举编码。
- `dict_value` 与 Java 枚举 `code`、业务表字段、接口字段统一使用数值类型；当前取值范围为 `0~255`。
- `MALE`、`ACTIVE` 等英文常量名以及中英文标签均不得作为 `dict_value`；面向中国高校的默认标签使用中文。
- `list_class` 对应 Element Plus 标签样式，可选 `primary`、`success`、`info`、`warning`、`danger`；未配置时使用默认样式。
- 不引入 `css_class` 自定义 CSS 类，不实现字典类型或字典数据 Excel 导出，不统计字典项使用次数。

## 数据模型

字典类型由 `sys_dict_type` 保存，核心字段为 `dict_id`、`dict_name`、`dict_type`、`status`、`remark`。

字典数据由 `sys_dict_data` 保存，核心字段为：

| 字段 | 类型约束 | 说明 |
| --- | --- | --- |
| `dict_code` | `BIGINT` | 字典数据主键 |
| `dict_sort` | `0~65535` | 同类型内排序 |
| `dict_label` | 中文字符串 | 页面展示标签 |
| `dict_value` | `TINYINT UNSIGNED` | 与枚举 `code` 和业务字段一致的数值编码 |
| `dict_type` | 小写字母、数字、下划线 | 字典类型编码 |
| `list_class` | 受限字符串 | 标签样式 |
| `is_default` | `0/1` | 默认项标记 |
| `status` | `0/1` | 启用、停用 |

同一 `dict_type` 下 `dict_value` 唯一。字典类型编码必须匹配 `^[a-z][a-z0-9_]*$`。

## 内置字典

迁移脚本初始化以下 11 类字典，并与现有 Java 枚举和业务字段保持一致：

- `sys_normal_disable`
- `sys_user_sex`
- `sys_user_status`
- `campus_leave_type`
- `campus_approval_status`
- `campus_academic_status`
- `campus_position_status`
- `dorm_building_gender`
- `dorm_resource_status`
- `dorm_bed_status`
- `dorm_assignment_operate_type`

正式增量脚本为 `sql/v0.1.0/migrations/V20260812_001__numeric_data_dictionary.sql`。已通过 MySQL MCP 确认当前 `campus` 库的 `sys_dict_type`、`sys_dict_data` 均为空表，因此脚本不迁移、清洗或兼容旧字典内容，完成结构调整后直接初始化首批字典。执行前仍必须确认其他业务字段不存在无法转换为数值或超出 `0~255` 的历史值。

## 后端接口

管理接口要求相应的 `system:dict:*` 权限：

- `POST /dict-type/pageList`
- `GET /dict-type/{dictId}`
- `GET /dict-type/options`
- `POST /dict-type`
- `PUT /dict-type`
- `DELETE /dict-type/{dictIds}`
- `POST /dict-type/refresh-cache`
- `POST /dict-data/pageList`
- `GET /dict-data/{dictCode}`
- `POST /dict-data`
- `PUT /dict-data`
- `DELETE /dict-data/{dictCodes}`

已认证业务页面通过 `GET /dict-data/type/{dictType}` 获取启用项。该接口不要求字典管理权限，返回项包含数值 `value`、中文 `label`、`listClass` 和 `defaultOption`。

## 缓存一致性与降级

Redis 键采用 `sys_dict:{dictType}`。业务读取优先访问 Redis；未命中或 Redis 异常时回源数据库，并尽力回填缓存。字典类型或字典数据写入成功后按类型清理缓存；手工刷新缓存会清理全部已知字典类型并重新加载。Redis 故障不阻断数据库读取和字典管理事务。

## 前端使用

- 字典类型常量集中在 `campus-web/src/constants/dictTypes.js`。
- 页面通过 `useDict(DICT_TYPES.xxx)` 获取数值选项。
- 标签展示统一使用 `DictTag`；只需文本时使用 `getDictLabel`。
- Pinia 字典缓存仅保存当前前端会话数据，管理页面完成增删改或刷新缓存后会清理对应前端缓存。
- 表单选项必须使用 `:value="item.value"`，不得将数值编码重新转换为字符串提交。

已接入页面包括用户、角色、部门、学生、教师、请假、公寓管理和宿舍分配记录。

## 后续新增字典约束

1. 先定义或确认 Java 枚举的数值 `code`，再设计数据库字典项；两者必须完全一致。
2. 业务表字段使用与编码范围相匹配的数值类型，接口 DTO、PO、VO 使用 `Integer` 等数值类型。
3. 在正式迁移脚本中新增类型和中文标签，不直接修改已合入迁移脚本。
4. 在 `DICT_TYPES` 注册类型，业务页面使用通用字典能力，不再维护局部硬编码映射。
5. 为枚举—字典一致性、接口契约和关键页面接入补充自动化测试。
