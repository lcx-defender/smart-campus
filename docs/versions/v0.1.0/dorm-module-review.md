# 宿舍管理模块设计评审

> 本文是早期评审记录，用于保留当时发现的问题和推演过程。后续实施以 `docs/versions/v0.1.0/dorm-management-design.md` 和 `openspec/changes/enhance-dorm-bed-assignment/` 的最新设计为准；早期关于 `dorm_bed.student_id` 作为当前入住事实来源、`self_select_enabled` 自选开放、调宿原因必填、批量分配部分成功的描述已经被后续方案替代。

## 结论

当前宿舍管理模块的业务方向是合理的：以楼栋、房间、床位三层资源为基础，围绕学生自选、管理员分配、退宿、调宿和分配历史形成闭环，符合高校迎新宿舍分配场景。

但当前实现仍有几处和设计目标不完全一致的地方，其中最需要优先处理的是：学生床位唯一性缺少数据库级兜底、房间分页和分配记录查询缺少高校范围过滤、普通床位编辑接口可能绕过分配流程。

## 合理的设计点

### 资源模型清晰

模型采用：

```text
DormBuilding 1 -- N DormRoom 1 -- N DormBed
                                  |
                                  N -- 1 Student(user_id)
```

这个结构能支撑楼栋统计、房间容量、床位状态、学生入住关系和历史追踪。当前 `dorm_bed.student_id` 作为当前入住状态来源，`dorm_bed_assignment_record` 作为历史来源，边界也比较清楚。

### 分配状态机方向合理

床位状态使用：

- `0`：空闲
- `1`：已入住
- `2`：锁定/维修

分配、自选、退宿、调宿都围绕这个状态机流转，逻辑容易理解。退宿后直接恢复空闲，也符合当前已确认的简化需求。

### 关键写操作放在 Service 层

`DormBedServiceImpl` 把自选、单独分配、批量分配、退宿、调宿放在 Service 层，并使用 `@Transactional`，方向正确。Controller 主要负责权限、日志、入参和响应，这和项目现有分层一致。

### 历史记录单独建表是正确选择

`dorm_bed_assignment_record` 独立记录 `ASSIGN`、`BATCH_ASSIGN`、`SELF_SELECT`、`CHECKOUT`、`CHANGE`，比依赖操作日志更适合业务查询和审计。

## 发现的问题

### 1. 学生床位唯一性缺少数据库级兜底

设计要求“一个学生同一时间最多只有一个有效入住床位”。当前实现通过 `hasAssignedBed(studentId)` 做应用层检查，但数据库只有普通索引：

```sql
INDEX `idx_dorm_bed_student_id` (`student_id`) USING BTREE
```

并没有唯一约束。并发情况下，两个请求可能同时通过 `hasAssignedBed`，然后分别占用两个不同床位，最终导致同一个学生拥有两个已入住床位。

建议：

- 数据库增加唯一约束，确保非空 `student_id` 唯一。MySQL 唯一索引允许多个 `NULL`，适合空床位场景。
- 分配逻辑继续保留应用层校验，用于返回友好错误。

### 2. 房间分页查询缺少高校范围过滤

`DormBuildingServiceImpl.pageList` 和 `DormBedServiceImpl.pageList` 会把当前用户高校写入查询条件，但 `DormRoomServiceImpl.pageList` 当前直接使用前端传入的 `DormRoomQuery`。

风险：

- 如果前端不传 `universityId`，可能查到所有高校房间。
- 如果前端传其他高校的 `buildingId` 或 `universityId`，分页结果可能暴露非本校数据。

建议：

- 在 `DormRoomServiceImpl.pageList` 中统一注入当前用户高校范围。
- 如果传入 `buildingId`，也应通过 `getAccessibleBuilding(buildingId)` 校验归属。

### 3. 分配历史分页缺少高校范围过滤

`DormBedServiceImpl.recordPage` 直接调用 `recordMapper.selectRecordPage(page, query)`。当前 SQL 只按学生、操作类型和时间过滤，没有关联楼栋高校范围。

风险：

- 管理员可能查询到其他高校学生的分配历史。

建议：

- `DormBedAssignmentRecordQuery` 增加 `universityId`。
- SQL 通过学生或床位链路关联高校，并按当前登录用户高校过滤。

