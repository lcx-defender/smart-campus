# 智慧校园数据字典完善 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 完成全平台统一的数值型数据字典管理、缓存、前端通用组件和首批业务页面接入，同时保持既有编码数值及业务语义不变。

**Architecture:** MySQL 的 `sys_dict_type`、`sys_dict_data` 是事实源，Redis 按 `dictType` 缓存启用项，Pinia 缓存当前浏览器会话已加载的字典。字典编码从数据库、Java 枚举、接口到前端统一为数值；Java 枚举和常量继续负责业务规则，字典仅负责选项、中文标签、排序和展示样式。

**Tech Stack:** Java 17、Spring Boot 3.4.2、Spring Security、MyBatis-Plus/MyBatis XML、MySQL 8、Redis、JUnit 5、Mockito、Vue 3.5、Vite 6、Pinia 3、Element Plus、Vitest、Vue Test Utils。

## Global Constraints

- 工作区根目录固定为 `E:/project/smart-campus`，代码路径按 `campus/...`、`campus-web/...` 表述。
- 所有项目说明、设计、变更记录和交接文档使用中文。
- 遵守 `docs/java-coding-standards.md`、`docs/sql-standards.md`、`docs/database-script-versioning.md`。
- 数据字典全平台统一，不增加 `tenantId`，普通已认证用户可以读取启用项，管理操作仍使用 `system:dict:*` 权限。
- `dict_value` 只允许 `0–255` 的整数；MySQL 使用 `tinyint unsigned`，Java 使用 `Integer`，JSON 使用 number。
- Java 枚举常量名使用英文，`code` 使用 `Integer`，说明和 `dict_label` 使用中文；禁止持久化 `ordinal()`。
- `dict_sort` 使用 `smallint unsigned`；`status`、`dict_status`、`is_default` 使用 `tinyint unsigned`。
- `list_class` 只允许空值、`primary`、`success`、`info`、`warning`、`danger`；`css_class` 首期保留但不开放编辑。
- 不实现 Excel 导出、租户字典、业务引用检测、使用次数、版本审批或历史回滚。
- 不自动修改 `sql/v0.1.0/baseline/campus.sql`；正式变更只新增迁移脚本，版本发布时由项目负责人导出基线。
- 工作区已有未提交改动。每个任务执行前先运行 `git status --short` 和针对目标文件的 `git diff`，不得覆盖或提交无关改动。
- 全程采用 TDD；每个任务完成独立验证后只提交该任务列出的文件。

---

## File Structure

### 数据库与契约测试

- Create: `sql/v0.1.0/migrations/V20260812_001__numeric_data_dictionary.sql`：字段类型统一、索引和首批字典初始化。
- Create: `campus/src/test/java/com/lcx/campus/database/DataDictionaryMigrationContractTest.java`：迁移脚本结构、编码范围和非字符串值契约。

### 后端数值模型

- Modify: `campus/src/main/java/com/lcx/campus/domain/po/DictType.java`：增加整数状态。
- Modify: `campus/src/main/java/com/lcx/campus/domain/po/DictData.java`：整数值、排序、状态和默认标记。
- Modify: `campus/src/main/java/com/lcx/campus/enums/DictStatus.java`、`SexType.java`、`UserStatus.java`、`LeaveType.java`、`ApprovalStatus.java`、`PositionStatus.java`、`DeptStatus.java`：统一 `Integer code`。
- Modify: `campus/src/main/java/com/lcx/campus/constant/DormConstants.java`：首批接入状态常量统一为 `Integer`。
- Modify: 首批业务 PO、DTO、VO、Query：统一数值字段类型，包括角色和部门启停状态。
- Create: `campus/src/test/java/com/lcx/campus/domain/DataDictionaryNumericModelTest.java`：字段与枚举类型契约。

### 后端字典模块

- Create: `campus/src/main/java/com/lcx/campus/domain/dto/DictTypeSaveDto.java`：类型写入参数。
- Create: `campus/src/main/java/com/lcx/campus/domain/dto/DictDataSaveDto.java`：数据项写入参数。
- Create: `campus/src/main/java/com/lcx/campus/domain/vo/DictOptionVo.java`：业务读取精简结构。
- Create: `campus/src/main/java/com/lcx/campus/domain/vo/DictTypeVo.java`：类型列表及数据项数量。
- Create: `campus/src/main/java/com/lcx/campus/service/DictCacheService.java`：Redis 单一职责边界。
- Modify: 字典 Mapper、Service、Controller 及 XML：完整 CRUD、事务、缓存和权限。
- Create: 字典缓存、Service、Controller 测试。

### 前端字典基础设施

- Create: `campus-web/src/api/system/dict.js`：字典 API。
- Create: `campus-web/src/constants/dictTypes.js`：字典类型常量。
- Create: `campus-web/src/store/dict.js`：Pinia 会话缓存。
- Create: `campus-web/src/utils/dict.js`：`useDict()`、`getDictLabel()`。
- Create: `campus-web/src/components/DictTag/index.vue`：数值字典回显。
- Modify: `campus-web/package.json`、`campus-web/package-lock.json`、`campus-web/vite.config.js`：Vitest 测试能力。
- Create: `campus-web/src/test/setup.js` 及字典相关测试。

### 前端管理与业务接入

- Modify: `campus-web/src/views/system/dict/index.vue`：类型列表。
- Create: `campus-web/src/views/system/dict/DictTypeDialog.vue`：类型编辑。
- Create: `campus-web/src/views/system/dict/DictDataDrawer.vue`：数据项管理。
- Modify: 用户、角色、部门、学生、教师、请假及宿舍相关页面：删除首批硬编码映射。

### 文档

- Modify: `docs/versions/v0.1.0/backend.md`
- Modify: `docs/versions/v0.1.0/frontend.md`
- Modify: `docs/versions/v0.1.0/api-collaboration.md`
- Modify: `docs/versions/v0.1.0/development.md`
- Modify: `docs/versions/v0.1.0/README.md`
- Create: `docs/versions/v0.1.0/data-dictionary-implementation.md`
- Modify: `docs/README.md`

