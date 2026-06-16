# 文档维护规范

## 总原则

本项目后续所有项目说明、设计说明、接口说明和维护说明都应使用中文。代码中的英文标识符、接口路径、配置键和错误原文可以保留。

任何代码或配置变更，只要影响开发者理解、启动方式、接口契约、权限、路由、数据库结构、业务规则或部署方式，都需要同步更新文档。

## 变更到文档的映射

| 变更类型 | 必须检查的文档 |
| --- | --- |
| 新增或修改后端模块 | `docs/versions/<version>/backend.md`、`docs/versions/<version>/api-collaboration.md` |
| 新增或修改前端页面 | `docs/versions/<version>/frontend.md` |
| 修改接口路径、请求字段、响应字段 | `docs/versions/<version>/api-collaboration.md`，必要时同步模块专题文档 |
| 修改登录、token、权限、动态路由 | `docs/versions/<version>/backend.md`、`docs/versions/<version>/frontend.md`、`docs/versions/<version>/api-collaboration.md` |
| 修改启动端口、环境变量、代理、构建命令 | `docs/versions/<version>/development.md` |
| 修改数据库表、字段或初始化脚本 | `docs/versions/<version>/backend.md`，必要时新增数据库说明文档 |
| 新增较大业务域 | 在 `docs/` 下新增独立中文文档，并更新 `docs/README.md` |
| 修改 AI、OSS、Redis、MySQL 配置 | `docs/versions/<version>/backend.md`、`docs/versions/<version>/development.md` |

## 写作要求

- 标题和正文使用中文。
- 先写结论，再写细节。
- 接口、路径、命令使用代码格式，例如 `/dorm/bed/pageList`。
- 不写真实密钥、真实密码、真实生产地址。
- 文档过长时拆分成多个文件，并在 `docs/README.md` 添加索引。
- 修改历史文档前先确认编码，避免引入乱码。

## 建议的变更流程

1. 阅读相关代码和现有文档。
2. 完成代码或配置修改。
3. 根据变更映射表更新对应文档。
4. 运行可行的测试或构建命令。
5. 在交付说明中列出代码变更和文档变更。
