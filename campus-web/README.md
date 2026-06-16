# Campus Web（智慧校园综合服务 Web 端）

`campus-web` 是智慧校园综合服务平台的前端管理端，基于 Vue 3 和 Vite 构建，面向高校后台管理、校园业务办理、宿舍资源管理、日志监控和 AI 咨询等场景。

迎新能力是平台可支撑的业务场景之一，不再作为前端项目唯一定位。页面文案、菜单设计和后续功能扩展应优先围绕智慧校园综合服务平台展开。

## 技术栈

- Vue 3
- Vite 6
- Vue Router 4
- Pinia
- Element Plus
- Axios
- Sass
- vite-plugin-svg-icons

## 主要能力

- 登录、验证码、Token 认证和路由守卫。
- 动态菜单、动态路由和按钮权限。
- 用户、角色、菜单、部门和字典等系统管理页面。
- 学生、教师、职工、请假和宿舍等校园业务页面。
- 宿舍公寓、床位自选规则、自动分配批次和分配记录页面。
- 登录日志、操作日志和在线用户监控。
- AI 聊天和校园问答入口。

## 本地运行

```bash
npm install
npm run dev
```

开发环境默认通过 `/dev-api` 代理到后端 `http://localhost:8088`。

## 构建

```bash
npm run build
```

## 相关文档

- `../README.md`：根仓库总览、统一启动方式和协作入口。
- `../docs/versions/v0.1.0/overview.md`：项目总览和平台定位。
- `../docs/versions/v0.1.0/frontend.md`：前端结构、路由、状态和页面说明。
- `../docs/versions/v0.1.0/api-collaboration.md`：前后端接口协作约定。
- `../docs/versions/v0.1.0/future-roadmap.md`：智慧校园后续功能规划。
