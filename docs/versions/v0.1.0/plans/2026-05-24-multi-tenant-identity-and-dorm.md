# Multi-Tenant Identity And Dorm Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 按 OpenSpec 先实现多租户账号身份模型，再把宿舍模块切到身份、租户、当前入住关系和自选/自动分配模型。

**Architecture:** `sys_user` 只保留登录账号；`user_identity` 表示账号在学校租户下的身份；权限从 `sys_user_role` 切到 `sys_identity_role`；宿舍模块使用 `tenant_id`、`identity_id` 和 `dorm_bed_occupancy` 表达租户隔离、操作者身份和学生当前入住关系。

**Tech Stack:** Java 17, Spring Boot 3.4, Spring Security, JWT, Redis, MyBatis-Plus, MyBatis XML, MySQL, JUnit 5.

---

### Task 1: 用户身份模型数据库与实体

**Files:**
- Modify: `campus/src/main/java/com/lcx/campus/domain/po/User.java`
- Create: `campus/src/main/java/com/lcx/campus/domain/po/UserIdentity.java`
- Create: `campus/src/main/java/com/lcx/campus/domain/po/Staff.java`
- Create: `campus/src/main/java/com/lcx/campus/domain/po/IdentityRole.java`
- Modify: `campus/src/main/java/com/lcx/campus/enums/UserType.java`
- Create: `campus/src/main/java/com/lcx/campus/mapper/UserIdentityMapper.java`
- Create: `campus/src/main/java/com/lcx/campus/mapper/StaffMapper.java`
- Create: `campus/src/main/java/com/lcx/campus/mapper/IdentityRoleMapper.java`
- Create: `campus/src/main/resources/mapper/UserIdentityMapper.xml`
- Create: `campus/src/main/resources/mapper/StaffMapper.xml`
- Create: `campus/src/main/resources/mapper/IdentityRoleMapper.xml`
- Create: `sql/v0.0.0/migrations/V20260524_001__multi_tenant_user_identity.sql`
- Test: `campus/src/test/java/com/lcx/campus/domain/UserIdentityModelTest.java`

- [ ] **Step 1: Write failing model test**

Create `UserIdentityModelTest` asserting `User` no longer exposes `userType`, `UserIdentity` has tenant/user type fields, and `Staff` is mapped to `staff`.

- [ ] **Step 2: Run focused test**

Run: `cd campus && mvn -Dtest=UserIdentityModelTest test`
Expected: compilation failure before model changes.

- [ ] **Step 3: Implement entities, enum and mapper skeletons**

Remove `User.userType`, add `UserIdentity`、`Staff`、`IdentityRole` and mapper interfaces/XML.

- [ ] **Step 4: Add SQL migration**

Add tables `user_identity`、`staff`、`sys_identity_role` and alter `sys_user`、`teacher`、`student` for target structure.

- [ ] **Step 5: Run focused test again**

Run: `cd campus && mvn -Dtest=UserIdentityModelTest test`
Expected: pass.

### Task 2: 登录态与权限按身份加载

**Files:**
- Modify: `campus/src/main/java/com/lcx/campus/domain/dto/LoginUser.java`
- Modify: `campus/src/main/java/com/lcx/campus/service/impl/UserDetailsServiceImpl.java`
- Modify: `campus/src/main/java/com/lcx/campus/service/impl/JwtTokenServiceImpl.java`
- Modify: `campus/src/main/java/com/lcx/campus/utils/SecurityUtils.java`
- Modify: `campus/src/main/java/com/lcx/campus/mapper/RoleMapper.java`
- Modify: `campus/src/main/java/com/lcx/campus/mapper/MenuMapper.java`
- Modify: `campus/src/main/resources/mapper/RoleMapper.xml`
- Modify: `campus/src/main/resources/mapper/MenuMapper.xml`
- Modify: `campus/src/main/java/com/lcx/campus/service/IRoleService.java`
- Modify: `campus/src/main/java/com/lcx/campus/service/IMenuService.java`
- Modify: `campus/src/main/java/com/lcx/campus/service/impl/RoleServiceImpl.java`
- Modify: `campus/src/main/java/com/lcx/campus/service/impl/MenuServiceImpl.java`
- Test: `campus/src/test/java/com/lcx/campus/domain/dto/LoginUserIdentityContextTest.java`

- [ ] **Step 1: Write failing login context test**

Verify `LoginUser` exposes `identityId`、`tenantId`、`currentUserType` and `displayName`, and `SecurityUtils` can read them from authentication.

- [ ] **Step 2: Run focused test**

Run: `cd campus && mvn -Dtest=LoginUserIdentityContextTest test`
Expected: failure before code changes.

- [ ] **Step 3: Implement login identity context**

Add fields to `LoginUser`; update constructors and `SecurityUtils` helpers.