---

### Task 1: 建立数值型字典数据库迁移契约

**Files:**
- Create: `campus/src/test/java/com/lcx/campus/database/DataDictionaryMigrationContractTest.java`
- Create: `sql/v0.1.0/migrations/V20260812_001__numeric_data_dictionary.sql`

**Interfaces:**
- Produces: `sys_dict_type.status tinyint unsigned`。
- Produces: `sys_dict_data.dict_value tinyint unsigned`、`dict_sort smallint unsigned`、`is_default tinyint unsigned`、`dict_status tinyint unsigned`。
- Produces: 首批业务字段的 `tinyint unsigned` 类型和首批字典初始化数据。

- [ ] **Step 1: 编写迁移脚本契约失败测试**

创建测试，读取项目根目录下的迁移脚本并断言关键结构：

```java
class DataDictionaryMigrationContractTest {
    private static final Path MIGRATION = Path.of("..", "sql", "v0.1.0", "migrations",
            "V20260812_001__numeric_data_dictionary.sql");

    @Test
    void migrationUsesNumericDictionaryValuesAndBusinessFields() throws IOException {
        String sql = Files.readString(MIGRATION, StandardCharsets.UTF_8).toLowerCase(Locale.ROOT);
        assertTrue(sql.contains("dict_value tinyint unsigned"));
        assertTrue(sql.contains("dict_sort smallint unsigned"));
        assertTrue(sql.contains("is_default tinyint unsigned"));
        assertTrue(sql.contains("dict_status tinyint unsigned"));
        assertTrue(sql.contains("modify column sex tinyint unsigned"));
        assertTrue(sql.contains("modify column approval_status tinyint unsigned"));
        assertFalse(sql.matches("(?s).*insert into sys_dict_data.*'male'.*"));
    }
}
```

- [ ] **Step 2: 运行测试确认因迁移脚本缺失而失败**

Run: `./mvnw.cmd -Dtest=DataDictionaryMigrationContractTest test` in `campus`

Expected: FAIL，提示 `V20260812_001__numeric_data_dictionary.sql` 不存在。

- [ ] **Step 3: 编写迁移脚本**

脚本必须依次包含：

1. 用 `SELECT` 输出以下异常行，执行者必须确认全部为 0 后才继续执行 `ALTER TABLE`：空字符串、非数字、负数、大于 255。
2. 修改 `sys_dict_type`、`sys_dict_data` 和首批业务字段类型。
3. 建立 `uk_sys_dict_data_type_value`、`idx_sys_dict_data_query`。
4. 通过 `dict_type`、数值 `dict_value` 写入首批类型和数据项；不显式指定自增主键。
5. 在文件头写明影响范围、执行前备份要求和字段类型回滚 SQL；回滚说明不得删除业务数据。

字典数据插入采用如下形式：

```sql
INSERT INTO sys_dict_type (dict_name, dict_type, status, create_by, create_time, remark)
SELECT '用户性别', 'sys_user_sex', 1, 'system', NOW(), '用户性别数值字典'
WHERE NOT EXISTS (SELECT 1 FROM sys_dict_type WHERE dict_type = 'sys_user_sex');

INSERT INTO sys_dict_data
    (dict_sort, dict_label, dict_value, dict_type, list_class, is_default,
     dict_status, create_by, create_time, remark)
SELECT 1, '男', 0, 'sys_user_sex', 'primary', 1, 1, 'system', NOW(), '编码与 SexType.MALE 对齐'
WHERE NOT EXISTS (
    SELECT 1 FROM sys_dict_data WHERE dict_type = 'sys_user_sex' AND dict_value = 0
);
```

- [ ] **Step 4: 扩充契约测试覆盖全部目标字段和初始化字典**

断言 11 个 `dict_type` 均在脚本中出现，并断言脚本没有修改 `sql/v0.1.0/baseline/campus.sql`。

- [ ] **Step 5: 运行迁移契约测试**

Run: `./mvnw.cmd -Dtest=DataDictionaryMigrationContractTest test` in `campus`

Expected: PASS。

- [ ] **Step 6: 提交数据库迁移契约**

```bash
git add campus/src/test/java/com/lcx/campus/database/DataDictionaryMigrationContractTest.java sql/v0.1.0/migrations/V20260812_001__numeric_data_dictionary.sql
git commit -m "feat: 增加数值型数据字典迁移"
```

---

### Task 2: 统一字典、枚举和首批业务字段类型

