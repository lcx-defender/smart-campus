# 宿舍运营权限补齐设计

## 背景

当前宿舍模块的楼栋、房间、床位维护权限已经写入 `sys_menu`，但后端还使用了三个未完整落库的权限标识：

- `dorm:bed:self-select`：学生查询、选择自选床位。
- `dorm:bed:self-config`：宿管开放、关闭学生自选。
- `dorm:bed:assign`：宿管人工分配、批量分配、退宿、调宿。

学生自选属于学生身份的固有业务能力，不应由角色菜单授权。宿管操作属于后台管理能力，应能通过角色管理页面授权。

## 目标

1. 学生自选床位的查询和提交接口不再要求 `dorm:bed:self-select` 菜单权限。
2. 学生接口仍要求登录，并继续由服务层校验当前账号是学生、尚未入住、自选规则范围、床位开放状态和并发锁。
3. 在“公寓管理”菜单下补充 `dorm:bed:self-config` 和 `dorm:bed:assign` 两个按钮权限。
4. 不创建宿管角色，不向任何角色自动绑定权限；由管理员后续在角色管理页面创建角色并授权。

## 后端调整

修改 `DormBedController`：

- 移除 `GET /dorm/bed/self-select/list` 上的 `@PreAuthorize("hasAnyAuthority('dorm:bed:self-select')")`。
- 移除 `POST /dorm/bed/self-select/choose` 上的同一权限注解。
- 保留 `/self-select/open`、`/self-select/close` 的 `dorm:bed:self-config` 权限。
- 保留 `/assign`、`/batchAssign`、`/checkout`、`/change` 的 `dorm:bed:assign` 权限。

不修改 `DormBedServiceImpl.currentStudent()` 及其现有业务校验。项目的 Spring Security 全局配置继续保证接口必须登录；非学生调用时由服务层抛出禁止操作异常。

## 数据库脚本

新增正式增量脚本：

`sql/v0.1.0/migrations/V20260812_002__complete_dorm_operation_permissions.sql`

脚本规则：

- 按 `perms = 'dorm:building:list'` 定位“公寓管理”菜单，不依赖固定 `menu_id`。
- 在该菜单下新增两个 `F` 类型按钮：
  - “自选开放配置”，`dorm:bed:self-config`
  - “床位分配管理”，`dorm:bed:assign`
- 使用 `INSERT ... SELECT ... WHERE NOT EXISTS` 防止重复执行产生重复权限。
- 如果无法定位“公寓管理”菜单，脚本不得把按钮挂到根目录；执行前预检必须确认父菜单恰好一条。
- 不新增 `dorm:bed:self-select` 权限菜单。
- 不修改 `sys_role`、`sys_role_menu`、`sys_identity_role`。

## 角色授权建议

管理员后续可自行创建 `dorm_manager` 等宿管角色，并按实际职责选择：

- 宿舍资源维护：现有 `dorm:building:*`、`dorm:room:*`、`dorm:bed:*` 权限。
- 自选开放管理：`dorm:bed:self-config`。
- 入住流转管理：`dorm:bed:assign`。
- 记录查看：`dorm:bed:record:list`。
- 规则及批次：现有 `dorm:self-select-rule:*`、`dorm:assignment:*`。

## 测试与验收

1. Controller 契约测试确认两个学生自选接口不含 `@PreAuthorize`。
2. Controller 契约测试确认宿管操作接口仍分别要求 `self-config`、`assign`。
3. SQL 契约测试确认新增两个权限、父菜单动态定位、幂等插入且未写入角色绑定表。
4. 执行增量脚本后查询 `sys_menu`，确认两个权限各一条、父节点均为“公寓管理”。
5. 后端全量测试通过。

## 不在本次范围

- 创建宿管角色或宿管身份类型。
- 自动向现有角色授权。
- 新增独立“宿舍运营”前端页面。
- 修改学生自选业务规则、床位分配流程或数据模型。
