# Campus（后端）- 智慧校园综合服务平台

> 后端服务：`campus`
> 技术栈：Spring Boot / Spring Security / JWT / Redis / MyBatis-Plus / MySQL / Spring AI / x-file-storage

## 1. 项目简介

`campus` 是智慧校园综合服务平台的后端服务，面向高校日常管理、校园服务和数字化运营场景，提供账号登录、身份上下文、权限控制、校园业务数据管理、文件上传与存储、登录/操作审计日志，以及基于大模型的智能问答和对话能力。

迎新能力不再作为项目唯一定位，而是作为学生事务、宿舍生活和 AI 咨询等能力组合出的业务场景之一。后续新增模块应优先复用账号、身份、权限、租户、审计、文件服务和 AI 能力。

## 2. 核心功能

- 认证与授权：Spring Security + JWT，支持接口权限校验、在线用户和强制下线。
- 账号与身份：账号和学生、教师、职工身份解耦，支持身份上下文和身份切换。
- 系统管理：用户、角色、菜单、部门、字典、动态路由和按钮权限。
- 校园业务：学生、教师、职工、请假审批等基础校园管理能力。
- 宿舍管理：楼栋、房间、床位、自选规则、自动分配批次、入住关系、退宿、调宿和分配记录。
- 文件服务：基于 x-file-storage 对接本地或 OSS 等存储平台，支持头像、图片和附件上传。
- 日志审计：登录日志、操作日志、在线用户查询和关键接口审计。
- AI 能力：通过 Spring AI 接入大模型，支持聊天、客服问答、知识文件上传和历史会话。

## 3. 目录结构

- `src/main/java/com/lcx/campus/controller/`：REST 接口层。
- `src/main/java/com/lcx/campus/service/`：业务接口。
- `src/main/java/com/lcx/campus/service/impl/`：业务实现。
- `src/main/java/com/lcx/campus/mapper/`：MyBatis-Plus Mapper 接口。
- `src/main/resources/mapper/`：MyBatis XML。
- `src/main/java/com/lcx/campus/domain/`：PO、DTO、VO 和 Query 对象。
- `src/main/java/com/lcx/campus/config/`：Security、MyBatis、文件上传、AI 等配置。
- `src/main/java/com/lcx/campus/aspect/`：操作日志等 AOP 切面。
- `src/main/java/com/lcx/campus/handler/`：安全和全局异常处理。
- `src/main/java/com/lcx/campus/utils/`：安全、Servlet、文件、异步、IP 和字符串等工具。
- `../sql/`：根目录数据库基线和增量迁移脚本。

## 4. 环境准备

- JDK 17
- Maven
- MySQL
- Redis
- 可选：Ollama
- 可选：对象存储服务，例如 Aliyun OSS
- 可选：OpenAI-compatible 模型服务

## 5. 配置与启动

后端默认服务端口为 `8088`。本地开发前需要准备数据库、Redis 和本地配置文件。

推荐流程：

1. 启动 MySQL，并导入根目录 `sql/v0.1.0/baseline/campus.sql`。
2. 启动 Redis。
3. 参考 `src/main/resources/application-template.yaml` 准备本地配置。
4. 使用 IDE 运行 `com.lcx.campus.CampusApplication`，或执行：

```bash
mvn spring-boot:run
```

不要把真实密钥、真实密码、生产地址、AccessKey 或 Token 写入 README、配置模板和提交记录。

## 6. 常用验证

```bash
mvn test
```

修改数据库结构、接口协议、权限标识、路由、认证、配置或启动方式时，需要同步更新根目录 `docs/` 下长期规范或当前版本文档。

## 7. 相关文档

- `../README.md`：根仓库总览、统一启动方式和协作入口。
- `../docs/versions/v0.1.0/overview.md`：项目总览和平台定位。
- `../docs/versions/v0.1.0/backend.md`：后端模块、接口和测试说明。
- `../docs/versions/v0.1.0/api-collaboration.md`：前后端接口协作约定。
- `../docs/versions/v0.1.0/development.md`：本地开发、运行和验证方式。
- `../docs/versions/v0.1.0/future-roadmap.md`：智慧校园后续功能规划。