**Files:**
- Modify: `campus/src/main/java/com/lcx/campus/domain/po/DictType.java`
- Modify: `campus/src/main/java/com/lcx/campus/domain/po/DictData.java`
- Modify: `campus/src/main/java/com/lcx/campus/enums/DictStatus.java`
- Modify: `campus/src/main/java/com/lcx/campus/enums/SexType.java`
- Modify: `campus/src/main/java/com/lcx/campus/enums/UserStatus.java`
- Modify: `campus/src/main/java/com/lcx/campus/enums/LeaveType.java`
- Modify: `campus/src/main/java/com/lcx/campus/enums/ApprovalStatus.java`
- Modify: `campus/src/main/java/com/lcx/campus/enums/PositionStatus.java`
- Modify: `campus/src/main/java/com/lcx/campus/enums/DeptStatus.java`
- Modify: `campus/src/main/java/com/lcx/campus/domain/po/User.java`
- Modify: `campus/src/main/java/com/lcx/campus/domain/po/Role.java`
- Modify: `campus/src/main/java/com/lcx/campus/domain/po/Dept.java`
- Modify: `campus/src/main/java/com/lcx/campus/domain/po/LeaveInfo.java`
- Modify: `campus/src/main/java/com/lcx/campus/domain/po/Student.java`
- Modify: `campus/src/main/java/com/lcx/campus/domain/po/Teacher.java`
- Modify: `campus/src/main/java/com/lcx/campus/domain/po/Staff.java`
- Modify: `campus/src/main/java/com/lcx/campus/domain/po/DormBuilding.java`
- Modify: `campus/src/main/java/com/lcx/campus/domain/po/DormRoom.java`
- Modify: `campus/src/main/java/com/lcx/campus/domain/po/DormBed.java`
- Modify: `campus/src/main/java/com/lcx/campus/domain/po/DormBedAssignmentRecord.java`
- Modify: `campus/src/main/java/com/lcx/campus/domain/dto/StudentUser.java`
- Modify: `campus/src/main/java/com/lcx/campus/domain/dto/TeacherUser.java`
- Modify: `campus/src/main/java/com/lcx/campus/domain/dto/StaffUserDto.java`
- Modify: `campus/src/main/java/com/lcx/campus/domain/query/PersonUserQuery.java`
- Modify: `campus/src/main/java/com/lcx/campus/domain/query/UserQuery.java`
- Modify: `campus/src/main/java/com/lcx/campus/domain/query/LeaveInfoQuery.java`
- Modify: `campus/src/main/java/com/lcx/campus/domain/query/StudentUserQuery.java`
- Modify: `campus/src/main/java/com/lcx/campus/domain/query/TeacherQuery.java`
- Modify: `campus/src/main/java/com/lcx/campus/domain/query/TeacherUserQuery.java`
- Modify: `campus/src/main/java/com/lcx/campus/domain/query/StaffQuery.java`
- Modify: `campus/src/main/java/com/lcx/campus/domain/query/DormBuildingQuery.java`
- Modify: `campus/src/main/java/com/lcx/campus/domain/query/DormRoomQuery.java`
- Modify: `campus/src/main/java/com/lcx/campus/domain/query/DormBedQuery.java`
- Modify: `campus/src/main/java/com/lcx/campus/domain/query/DormBedAssignmentRecordQuery.java`
- Modify: `campus/src/main/java/com/lcx/campus/domain/vo/DormBedVo.java`
- Modify: `campus/src/main/java/com/lcx/campus/domain/vo/DormRoomVo.java`
- Modify: `campus/src/main/java/com/lcx/campus/domain/vo/DormBedAssignmentRecordVo.java`
- Modify: `campus/src/main/java/com/lcx/campus/constant/DormConstants.java`
- Modify: `campus/src/main/java/com/lcx/campus/controller/LeaveInfoController.java`
- Modify: `campus/src/main/java/com/lcx/campus/controller/UserController.java`
- Modify: `campus/src/main/java/com/lcx/campus/service/impl/DeptServiceImpl.java`
- Modify: `campus/src/main/java/com/lcx/campus/service/impl/DormAssignmentBatchServiceImpl.java`
- Modify: `campus/src/main/java/com/lcx/campus/service/impl/DormBedServiceImpl.java`
- Modify: `campus/src/main/java/com/lcx/campus/service/impl/DormBuildingServiceImpl.java`
- Modify: `campus/src/main/java/com/lcx/campus/service/impl/DormRoomServiceImpl.java`
- Modify: `campus/src/main/java/com/lcx/campus/service/impl/LeaveInfoServiceImpl.java`
- Modify: `campus/src/main/java/com/lcx/campus/service/impl/UserDetailsServiceImpl.java`
- Create: `campus/src/test/java/com/lcx/campus/domain/DataDictionaryNumericModelTest.java`
- Create: `campus/src/test/java/com/lcx/campus/domain/BusinessDictionaryFieldTypeTest.java`

**Interfaces:**
- Produces: 所有参与字典枚举的 `Integer getCode()`。
- Produces: `DictData.dictValue`、`dictSort`、`isDefault`、`dictStatus` 均为 `Integer`。
- Produces: `DictType.status` 为 `Integer`。
- Produces: 首批业务字段从数据库映射到 JSON 全程为 number。

- [ ] **Step 1: 编写反射契约测试**

```java
@Test
void dictionaryModelsUseIntegerCodes() throws Exception {
    assertEquals(Integer.class, DictData.class.getDeclaredField("dictValue").getType());
    assertEquals(Integer.class, DictData.class.getDeclaredField("dictSort").getType());
    assertEquals(Integer.class, DictData.class.getDeclaredField("isDefault").getType());
    assertEquals(Integer.class, DictType.class.getDeclaredField("status").getType());
    assertEquals(0, SexType.MALE.getCode());
    assertEquals(1, ApprovalStatus.APPROVED.getCode());
    assertEquals(0, PositionStatus.ON_JOB.getCode());
    assertEquals(Integer.class, User.class.getDeclaredField("sex").getType());
    assertEquals(Integer.class, Role.class.getDeclaredField("roleStatus").getType());
    assertEquals(Integer.class, Dept.class.getDeclaredField("status").getType());
    assertEquals(Integer.class, LeaveInfo.class.getDeclaredField("leaveType").getType());
    assertEquals(Integer.class, DormBed.class.getDeclaredField("status").getType());
}
```

- [ ] **Step 2: 运行测试确认当前字符串字段和缺失编码导致失败**

Run: `./mvnw.cmd -Dtest=DataDictionaryNumericModelTest test` in `campus`

Expected: FAIL，至少包含 `DictData.dictValue` 类型错误、`PositionStatus.getCode()` 不存在及业务字段仍为 `String`。

- [ ] **Step 3: 最小化修改字典实体**

为 `DictData` 增加 `Integer dictSort`，将 `dictValue`、`isDefault`、`dictStatus` 改为 `Integer`；为 `DictType` 增加 `Integer status`。同时将设计列出的业务字段、角色状态和部门状态改为 `Integer`。使用 Jakarta Validation 约束数值范围：