### 4. 普通床位编辑接口可能绕过分配流程

`DormBedController.edit` 接收完整 `DormBed` 实体。`DormBed` 包含 `studentId` 和 `status`，`updateBed` 最终调用 `updateById(bed)`。

风险：

- 调用 `/dorm/bed/edit` 可以直接修改 `studentId` 或把床位状态改为已入住，从而绕过性别、唯一性、历史记录、事务和审计语义。

建议：

- 新增专用 `DormBedUpdateDto`，只允许修改 `roomId`、`bedNo`、`remark` 等资源属性。
- 不允许普通编辑接口修改 `studentId`。
- `status` 的变更应只通过锁定、解锁、分配、退宿、调宿这些业务接口完成。

### 5. 批量分配候选床位会被无效床位消耗

`batchAssignBed` 先查询候选空闲床位，然后在循环中取 `beds.get(bedIndex++)`，再调用 `validateAssignable`。如果这个床位因为跨高校、性别不匹配或楼栋状态不可用而失败，床位仍被消耗，后续学生不会再尝试下一个可用床位。

这会让批量分配结果偏悲观：明明后面还有可用床位，但部分学生被标记失败。

建议：

- 先按当前高校、楼栋状态、房间状态、床位状态过滤候选床位。
- 分配时对每个学生寻找第一个符合规则的床位，失败床位不要无条件消耗。

### 6. 批量分配的事务语义需要明确

OpenSpec 里提到“第一版建议采用整个批次事务，保证一致性”，但当前实现捕获每个学生的 `ServiceException` 后继续执行，并返回成功/失败明细。这样实际语义是“部分成功、部分失败”，不是“整个批次全成或全回滚”。

这两种设计都可以，但必须明确：

- 如果要用户体验友好，保留部分成功模式，但文档和测试要写清楚。
- 如果要强一致批次，任意失败时抛异常并回滚整个批次。

### 7. 权限标识和 OpenSpec 历史文档不完全一致

OpenSpec 中曾出现：

- `dorm:bed:open`
- `dorm:bed:self:list`
- `dorm:bed:self:choose`
- `dorm:bed:batchAssign`
- `dorm:bed:checkout`
- `dorm:bed:change`

当前实现和 SQL 使用：

- `dorm:bed:self-config`
- `dorm:bed:self-select`
- `dorm:bed:assign`
- `dorm:bed:record:list`

这不是代码错误，但需要统一文档、菜单和前端按钮权限，避免后续开发按旧权限接入。

### 8. 楼栋性别注释仍有歧义

`DormBuilding.buildingGender` 注释写的是“0:混住/未定”，但当前业务规则明确 `0` 是“暂未确定”，不得分配，不代表混住。

建议改成：

```text
0: 未定，1: 男生宿舍，2: 女生宿舍
```

如果未来要支持混住，应新增明确枚举值，而不是复用 `0`。

## 需要你确认的问题

1. 批量分配希望采用哪种语义？
   - A. 部分成功：能分配的先分配，失败项返回原因。
   - B. 全量事务：任意学生失败则整批回滚。

2. 是否需要支持“混住宿舍”？
   - 当前实现把 `building_gender = 0` 视为未定且不可分配。
   - 如果需要混住，建议新增独立值，例如 `3 = 混住`。

3. 自选开放范围是否只按床位控制就够？
   - 当前实现是 `dorm_bed.self_select_enabled`。
   - 如果后续要按年级、学院、专业、时间段开放，需要新增“自选批次/规则表”。

4. 房间删除规则是否要放宽？
   - 当前实现只要房间下存在有效床位就禁止删除。
   - 规格里强调“存在已入住床位时禁止删除”，两者严格程度不同。

5. 调宿、退宿、单独分配的 `reason` 是否都应必填？
   - 当前只有调宿原因必填。
   - 如果业务审计要求更强，建议分配、退宿也必填原因。

## 建议优先级

1. 先修复数据隔离：房间分页、分配历史分页。
2. 再修复唯一性：增加学生当前床位唯一约束，并补并发测试或手动验证。
3. 收紧床位编辑接口，避免绕过分配流程。
4. 明确批量分配事务语义，并同步 OpenSpec、接口文档和前端展示。
5. 统一权限标识和楼栋性别文案。