- [ ] **Step 4: Switch permission SQL to identity**

Use `sys_identity_role.identity_id` for role/menu permission loading. Keep service method overloads where needed, but current login must load by identity.

- [ ] **Step 5: Run focused test and existing JWT test**

Run: `cd campus && mvn -Dtest=LoginUserIdentityContextTest,JwtTokenServiceImplTest test`
Expected: pass.

### Task 3: 清理 userType 依赖并接入身份上下文

**Files:**
- Modify: `campus/src/main/java/com/lcx/campus/service/impl/DeptServiceImpl.java`
- Modify: `campus/src/main/java/com/lcx/campus/service/impl/StudentServiceImpl.java`
- Modify: `campus/src/main/java/com/lcx/campus/service/impl/LeaveInfoServiceImpl.java`
- Modify: `campus/src/main/java/com/lcx/campus/controller/LeaveInfoController.java`
- Modify: `campus/src/main/java/com/lcx/campus/service/impl/UserServiceImpl.java`
- Modify: `campus/src/main/java/com/lcx/campus/domain/dto/StudentUser.java`
- Modify: `campus/src/main/java/com/lcx/campus/domain/dto/TeacherUser.java`
- Test: `campus/src/test/java/com/lcx/campus/enums/UserTypeTest.java`

- [ ] **Step 1: Write failing enum/context test**

Verify `UserType` contains `STAFF` and code paths should not require `User.getUserType()`.

- [ ] **Step 2: Remove direct `User.getUserType()` usage**

Use `SecurityUtils.getCurrentUserType()` and `SecurityUtils.getTenantId()` for current user context.

- [ ] **Step 3: Run grep guard**

Run: `rg "getUserType\\(|User::getUserType|user_type" campus/src/main/java campus/src/main/resources/mapper`
Expected: no business dependency on `sys_user.user_type`; mapper references only identity user type where applicable.

### Task 4: 宿舍当前入住关系基础改造

**Files:**
- Create: `campus/src/main/java/com/lcx/campus/domain/po/DormBedOccupancy.java`
- Create: `campus/src/main/java/com/lcx/campus/mapper/DormBedOccupancyMapper.java`
- Create: `campus/src/main/resources/mapper/DormBedOccupancyMapper.xml`
- Modify: `campus/src/main/java/com/lcx/campus/domain/po/DormBed.java`
- Modify: `campus/src/main/java/com/lcx/campus/domain/vo/DormBedVo.java`
- Modify: `campus/src/main/resources/mapper/DormBedMapper.xml`
- Modify: `campus/src/main/java/com/lcx/campus/service/impl/DormBedServiceImpl.java`
- Test: `campus/src/test/java/com/lcx/campus/domain/po/DormBedOccupancyTest.java`

- [ ] **Step 1: Write failing occupancy model test**

Verify occupancy has `studentIdentityId`、`studentUserId`、`tenantId`、`bedId`.

- [ ] **Step 2: Implement occupancy mapper and SQL**

Join occupancy for bed views; stop treating `dorm_bed.student_id` as current truth.

- [ ] **Step 3: Update assignment flows**

Assign/self-select inserts occupancy, sets `dorm_bed.status = 1`; checkout deletes occupancy and sets status `0`; change updates occupancy and statuses in one transaction.

### Task 5: 自选规则与自动分配批次

**Files:**
- Create: self-select rule PO/DTO/Mapper/Service classes
- Create: assignment batch PO/DTO/Mapper/Service classes
- Modify: `campus/src/main/java/com/lcx/campus/controller/DormBedController.java`
- Modify: `campus/src/main/java/com/lcx/campus/service/IDormBedService.java`
- Test: dorm service tests for rule status, precheck and rollback

- [ ] **Step 1: Add tests for rule edit restrictions and batch rollback**
- [ ] **Step 2: Implement self-select rule CRUD and student query**
- [ ] **Step 3: Implement auto assignment precheck and execute**
- [ ] **Step 4: Verify focused dorm tests**

### Task 6: Final verification and docs

**Files:**
- Modify: `docs/versions/v0.1.0/backend.md`
- Modify: `docs/versions/v0.1.0/api-collaboration.md`
- Modify: `docs/versions/v0.1.0/development.md`
- Modify: `docs/versions/v0.1.0/dorm-management-design.md`
- Modify: OpenSpec tasks after implementation

- [ ] **Step 1: Run full backend tests**

Run: `cd campus && mvn test`

- [ ] **Step 2: Run OpenSpec validation**

Run: `cmd /c openspec validate refactor-multi-tenant-user-identity --strict`
Run: `cmd /c openspec validate enhance-dorm-bed-assignment --strict`

- [ ] **Step 3: Update docs and task checklists**

Mark completed tasks and document any deliberately deferred implementation.