```java
@NotNull(message = "字典键值不能为空")
@Min(value = 0, message = "字典键值不能小于0")
@Max(value = 255, message = "字典键值不能大于255")
private Integer dictValue;
```

- [ ] **Step 4: 统一枚举结构**

所有参与字典的枚举采用显式整数编码：

```java
public enum PositionStatus {
    ON_JOB(0, "在职"),
    SUSPENSION(1, "停职"),
    LEAVE(2, "离职");

    private final Integer code;
    private final String description;
}
```

保持现有数值和业务判断含义；只改变 `code` 类型及必要的访问器，不使用 `ordinal()`。

- [ ] **Step 5: 修复全部调用点并保持可编译**

将 `DormConstants.STATUS_NORMAL`、`BED_STATUS_FREE` 等首批接入常量改为 `Integer`，但保留 `ASSIGNMENT_BATCH_STATUS_SUCCESS` 为 `String`。角色、部门状态保持当前实际语义：`1` 正常、`0` 停用。将字符串比较改为可空安全的整数比较：

```java
if (Objects.equals(UserStatus.DISABLE.getCode(), user.getUserStatus())) {
    throw new ForbiddenOperationException("用户已被封禁");
}
```

不得使用 `==` 比较可空的 `Integer`，不得在业务链路使用 `Integer.parseInt()` 反复转换。

- [ ] **Step 6: 运行模型测试和相关既有测试**

Run: `./mvnw.cmd -Dtest=DataDictionaryNumericModelTest,BusinessDictionaryFieldTypeTest,TeacherUserValidationTest,DormBedControllerTest,DormRoomControllerTest,DormBuildingControllerTest,ControllerMessageContractTest test` in `campus`

Expected: PASS。

- [ ] **Step 7: 提交完整数值模型修改**

```bash
git add campus/src/main/java/com/lcx/campus/domain campus/src/main/java/com/lcx/campus/enums campus/src/main/java/com/lcx/campus/constant/DormConstants.java campus/src/main/java/com/lcx/campus/controller/LeaveInfoController.java campus/src/main/java/com/lcx/campus/controller/UserController.java campus/src/main/java/com/lcx/campus/service/impl/DeptServiceImpl.java campus/src/main/java/com/lcx/campus/service/impl/DormAssignmentBatchServiceImpl.java campus/src/main/java/com/lcx/campus/service/impl/DormBedServiceImpl.java campus/src/main/java/com/lcx/campus/service/impl/DormBuildingServiceImpl.java campus/src/main/java/com/lcx/campus/service/impl/DormRoomServiceImpl.java campus/src/main/java/com/lcx/campus/service/impl/LeaveInfoServiceImpl.java campus/src/main/java/com/lcx/campus/service/impl/UserDetailsServiceImpl.java campus/src/test/java/com/lcx/campus/domain/DataDictionaryNumericModelTest.java campus/src/test/java/com/lcx/campus/domain/BusinessDictionaryFieldTypeTest.java
git commit -m "refactor: 统一业务字典数值模型"
```

---

### Task 3: 建立字典 DTO、VO 和 Mapper 查询契约

**Files:**
- Create: `campus/src/main/java/com/lcx/campus/domain/dto/DictTypeSaveDto.java`
- Create: `campus/src/main/java/com/lcx/campus/domain/dto/DictDataSaveDto.java`
- Create: `campus/src/main/java/com/lcx/campus/domain/vo/DictOptionVo.java`
- Create: `campus/src/main/java/com/lcx/campus/domain/vo/DictTypeVo.java`
- Modify: `campus/src/main/java/com/lcx/campus/domain/query/DictTypeQuery.java`
- Modify: `campus/src/main/java/com/lcx/campus/domain/query/DictDataQuery.java`
- Modify: `campus/src/main/java/com/lcx/campus/mapper/DictTypeMapper.java`
- Modify: `campus/src/main/java/com/lcx/campus/mapper/DictDataMapper.java`
- Modify: `campus/src/main/resources/mapper/DictTypeMapper.xml`
- Modify: `campus/src/main/resources/mapper/DictDataMapper.xml`
- Create: `campus/src/test/java/com/lcx/campus/mapper/DictMapperContractTest.java`

**Interfaces:**
- Produces: `Page<DictTypeVo> selectTypePage(Page<DictTypeVo>, DictTypeQuery)`。
- Produces: `List<DictOptionVo> selectEnabledOptions(String dictType)`。
- Produces: `long countByDictType(String dictType)`。

- [ ] **Step 1: 编写 DTO 验证与 Mapper XML 契约测试**

测试保存 DTO 拒绝 `dictValue=256`，并检查 XML 显式选择字段、按 `dict_sort, dict_code` 排序、类型列表返回 `dataCount`。

- [ ] **Step 2: 运行测试确认 DTO/VO 和 Mapper 方法不存在**

Run: `./mvnw.cmd -Dtest=DictMapperContractTest test` in `campus`

Expected: FAIL。

- [ ] **Step 3: 创建保存 DTO 和返回 VO**

`DictOptionVo` 固定为：

```java
public class DictOptionVo {
    private Integer value;
    private String label;
    private String listClass;
    private boolean defaultOption;
}
```

写入 DTO 不暴露 `createBy`、`createTime`、`updateBy`、`updateTime`、`cssClass`。

- [ ] **Step 4: 实现 Mapper 查询**

业务选项 SQL 必须同时检查类型和数据项为启用状态：

```sql
SELECT d.dict_value AS value,
       d.dict_label AS label,
       d.list_class AS listClass,
       CASE WHEN d.is_default = 1 THEN TRUE ELSE FALSE END AS defaultOption
FROM sys_dict_data d
JOIN sys_dict_type t ON t.dict_type = d.dict_type
WHERE d.dict_type = #{dictType}
  AND t.status = 1
  AND d.dict_status = 1
ORDER BY d.dict_sort ASC, d.dict_code ASC
```

- [ ] **Step 5: 运行 Mapper 契约测试**

