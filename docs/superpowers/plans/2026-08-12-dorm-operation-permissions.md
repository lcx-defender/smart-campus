# 宿舍运营权限补齐实施计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 学生自选床位不再依赖菜单权限，同时在“公寓管理”下补齐宿管可授权的自选配置和床位分配权限。

**Architecture:** Spring Security 继续提供登录认证，`DormBedServiceImpl.currentStudent()` 负责学生身份和业务状态校验。`sys_menu` 只保存后台管理能力，通过稳定 `perms` 动态定位父菜单并幂等新增两个按钮权限。

**Tech Stack:** Java 17、Spring Boot、Spring Security、JUnit 5、MySQL 8.4、SQL 增量迁移。

## 全局约束

- 不创建宿管角色，不修改 `sys_role`、`sys_role_menu`、`sys_identity_role`。
- 不创建 `dorm:bed:self-select` 菜单权限。
- 两个宿管权限都挂在 `dorm:building:list` 对应的“公寓管理”菜单下。
- 增量脚本遵守 `docs/sql-standards.md` 和 `docs/database-script-versioning.md`。

---

### Task 1: 学生自选接口权限契约

**Files:**
- Modify: `campus/src/main/java/com/lcx/campus/controller/DormBedController.java`
- Modify: `campus/src/test/java/com/lcx/campus/controller/DormBedControllerTest.java`

**Interfaces:**
- Produces: `GET /dorm/bed/self-select/list` 和 `POST /dorm/bed/self-select/choose` 无菜单权限注解。
- Preserves: `self-config` 和 `assign` 接口权限注解。

- [ ] **Step 1: 写失败契约测试**

读取 Controller 源码，按方法片段断言 `selfSelectList` 和 `selfSelect` 不包含 `dorm:bed:self-select`，并断言宿管方法仍包含 `dorm:bed:self-config` 或 `dorm:bed:assign`。

- [ ] **Step 2: 运行测试确认失败**

Run: `cd campus && mvn.cmd "-Dtest=DormBedControllerTest" test`

Expected: FAIL，原因为学生自选方法仍带 `dorm:bed:self-select`。

- [ ] **Step 3: 最小实现**

仅删除两个学生自选方法上的 `@PreAuthorize`，不修改服务层。

- [ ] **Step 4: 运行测试确认通过**

Run: `cd campus && mvn.cmd "-Dtest=DormBedControllerTest" test`

Expected: PASS。

### Task 2: 宿管按钮权限增量脚本

**Files:**
- Create: `sql/v0.1.0/migrations/V20260812_002__complete_dorm_operation_permissions.sql`
- Create: `campus/src/test/java/com/lcx/campus/database/DormOperationPermissionMigrationContractTest.java`
- Modify: `docs/versions/v0.1.0/api-collaboration.md`
- Modify: `docs/versions/v0.1.0/backend.md`
- Modify: `docs/versions/v0.1.0/development.md`
- Modify: `sql/README.md`

**Interfaces:**
- Produces: `sys_menu.perms = dorm:bed:self-config` 和 `dorm:bed:assign`。
- Parent contract: `sys_menu.perms = dorm:building:list`。

- [ ] **Step 1: 写失败 SQL 契约测试**

断言脚本包含两个新权限、`WHERE NOT EXISTS`、动态父菜单定位，且不包含 `dorm:bed:self-select`、`sys_role_menu`、`sys_identity_role`。

- [ ] **Step 2: 运行测试确认失败**

Run: `cd campus && mvn.cmd "-Dtest=DormOperationPermissionMigrationContractTest" test`

Expected: FAIL，原因为增量脚本尚未存在。

- [ ] **Step 3: 编写最小幂等脚本**

先查询 `dorm:building:list` 父菜单数量，再以 `INSERT ... SELECT parent.menu_id ... WHERE NOT EXISTS (...)` 插入两个 `F` 类型按钮。

- [ ] **Step 4: 更新中文文档**

明确学生自选不走菜单授权，宿管角色由管理员自行创建和授权。

- [ ] **Step 5: 运行契约和全量测试**

Run: `cd campus && mvn.cmd test`

Expected: BUILD SUCCESS，0 failures。

- [ ] **Step 6: 执行数据库脚本并验收**

通过 MySQL MCP 先确认 `dorm:building:list` 恰好一条，再执行脚本；验收两个新权限各一条且父菜单正确。

- [ ] **Step 7: 提交**

```bash
git add campus/src/main/java/com/lcx/campus/controller/DormBedController.java campus/src/test/java/com/lcx/campus/controller/DormBedControllerTest.java campus/src/test/java/com/lcx/campus/database/DormOperationPermissionMigrationContractTest.java sql/v0.1.0/migrations/V20260812_002__complete_dorm_operation_permissions.sql docs/versions/v0.1.0/api-collaboration.md docs/versions/v0.1.0/backend.md docs/versions/v0.1.0/development.md sql/README.md
git commit -m "feat: 补齐宿舍运营授权能力"
```
