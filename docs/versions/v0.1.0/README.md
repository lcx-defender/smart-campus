# v0.1.0 版本文档

本目录保存 `smart-campus` 在 `v0.1.0` 阶段的需求、设计、接口协作、开发运行和实施记录。这里的内容描述当前版本事实，会随后续版本复制或迁移到新的版本目录中继续演进。

## 推荐阅读顺序

1. [项目总览](./overview.md)：项目定位、代码边界、整体架构。
2. [后端说明](./backend.md)：`campus` 的技术栈、模块、配置、测试。
3. [前端说明](./frontend.md)：`campus-web` 的技术栈、路由、状态、页面和接口封装。
4. [前后端协作](./api-collaboration.md)：认证、响应结构、代理、主要接口分组。
5. [开发与运行](./development.md)：本地启动、构建、测试、环境依赖。
6. [智慧校园未来功能规划](./future-roadmap.md)：基于现有能力设计的后续业务模块和演进优先级。
7. [宿舍管理模块设计评审](./dorm-module-review.md)：宿舍模块设计合理性、风险点和待确认问题。
8. [宿舍管理模块设计规格](./dorm-management-design.md)：后端数据模型、教师端前端规划、学生选宿接口和并发缓存方案。
9. [SaaS 多租户账号与身份模型规划](./user-teacher-student-refactor-plan.md)：账号、学校租户、用户身份、教师/学生/职工档案和权限隔离设计。
10. [2026-05-24 用户身份与宿舍模块实施记录](./implementation-progress-20260524.md)。
11. [实施计划归档](./plans/2026-05-24-multi-tenant-identity-and-dorm.md)：早期多租户身份与宿舍模块实施计划。
12. [全平台数据字典实施说明](./data-dictionary-implementation.md)：数值编码、数据模型、缓存、接口、前端复用与新增字典约束。
13. [校园知识库 Agent 实施说明](./knowledge-agent.md)：LangChain4j、Redis Stack、权限检索、会话、文档摄取、整数状态和生产运维约束。

## 配套长期规范

- [前后端开发规范约束](../../development-standards.md)
- [Java 编码规范](../../java-coding-standards.md)
- [SQL 规范](../../sql-standards.md)
- [数据库脚本版本管理规范](../../database-script-versioning.md)
- [文档维护规范](../../documentation-maintenance.md)