Run: `./mvnw.cmd -Dtest=DictMapperContractTest test` in `campus`

Expected: PASS。

- [ ] **Step 6: 提交 DTO、VO 和 Mapper 契约**

```bash
git add campus/src/main/java/com/lcx/campus/domain/dto/DictTypeSaveDto.java campus/src/main/java/com/lcx/campus/domain/dto/DictDataSaveDto.java campus/src/main/java/com/lcx/campus/domain/vo/DictOptionVo.java campus/src/main/java/com/lcx/campus/domain/vo/DictTypeVo.java campus/src/main/java/com/lcx/campus/domain/query/DictTypeQuery.java campus/src/main/java/com/lcx/campus/domain/query/DictDataQuery.java campus/src/main/java/com/lcx/campus/mapper/DictTypeMapper.java campus/src/main/java/com/lcx/campus/mapper/DictDataMapper.java campus/src/main/resources/mapper/DictTypeMapper.xml campus/src/main/resources/mapper/DictDataMapper.xml campus/src/test/java/com/lcx/campus/mapper/DictMapperContractTest.java
git commit -m "feat: 定义字典接口数据契约"
```

---

### Task 4: 封装可降级的 Redis 字典缓存

**Files:**
- Create: `campus/src/main/java/com/lcx/campus/service/DictCacheService.java`
- Modify: `campus/src/main/java/com/lcx/campus/constant/RedisConstants.java`
- Create: `campus/src/test/java/com/lcx/campus/service/DictCacheServiceTest.java`

**Interfaces:**
- Consumes: `DictOptionVo`。
- Produces: `Optional<List<DictOptionVo>> get(String dictType)`。
- Produces: `void put(String dictType, List<DictOptionVo> options)`。
- Produces: `void evict(String dictType)`。
- Produces: `void evictAll(Collection<String> dictTypes)`。

- [ ] **Step 1: 编写缓存命中、空列表和 Redis 异常测试**

关键断言：缓存中的 `[]` 返回 `Optional.of(emptyList())`，Redis 异常返回 `Optional.empty()`，`evictAll` 只删除数据库提供的精确键。

- [ ] **Step 2: 运行测试确认缓存服务不存在**

Run: `./mvnw.cmd -Dtest=DictCacheServiceTest test` in `campus`

Expected: FAIL。

- [ ] **Step 3: 实现缓存服务**

使用 `SYS_DICT_KEY + dictType` 生成键，使用 Fastjson2 或项目既有 JSON 能力序列化 `List<DictOptionVo>`。所有 Redis 操作捕获 `DataAccessException` 和序列化异常、记录警告并降级；不得调用 `StringRedisTemplate.keys()`。

- [ ] **Step 4: 运行缓存服务测试**

Run: `./mvnw.cmd -Dtest=DictCacheServiceTest test` in `campus`

Expected: PASS。

- [ ] **Step 5: 提交缓存边界**

```bash
git add campus/src/main/java/com/lcx/campus/service/DictCacheService.java campus/src/main/java/com/lcx/campus/constant/RedisConstants.java campus/src/test/java/com/lcx/campus/service/DictCacheServiceTest.java
git commit -m "feat: 封装字典缓存降级能力"
```

---

### Task 5: 完成字典 Service CRUD、事务和缓存一致性

**Files:**
- Modify: `campus/src/main/java/com/lcx/campus/service/IDictTypeService.java`
- Modify: `campus/src/main/java/com/lcx/campus/service/IDictDataService.java`
- Modify: `campus/src/main/java/com/lcx/campus/service/impl/DictTypeServiceImpl.java`
- Modify: `campus/src/main/java/com/lcx/campus/service/impl/DictDataServiceImpl.java`
- Create: `campus/src/test/java/com/lcx/campus/service/impl/DictTypeServiceImplTest.java`
- Create: `campus/src/test/java/com/lcx/campus/service/impl/DictDataServiceImplTest.java`

**Interfaces:**
- Produces: `PageVo<DictTypeVo> pageList(DictTypeQuery query)`。
- Produces: `DictType getInfo(Long dictId)`、`void add(DictTypeSaveDto dto)`、`void update(DictTypeSaveDto dto)`、`void delete(Long[] dictIds)`、`List<DictType> options()`、`void refreshCache()`。
- Produces: `PageVo<DictData> pageList(DictDataQuery query)`、`List<DictOptionVo> getEnabledOptions(String dictType)` 及数据项 CRUD。

- [ ] **Step 1: 编写类型 Service 失败测试**

覆盖：类型编码转小写、重复编码、存在数据项时拒绝删除、改名同步数据项并清理新旧缓存、刷新缓存不使用扫描键。

- [ ] **Step 2: 编写数据项 Service 失败测试**

覆盖：值重复、数值越界、默认项互斥、换类型清理新旧缓存、空类型返回空数组、缓存未命中回源、Redis 异常回源。

- [ ] **Step 3: 运行 Service 测试确认失败**

Run: `./mvnw.cmd -Dtest=DictTypeServiceImplTest,DictDataServiceImplTest test` in `campus`

Expected: FAIL。

- [ ] **Step 4: 实现类型 Service**

新增、修改、删除、类型改名使用 `@Transactional(rollbackFor = Exception.class)`。类型改名顺序为：读取旧类型、校验新编码、更新类型、批量更新数据项 `dict_type`、事务提交后使新旧缓存失效。

- [ ] **Step 5: 实现数据项 Service**

数据写入只复制 DTO 白名单字段。设置默认项时先将同类型其他记录的 `is_default` 更新为 `0`，再保存目标记录。业务读取返回 `Collections.emptyList()`，不得抛出不存在异常。

- [ ] **Step 6: 实现启动预热**

在类型 Service 的启动回调中尝试加载正常类型。每个类型独立捕获异常并记录日志，不得因 Redis 不可用阻止应用启动。

- [ ] **Step 7: 运行字典 Service 测试**

