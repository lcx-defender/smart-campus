# 项目文档索引

本目录保存 `smart-campus` 的中文项目文档。文档按“长期规范”和“版本文档”拆分维护：开发规范、编码规范、SQL 规范等不随业务版本迁移；需求、设计、接口协作、开发运行说明和阶段记录按版本归档。

## 长期规范

1. [前后端开发规范约束](./development-standards.md)：后续需求、接口、权限、验证和文档维护的统一约束。
2. [Java 编码规范](./java-coding-standards.md)：后端 Java 编码、分层、异常、事务、测试等规范。
3. [SQL 规范](./sql-standards.md)：数据库表结构、索引、SQL、MyBatis XML、迁移脚本和初始化数据规范。
4. [数据库脚本版本管理规范](./database-script-versioning.md)：根目录 `sql/` 的版本目录、完整基线和迁移脚本维护方式。
5. [文档维护规范](./documentation-maintenance.md)：代码、配置和协议变更时如何同步维护中文文档。

## 版本文档

- [v0.1.0 版本文档](./versions/v0.1.0/README.md)：当前版本的项目总览、前后端说明、接口协作、开发运行、校园知识库 Agent、数据字典、宿舍模块设计、身份模型规划、实施记录和未来规划。

## 当前子项目

- `campus/`：后端 Spring Boot 服务。
- `campus-web/`：前端 Vue 3 + Vite 管理端。
- `openspec/`：根目录 OpenSpec 需求、设计和任务文档。
- `sql/`：根目录数据库完整基线和增量迁移脚本。

当前项目统一定位为智慧校园综合服务平台。迎新能力作为学生事务、宿舍生活、AI 咨询等校园服务场景继续保留和扩展。
