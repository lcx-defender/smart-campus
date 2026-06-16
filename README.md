# smart_campus

`smart-campus` 是智慧校园综合服务平台的统一工程仓库，包含后端服务、前端管理端、数据库脚本、项目文档与 OpenSpec 变更资料。当前仓库正在从前后端独立 Git 仓库调整为根目录统一仓库，后续协作、版本管理和文档维护均以本目录为边界。

## 项目定位

本项目面向高校日常管理、校园服务与数字化运营场景，围绕账号认证、身份上下文、组织权限、学生/教师/职工档案、请假审批、宿舍资源、日志审计、文件服务和 AI 咨询等能力建设。迎新、选宿、学生咨询等场景作为平台能力的组合应用，不再作为单一项目边界。

## 仓库结构

```text
smart-campus/
  campus/             后端 Spring Boot 服务
  campus-web/         前端 Vue 3 + Vite 管理端
  docs/               中文项目文档、长期规范和版本文档
  openspec/           OpenSpec 需求、设计和任务文档
  sql/                数据库完整基线与增量迁移脚本
  AGENTS.md           AI 助手和开发者协作规则
```

## 技术栈

后端：

- Java 17
- Spring Boot 3.4.2
- Spring Security + JWT
- MyBatis-Plus + MyBatis XML
- MySQL + Druid
- Redis
- Spring AI
- x-file-storage + Aliyun OSS

前端：

- Vue 3.5
- Vite 6
- Vue Router 4
- Pinia 3
- Element Plus
- Axios
- Sass

## 快速启动

### 1. 准备数据库

新环境优先导入当前版本完整基线：

```bash
mysql -u <user> -p <database> < sql/v0.1.0/baseline/campus.sql
```

如果需要从 `v0.0.0` 演进到 `v0.1.0`，先导入 `sql/v0.0.0/baseline/campus.sql`，再按文件名顺序执行 `sql/v0.0.0/migrations/` 下的增量脚本。

### 2. 启动后端

```bash
cd campus
mvn spring-boot:run
```

后端默认端口为 `8088`。启动前需要准备 MySQL、Redis，并参考 `campus/src/main/resources/application-template.yaml` 配置本地数据库、Redis、AI 和文件存储参数。不要提交真实密钥、真实密码、生产地址、AccessKey 或 Token。

### 3. 启动前端

```bash
cd campus-web
npm install
npm run dev
```

开发环境前端通过 `/dev-api` 代理到后端 `http://localhost:8088`。Vite 配置默认端口为 `80`，如端口被占用，可临时调整 `campus-web/vite.config.js`。

## 常用验证

后端测试：

```bash
cd campus
mvn test
```

前端构建：

```bash
cd campus-web
npm run build
```

## 数据库版本规则

数据库脚本由根目录 `sql/` 统一维护：

- `sql/v0.0.0/baseline/campus.sql`：`20260524_before_identity_and_dorm_refactor.sql` 对应的重构前完整结构。
- `sql/v0.0.0/migrations/`：从 `v0.0.0` 演进到 `v0.1.0` 的正式增量脚本。
- `sql/v0.1.0/baseline/campus.sql`：当前最新完整基线。

后续版本按相同模式维护：某版本目录中的完整 SQL 加上该目录下的迁移 SQL，应能得到下一版本数据库结构。详细规则见 [数据库脚本版本管理规范](./docs/database-script-versioning.md)。

## 文档入口

- [文档索引](./docs/README.md)
- [v0.1.0 版本文档](./docs/versions/v0.1.0/README.md)
- [前后端开发规范](./docs/development-standards.md)
- [Java 编码规范](./docs/java-coding-standards.md)
- [SQL 规范](./docs/sql-standards.md)
- [文档维护规范](./docs/documentation-maintenance.md)

后端与前端子项目 README 仍保留在各自目录中，用于说明子项目本身的启动和模块信息：

- [campus/README.md](./campus/README.md)
- [campus-web/README.md](./campus-web/README.md)

## 协作约束

- 所有面向项目的说明、设计、变更记录和交接文档使用中文。
- 代码标识符、接口路径、命令、配置键、数据库字段名保留英文原文。
- 修改后端、前端、接口协议、权限、路由、认证、配置、数据库结构或启动方式时，必须同步检查并更新 `docs/` 下相关文档。
- 后端 Java 代码遵守 `docs/java-coding-standards.md`。
- 数据库表结构、索引、SQL、MyBatis XML、迁移脚本和初始化数据遵守 `docs/sql-standards.md` 与 `docs/database-script-versioning.md`。