Run: `./mvnw.cmd -Dtest=DictTypeServiceImplTest,DictDataServiceImplTest test` in `campus`

Expected: PASS。

- [ ] **Step 8: 提交 Service 完整实现**

```bash
git add campus/src/main/java/com/lcx/campus/service/IDictTypeService.java campus/src/main/java/com/lcx/campus/service/IDictDataService.java campus/src/main/java/com/lcx/campus/service/impl/DictTypeServiceImpl.java campus/src/main/java/com/lcx/campus/service/impl/DictDataServiceImpl.java campus/src/test/java/com/lcx/campus/service/impl/DictTypeServiceImplTest.java campus/src/test/java/com/lcx/campus/service/impl/DictDataServiceImplTest.java
git commit -m "feat: 完成字典事务与缓存一致性"
```

---

### Task 6: 完成字典 Controller、权限和审计接口

**Files:**
- Modify: `campus/src/main/java/com/lcx/campus/controller/DictTypeController.java`
- Modify: `campus/src/main/java/com/lcx/campus/controller/DictDataController.java`
- Create: `campus/src/test/java/com/lcx/campus/controller/DictTypeControllerTest.java`
- Create: `campus/src/test/java/com/lcx/campus/controller/DictDataControllerTest.java`

**Interfaces:**
- Consumes: Task 5 的 Service 接口。
- Produces: 设计文档第 7 节规定的 REST 契约。

- [ ] **Step 1: 编写 Controller 契约测试**

直接实例化 Controller 并 Mock Service，断言：

- `POST /dict-type/pageList` 传递 `DictTypeQuery`；
- 类型和数据项 CRUD 返回明确中文消息；
- `/dict-data/type/{dictType}` 对空列表返回成功；
- 业务读取方法没有 `@PreAuthorize`，管理方法保留正确的 `system:dict:*` 权限；
- 写接口具备正确的 `@Log` 和 `BusinessType`。

- [ ] **Step 2: 运行测试确认现有路径、GET Body 和缺失接口导致失败**

Run: `./mvnw.cmd -Dtest=DictTypeControllerTest,DictDataControllerTest test` in `campus`

Expected: FAIL。

- [ ] **Step 3: 重构 Controller**

Controller 只负责参数验证、权限、日志和响应消息，不直接接收 PO 写入。业务读取接口保持认证要求，由 `SecurityConfig.anyRequest().authenticated()` 提供，不加入匿名白名单。

- [ ] **Step 4: 运行 Controller 测试及消息契约测试**

Run: `./mvnw.cmd -Dtest=DictTypeControllerTest,DictDataControllerTest,ControllerMessageContractTest test` in `campus`

Expected: PASS。

- [ ] **Step 5: 提交 REST 接口**

```bash
git add campus/src/main/java/com/lcx/campus/controller/DictTypeController.java campus/src/main/java/com/lcx/campus/controller/DictDataController.java campus/src/test/java/com/lcx/campus/controller/DictTypeControllerTest.java campus/src/test/java/com/lcx/campus/controller/DictDataControllerTest.java
git commit -m "feat: 完善数据字典管理接口"
```

---

### Task 7: 建立前端测试和通用字典基础设施

**Files:**
- Modify: `campus-web/package.json`
- Modify: `campus-web/package-lock.json`
- Modify: `campus-web/vite.config.js`
- Create: `campus-web/src/test/setup.js`
- Create: `campus-web/src/api/system/dict.js`
- Create: `campus-web/src/constants/dictTypes.js`
- Create: `campus-web/src/store/dict.js`
- Create: `campus-web/src/utils/dict.js`
- Create: `campus-web/src/components/DictTag/index.vue`
- Create: `campus-web/src/utils/dict.spec.js`
- Create: `campus-web/src/store/dict.spec.js`
- Create: `campus-web/src/components/DictTag/index.spec.js`

**Interfaces:**
- Produces: `useDict(...dictTypes)`。
- Produces: `getDictLabel(options, value)`。
- Produces: `useDictStore().getDict/setDict/removeDict/clearDict`。
- Produces: `<DictTag :options="options" :value="numberOrNumberArray" />`。

- [ ] **Step 1: 安装测试依赖并增加脚本**

Run: `npm.cmd install -D vitest @vue/test-utils jsdom` in `campus-web`

在 `package.json` 增加：

```json
"test": "vitest run"
```

在 Vite 配置增加 `test.environment = 'jsdom'` 和 `setupFiles = './src/test/setup.js'`。

- [ ] **Step 2: 编写失败测试**

测试必须覆盖：

```js
expect(getDictLabel([{ value: 1, label: '正常' }], 1)).toBe('正常')
expect(getDictLabel([{ value: 1, label: '正常' }], '1')).toBe('1')
```

同时覆盖 Pinia 缓存复用、空数组缓存、`DictTag` 数字数组、未匹配原值、`listClass` 标签样式。

- [ ] **Step 3: 运行测试确认模块不存在**

Run: `npm.cmd test -- --run src/utils/dict.spec.js src/store/dict.spec.js src/components/DictTag/index.spec.js` in `campus-web`

Expected: FAIL。

- [ ] **Step 4: 实现 API、常量、Store 和工具函数**

`dictTypes.js` 使用冻结对象，例如：

```js
export const DICT_TYPES = Object.freeze({
  NORMAL_DISABLE: 'sys_normal_disable',
  USER_SEX: 'sys_user_sex',
  USER_STATUS: 'sys_user_status',
  LEAVE_TYPE: 'campus_leave_type',
  APPROVAL_STATUS: 'campus_approval_status'
})
```

`useDict()` 对同一类型并发请求进行 Promise 复用，失败时保留空数组并向调用者暴露 `loading`、`error` 状态。

- [ ] **Step 5: 实现 DictTag**

Props 只接受 `Number` 或 `Number[]`；使用严格相等匹配。`listClass` 为空时输出文本，否则输出 `el-tag`。开发环境收到字符串值时输出警告并按未匹配原值处理。

