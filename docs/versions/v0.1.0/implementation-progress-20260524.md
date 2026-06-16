# 2026-05-24 用户身份与宿舍模块实施记录

## 用户身份重构

已按 `refactor-multi-tenant-user-identity` 的当前规划完成后端核心落地：

- 新增 `user_identity`、`staff`、`sys_identity_role` 对应领域对象和 Mapper。
- `User` 不再保留 `userType` 字段；`Teacher`、`Student` 增加 `identityId`、`tenantId`。
- 登录态 `LoginUser` 增加 `identityId`、`tenantId`、`currentUserType`、`displayName`。
- 登录认证在账号认证后加载默认可用身份，并按 `identity_id` 加载角色和菜单权限。
- 新增 `IUserIdentityService`，创建系统管理员、教师、学生时同步生成身份记录。
- 角色绑定从 `sys_user_role` 切换为 `sys_identity_role`，接口仍兼容按 `userId` 绑定默认身份，后续前端可传 `identityId` 精准绑定。
- 数据库增量脚本：`sql/v0.0.0/migrations/V20260524_001__multi_tenant_user_identity.sql`。

已继续补齐：

- 身份列表和身份切换接口。
- 职工管理后端接口。
- 身份相关 Controller 测试。

## 宿舍模块重构

已按 `enhance-dorm-bed-assignment` 的二版规划完成当前入住关系核心改造：

- 新增 `DormBedOccupancy` 和 `DormBedOccupancyMapper`，当前入住事实写入 `dorm_bed_occupancy`。
- 床位分页 SQL 改为通过 `dorm_bed_occupancy` 关联学生信息。
- 分配、学生自选、批量分配、退宿、调宿改为维护入住关系表，同时同步维护 `dorm_bed.status`。
- 床位编辑不允许直接修改入住学生；已入住床位不允许修改床位状态。
- 删除、锁定、解锁、自选开放均基于当前入住关系校验。
- 分配记录增加 `tenant_id`、`student_identity_id`、`batch_no`，`operate_type` 改为数字枚举。
- 数据库增量脚本：`sql/v0.0.0/migrations/V20260524_002__dorm_resource_occupancy_assignment.sql`。

已继续补齐：

- 自选规则表、规则 CRUD、规则时间重叠校验和学生按规则查询可选床位。
- 自动分配批次表、学生范围表、床位范围表、预检接口、正式执行接口、批次详情和历史导出。
- 楼栋聚合详情接口：楼栋 -> 楼层 -> 房间 -> 床位。
- Redis 短锁代码落地，数据库唯一约束和条件更新继续作为一致性兜底。
- 前端新增公寓管理、自选规则、自动分配、分配记录四个页面。

## 验证记录

已执行：

```bash
mvn "-Dtest=UserIdentityModelTest,LoginUserIdentityContextTest" test
mvn "-Dtest=DormBedDtoValidationTest,DormBedBatchAssignResultVoTest,DormBedControllerTest,DormRoomControllerTest,DormBuildingControllerTest" test
```

结果均为通过。

当前未执行完整 `mvn test`，因为本轮优先验证了用户身份与宿舍模块相关测试。

## 继续实施补充

本轮继续补齐此前未完成项：

- 新增 `/user/identity/list`、`/user/identity/switch/{identityId}`，支持当前账号身份列表和身份切换。身份切换会重新加载菜单权限、角色并签发新 token。
- 新增职工管理后端接口：`/staff/pageList`、`/staff/addStaff`、`/staff/editStaff`，新增职工时同步维护 `sys_user`、`staff`、`user_identity`。
- 新增楼栋聚合详情接口：`GET /dorm/building/{buildingId}/tree`，返回楼栋 -> 楼层 -> 房间 -> 床位。
- 新增自选规则后端模型、范围表和 CRUD：`/dorm/self-select-rule/pageList`、`/add`、`/edit`、`/{ruleId}`。
- 学生端可选床位查询和提交选宿已按当前自选规则、学生年级/学院/专业、未入住状态过滤。
- 学生提交选宿增加 Redis 短锁，数据库唯一约束和条件更新继续作为一致性兜底。
- 新增自动分配批次接口：`/dorm/assignment-batch/pageList`、`/precheck`、`/execute`。执行时先预检，学生数大于空床位数会返回业务错误；正式执行写入批次并将批次号写入分配记录。
- 新增增量脚本：`sql/v0.0.0/migrations/V20260524_003__dorm_rule_batch_staff_identity.sql`。

仍需后续深化的点：

- 自选规则当前已落地关系型规则过滤和 Redis 选床短锁，尚未实现可选床位结构缓存和统计缓存。
- 自动分配当前按性别分组，并在组内按专业 ID 排序实现基础专业聚合；跨专业补齐开关已进入 DTO，但复杂策略还可以继续细化。
- 当前补充的是控制器与编译级测试，真实数据库并发集成测试仍建议后续单独补。

## 本轮补齐记录

- 自动分配预检补充男女学生数、男女可用床位数。
- 自动分配执行时写入 `dorm_assignment_batch_student`、`dorm_assignment_batch_bed`，保存本次学生范围和床位范围。
- 自动分配批次支持详情查询和历史记录导出。
- 分配记录查询补充学生关键词、批次号、楼栋、楼层、房间、年级、学院、专业、操作人筛选。
- 增量 SQL 补充宿舍管理菜单、权限标识和前端组件路径。

## 最终验证补充

- 已修复 `EmbeddingTest` 对本机固定 PDF 的强依赖：文件不存在时跳过向量库导入用例。
- 已修复 `JwtTokenServiceImplTest` 使用过期硬编码 JWT 的问题，改为测试内动态生成 token。
- 已执行完整后端测试：`mvn test`，结果为 39 个测试执行，0 失败，0 错误，2 个外部 Embedding/向量库集成用例按需跳过。
- 后端测试曾因旧 `target/maven-status` 编译缓存文件无法覆盖失败，已通过 `mvn clean test` 清理编译产物目录后恢复，后续普通 `mvn test` 已通过。
- 已执行前端构建：`cmd /c npm run build`，构建通过；存在既有大 chunk 和登录背景图片运行时解析提示。
- OpenSpec 校验通过：`refactor-multi-tenant-user-identity`、`enhance-dorm-bed-assignment` 均 valid。

- 自动分配执行已补充分性别分组：男/女学生分别匹配男/女楼栋空床位，任一性别床位不足时整批拒绝提交。
