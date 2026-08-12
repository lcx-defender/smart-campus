# 数据库脚本目录规范

本目录用于在根仓库统一维护 `smart-campus` 的数据库完整基线和增量迁移脚本。脚本按版本号归档，方便从任一版本基线按顺序演进到下一版本结构。

## 目录结构

```text
sql/
  README.md
  v0.0.0/
    baseline/
      campus.sql
    migrations/
      V20260524_001__multi_tenant_user_identity.sql
      V20260524_002__dorm_resource_occupancy_assignment.sql
      V20260524_003__dorm_rule_batch_staff_identity.sql
  v0.1.0/
    baseline/
      campus.sql
```

## 版本含义

- `v0.0.0/baseline/campus.sql`：初代开发时设计的数据库结构与数据。
- `v0.0.0/migrations/`：从 `v0.0.0` 演进到 `v0.1.0` 的正式增量脚本。
- `v0.1.0/baseline/campus.sql`：由原后端最新完整基线迁移而来，表示当前最新完整基线。
- `v0.1.0/migrations/V20260812_001__numeric_data_dictionary.sql`：将字典值与相关业务字段统一为数值编码，并初始化全平台 11 类字典。
该脚本以 `sys_dict_type`、`sys_dict_data` 为空表作为已确认前提，不包含旧字典内容的迁移、清洗和去重兼容逻辑。

## 初始化方式

新建当前版本开发库时，直接导入最新完整基线：

```bash
mysql -u <user> -p <database> < sql/v0.1.0/baseline/campus.sql
```

需要验证版本演进时，按以下顺序执行：

1. 导入 `sql/v0.0.0/baseline/campus.sql`。
2. 按文件名顺序执行 `sql/v0.0.0/migrations/` 下所有脚本。
3. 对比执行后的结构与 `sql/v0.1.0/baseline/campus.sql`。

已处于 `v0.1.0` 基线的开发库，应按文件名顺序执行 `sql/v0.1.0/migrations/` 中的增量脚本。执行数值字典迁移前，必须先备份数据库并处理脚本预检报告的非数值或超范围历史值。

## 后续维护规则

- 每个版本目录保存该版本完整基线和用于演进到下一版本的迁移脚本。
- 新增正式数据库结构、索引、字典、菜单、权限、初始化数据变更时，在当前版本目录的 `migrations/` 下新增增量脚本。
- 下一版本发布时，由项目负责人导出完整基线并放入 `sql/vX.Y.Z/baseline/campus.sql`。
- 已合入的迁移脚本不允许修改；发现问题时新增下一条迁移脚本修正。
- 不得在 SQL、脚本注释或测试数据中写入真实生产数据、真实密码、Token、AccessKey 或生产地址。

详细规则见 [数据库脚本版本管理规范](../docs/database-script-versioning.md) 和 [SQL 规范](../docs/sql-standards.md)。

## 2026-08-12 宿舍操作权限脚本

- `v0.1.0/migrations/V20260812_002__complete_dorm_operation_permissions.sql` 在“公寓管理”下幂等新增 `dorm:bed:self-config` 与 `dorm:bed:assign` 两个按钮权限。
- 脚本要求“公寓管理”父菜单唯一；若父菜单缺失或重复则不插入，避免错误挂载。
- 脚本不创建宿管角色、不绑定任何角色，也不新增 `dorm:bed:self-select` 权限菜单。

## 2026-08-13 校园知识库 Agent 事实模型

- `v0.1.0/migrations/V20260813_003__create_ai_knowledge_agent_tables.sql` 新增知识库、三级可见范围、文档版本、切片、持久化任务、会话消息、引用、反馈和离线评估表。
- `v0.1.0/migrations/V20260813_004__add_ai_ingestion_job_generation.sql` 为摄取任务增加代次字段，允许失败重试创建新任务且保持幂等唯一约束。
- `v0.1.0/migrations/V20260813_005__add_ai_ingestion_global_claim_index.sql` 增加多实例 Worker 跨租户原子领取任务所需的全局调度索引。
- 所有 AI 表都以 `tenant_id` 作为核心查询和隔离字段；状态与阶段使用无符号数值列，对应 Java 枚举的 `Integer code`。
- 遵循项目 SQL 规范，不创建数据库外键。会话相关数据由应用服务在同一事务中显式物理删除，独立 `sys_operate_log` 不受影响。