- [ ] **Step 6: 运行前端字典基础测试**

Run: `npm.cmd test -- --run src/utils/dict.spec.js src/store/dict.spec.js src/components/DictTag/index.spec.js` in `campus-web`

Expected: PASS。

- [ ] **Step 7: 提交前端基础设施**

```bash
git add campus-web/package.json campus-web/package-lock.json campus-web/vite.config.js campus-web/src/test/setup.js campus-web/src/api/system/dict.js campus-web/src/constants/dictTypes.js campus-web/src/store/dict.js campus-web/src/utils/dict.js campus-web/src/components/DictTag campus-web/src/utils/dict.spec.js campus-web/src/store/dict.spec.js
git commit -m "feat: 增加前端字典通用能力"
```

---

### Task 8: 实现字典类型列表与数据项抽屉

**Files:**
- Modify: `campus-web/src/views/system/dict/index.vue`
- Create: `campus-web/src/views/system/dict/DictTypeDialog.vue`
- Create: `campus-web/src/views/system/dict/DictDataDrawer.vue`
- Create: `campus-web/src/views/system/dict/index.spec.js`
- Create: `campus-web/src/views/system/dict/DictDataDrawer.spec.js`

**Interfaces:**
- Consumes: Task 7 的 API、Store、`DictTag`。
- Produces: 不依赖新增路由的完整字典管理 UI。

- [ ] **Step 1: 编写页面行为失败测试**

Mock 字典 API，覆盖：加载类型分页、查询重置、新增/编辑、批量删除、打开数据项抽屉、刷新服务端缓存后清空 Pinia；数据项抽屉覆盖数值输入范围、默认项、状态、样式预览和 `dictValue` 修改风险提示。

- [ ] **Step 2: 运行页面测试确认占位页面失败**

Run: `npm.cmd test -- --run src/views/system/dict/index.spec.js src/views/system/dict/DictDataDrawer.spec.js` in `campus-web`

Expected: FAIL。

- [ ] **Step 3: 实现类型列表和编辑对话框**

页面使用 `checkPermi()` 控制按钮；不引入当前项目不存在的 `v-hasPermi` 指令。列表显示 `dataCount`，只有 `dataCount === 0` 的类型允许触发删除请求。

- [ ] **Step 4: 实现数据项抽屉**

`dictValue` 使用整数输入组件，范围 `0–255`；`dictSort` 范围 `0–65535`；`isDefault` 和 `dictStatus` 使用数值 `0/1`；不渲染 `cssClass` 输入框。

- [ ] **Step 5: 运行页面测试和生产构建**

Run: `npm.cmd test -- --run src/views/system/dict/index.spec.js src/views/system/dict/DictDataDrawer.spec.js` in `campus-web`

Expected: PASS。

Run: `npm.cmd run build` in `campus-web`

Expected: PASS；仅允许记录现有的大 chunk 或静态资源提示，不允许新增编译错误。

- [ ] **Step 6: 提交管理页面**

```bash
git add campus-web/src/views/system/dict/index.vue campus-web/src/views/system/dict/DictTypeDialog.vue campus-web/src/views/system/dict/DictDataDrawer.vue campus-web/src/views/system/dict/index.spec.js campus-web/src/views/system/dict/DictDataDrawer.spec.js
git commit -m "feat: 实现数据字典管理页面"
```

---

### Task 9: 接入系统、人员和请假页面

**Files:**
- Modify: `campus-web/src/views/system/user/index.vue`
- Modify: `campus-web/src/views/system/role/index.vue`
- Modify: `campus-web/src/views/system/dept/index.vue`
- Modify: `campus-web/src/views/campus/student/index.vue`
- Modify: `campus-web/src/views/campus/teacher/index.vue`
- Modify: `campus-web/src/views/campus/leaveInfo/index.vue`
- Create: `campus-web/src/views/dictBusinessIntegration.spec.js`

**Interfaces:**
- Consumes: Task 7 的 `DICT_TYPES`、`useDict()`、`DictTag`。
- Produces: 业务表单提交 JSON number，不再维护首批硬编码映射。

- [ ] **Step 1: 编写业务接入源代码契约测试**

在 Node 测试环境读取六个页面，断言已导入 `DICT_TYPES`/`useDict`，并拒绝以下旧声明：`const sexMap`、`const userStatusTagMap`、`const academicStatusMap`、`const positionStatusMap`、`const leaveTypeMap`、`const approvalStatusMap`。

- [ ] **Step 2: 运行测试确认旧硬编码仍存在**

Run: `npm.cmd test -- --run src/views/dictBusinessIntegration.spec.js` in `campus-web`

Expected: FAIL。

- [ ] **Step 3: 接入用户、学生、教师和请假字典**

下拉框直接使用数值 `option.value`，列表使用 `DictTag`。不得使用 `Number(option.value)` 或 `String(row.value)`，因为接口契约已经是 number。

- [ ] **Step 4: 接入角色、部门通用启停字典**

只替换展示和表单选项；角色、部门后端业务规则保持不变。

- [ ] **Step 5: 运行接入测试和构建**

Run: `npm.cmd test -- --run src/views/dictBusinessIntegration.spec.js` in `campus-web`

Expected: PASS。

Run: `npm.cmd run build` in `campus-web`

Expected: PASS。

- [ ] **Step 6: 提交系统和校园业务接入**

```bash
git add campus-web/src/views/system/user/index.vue campus-web/src/views/system/role/index.vue campus-web/src/views/system/dept/index.vue campus-web/src/views/campus/student/index.vue campus-web/src/views/campus/teacher/index.vue campus-web/src/views/campus/leaveInfo/index.vue campus-web/src/views/dictBusinessIntegration.spec.js
git commit -m "refactor: 接入人员与请假数据字典"
```

---

### Task 10: 接入宿舍页面并保护现有未提交改动

**Files:**
- Modify: `campus-web/src/views/campus/dorm/apartment/index.vue`
- Modify: `campus-web/src/views/campus/dorm/record/index.vue`
- Modify: `campus-web/src/views/campus/dorm/assignment/index.vue`（仅当 Task 10 的失败测试确认该文件存在首批硬编码时；否则不修改）。
- Create: `campus-web/src/views/campus/dorm/dormDictionaryIntegration.spec.js`

**Interfaces:**
- Consumes: Task 7 的宿舍字典类型和 `DictTag`。
- Produces: 宿舍筛选/展示使用字典，按钮权限和后端状态机仍使用数值常量判断。

- [ ] **Step 1: 审计并保存现有宿舍页面差异**

Run: `git diff -- campus-web/src/views/campus/dorm/apartment/index.vue`

Expected: 能明确区分用户已有改动与本任务变更；不得通过 checkout/reset 覆盖已有内容。

- [ ] **Step 2: 编写宿舍字典接入失败测试**

断言移除 `bedStatusMap`、`roomStatusMap`、`buildingGenderMap`、`operateTypeMap`，并导入对应 `DICT_TYPES`。

- [ ] **Step 3: 替换宿舍展示与筛选**

只替换中文映射和候选项。锁床、解锁、分配等行为条件仍用数值常量，例如 `bed.status === 0`，不得改成依据标签或 `listClass` 判断。

- [ ] **Step 4: 运行宿舍接入测试和构建**

Run: `npm.cmd test -- --run src/views/campus/dorm/dormDictionaryIntegration.spec.js` in `campus-web`

Expected: PASS。

Run: `npm.cmd run build` in `campus-web`

Expected: PASS。

- [ ] **Step 5: 人工检查差异没有吞掉已有改动**

Run: `git diff -- campus-web/src/views/campus/dorm`

Expected: 原有公寓页面功能改动仍在，新增差异仅涉及数值类型和字典展示接入。

- [ ] **Step 6: 提交宿舍接入**

只暂存实际修改的宿舍文件和测试：

```bash
git commit -m "refactor: 接入宿舍数据字典"
```

---

### Task 11: 同步中文文档并完成全量验证

**Files:**
- Modify: `docs/versions/v0.1.0/backend.md`
- Modify: `docs/versions/v0.1.0/frontend.md`
- Modify: `docs/versions/v0.1.0/api-collaboration.md`
- Modify: `docs/versions/v0.1.0/development.md`
- Modify: `docs/versions/v0.1.0/README.md`
- Create: `docs/versions/v0.1.0/data-dictionary-implementation.md`
- Modify: `docs/README.md`
- Modify: `sql/README.md` only after inspecting and preserving existing uncommitted edits.

**Interfaces:**
- Consumes: Tasks 1–10 的最终接口、字段、测试命令和迁移路径。
- Produces: 可交接、可部署、可验证的中文实施记录。

- [ ] **Step 1: 更新版本文档**

文档明确记录：

- 字典字段类型、11 个首批类型及数值范围；
- REST 路径、权限和业务读取空数组契约；
- Redis/Pinia 缓存及降级；
- 前端 `useDict()`、`DictTag` 用法；
- 迁移脚本路径、执行前检查和回滚注意事项；
- 基线 SQL 本次不自动更新。

- [ ] **Step 2: 更新文档索引和实施记录**

在 `docs/versions/v0.1.0/README.md`、`docs/README.md` 增加 `data-dictionary-implementation.md` 入口。实施记录列出实际测试结果，不写未经执行的“已通过”。

- [ ] **Step 3: 运行后端定向测试**

Run: `./mvnw.cmd -Dtest=DataDictionaryMigrationContractTest,DataDictionaryNumericModelTest,BusinessDictionaryFieldTypeTest,DictMapperContractTest,DictCacheServiceTest,DictTypeServiceImplTest,DictDataServiceImplTest,DictTypeControllerTest,DictDataControllerTest test` in `campus`

Expected: PASS。

- [ ] **Step 4: 运行后端全量测试**

Run: `./mvnw.cmd test` in `campus`

Expected: 全部通过；外部 Embedding/向量库测试只允许按既有条件跳过。

- [ ] **Step 5: 运行前端全量测试和构建**

Run: `npm.cmd test -- --run` in `campus-web`

Expected: PASS。

Run: `npm.cmd run build` in `campus-web`

Expected: PASS。

- [ ] **Step 6: 检查格式、迁移边界和工作区范围**

Run: `git diff --check`

Expected: 无空白错误。

Run: `git status --short`

Expected: 能明确区分本功能改动与用户原有文件；确认 `sql/v0.1.0/baseline/campus.sql` 未被修改。

- [ ] **Step 7: 提交文档和验证记录**

先查看现有文档差异，合并而非覆盖；只暂存本任务文档：

```bash
git commit -m "docs: 记录数据字典实施与验证"
```

---

## Final Acceptance Checklist

- [ ] `dict_value`、业务字段、Java 枚举 `code`、JSON 和前端值均为数值类型。
- [ ] 不存在英文或数字字符串形式的字典值。
- [ ] 类型和数据项完整 CRUD、删除保护、默认项互斥和类型改名事务通过测试。
- [ ] Redis 只使用精确键，故障时回源数据库，启动预热失败不阻断应用。
- [ ] 普通已认证用户可读取业务字典，不能执行管理操作。
- [ ] 前端管理页面采用类型列表和数据项抽屉，不提供导出或 `cssClass` 编辑。
- [ ] 首批系统、人员、请假和宿舍页面不再维护重复映射。
- [ ] 宿舍及审批业务判断仍由数值枚举/常量控制，不依赖中文标签。
- [ ] 增量脚本存在且基线 SQL 未被自动修改。
- [ ] 后端全量测试、前端全量测试和生产构建通过。
- [ ] 中文版本文档、接口协作文档和实施记录已同步。
