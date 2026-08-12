# 前端说明：campus-web

## 校园知识库 Agent 管理

- 动态菜单组件 `ai/knowledge/index` 提供知识库、全校/角色/部门可见范围和文档管理。
- AI 状态统一由 `src/utils/ai/status.js` 的数值 `Map` 展示，所有入站状态先经 `Number.isInteger` 校验；不兼容数字字符串、枚举名称、小数或空值。
- 文档上传仅提交原文件，租户、用户和对象存储 Key 均由后端决定；页面展示后端解析与索引状态。
- 动态菜单组件 `ai/chat/index` 提供多会话知识问答、增量答案、停止生成和引用来源展示；SSE 使用 `fetch + ReadableStream + AbortController`，断流不自动重发。
- 完整会话消息不写入 `localStorage`；删除前明确提示历史立即永久删除、独立操作审计仍保留。

## 项目定位

`campus-web` 是智慧校园综合服务平台的 Web 管理端，承载登录、工作台、系统管理、校园业务、宿舍管理、监控日志和 AI 聊天等页面。前端文案和导航应以“智慧校园”作为主定位；迎新、选宿、学生咨询等能力作为校园服务场景展示，不再把项目限定为“大学新生智慧迎新平台”。

## 技术栈

- Vue 3.5
- Vite 6
- Vue Router 4
- Pinia 3
- Element Plus
- Axios
- Sass
- vite-plugin-svg-icons
- marked、highlight.js、DOMPurify
- vue-cropper、dayjs、nprogress、js-cookie

## 入口与配置

- 应用入口：`campus-web/src/main.js`
- 根组件：`campus-web/src/App.vue`
- Vite 配置：`campus-web/vite.config.js`
- 路由：`campus-web/src/router/index.js`
- 路由守卫：`campus-web/src/router/permission.js`
- 请求封装：`campus-web/src/utils/request.js`
- 状态管理：`campus-web/src/store/`
- 环境变量：
  - `campus-web/.env.development`
  - `campus-web/.env.production`

开发环境 `VITE_APP_BASE_API = '/dev-api'`，由 Vite 代理转发到 `http://localhost:8088`。生产环境 `VITE_APP_BASE_API = '/prod-api'`，当前代理目标为占位地址 `http://your_ip:8088`，部署时需要替换。

## 主要目录职责

| 路径 | 职责 |
| --- | --- |
| `src/api/` | 后端接口封装。 |
| `src/assets/` | 全局样式、SVG 图标等静态资源。 |
| `src/components/` | 通用组件和布局组件。 |
| `src/router/` | 静态路由、动态路由挂载、路由守卫。 |
| `src/store/` | Pinia 用户状态和权限路由状态。 |
| `src/utils/` | 请求、token、权限、格式化、校验等工具。 |
| `src/views/` | 页面组件。 |

## 路由结构

静态路由定义在 `src/router/index.js`：

- `/` 重定向到 `/index`，使用 `views/home/layout.vue`。
- `/index` 首页。
- `/login` 登录页。
- `/service` 登录后的服务区布局，内置个人中心和 AI 聊天。
- `/401`、通配 404 错误页。

动态业务路由由后端 `/getRouters` 返回，前端在 `src/store/permission.js` 中将后端 `component` 字符串映射到 `src/views/**/*.vue`。动态路由最终挂载到 `/service` 下，并用于侧边栏。

## 认证与请求

`src/utils/request.js` 创建 Axios 实例：

- `baseURL` 读取 `import.meta.env.VITE_APP_BASE_API`。
- 请求拦截器从 Cookie 中读取 token，并写入 `Authorization` 请求头。
- 响应拦截器约定 `code === 200` 为成功。
- `code === 401` 时提示重新登录并跳转 `/login`。
- 文件下载或导出类请求通过 `responseType: 'blob'` 直接返回原始响应。

## 状态管理

- `src/store/user.js`：保存 `userInfo` 和 token。
- `src/store/permission.js`：保存动态路由、侧边栏路由和 `hasRoutes` 状态。

当前持久化配置被注释，刷新页面后依赖 token 和重新拉取用户信息/路由恢复状态。

## 页面与业务模块

| 页面目录 | 说明 |
| --- | --- |
| `views/home/` | 首页和公共首页布局。 |
| `views/service/` | 登录后服务区布局。 |
| `views/user/` | 个人中心、头像裁剪上传。 |
| `views/system/user/` | 用户管理。 |
| `views/system/role/` | 角色管理。 |
| `views/campus/dorm/apartment/` | 宿舍公寓管理，支持楼栋列表、楼栋聚合详情，以及楼栋、房间、床位建档维护和床位锁定/解锁。 |
| `views/campus/dorm/selfSelectRule/` | 宿舍自选规则配置。 |
| `views/campus/dorm/assignment/` | 宿舍自动分配批次、预检、执行和导出。 |
| `views/campus/dorm/record/` | 宿舍分配记录查询。 |

## 2026-05-24 用户身份前端调整

- `views/user/personalCenter.vue` 不再展示账号级 `userType`，个人中心仅展示账号基础资料。
- `views/system/user/index.vue` 不再按用户类型筛选、展示或编辑账号；用户管理只维护登录账号基础信息、账号状态、密码和角色。
- `views/campus/teacher/index.vue`、`views/campus/student/index.vue` 不再向后端提交固定 `userType` 字段，教师/学生身份由后端身份表维护。
| `views/system/menu/` | 菜单管理。 |
| `views/system/dept/` | 部门管理。 |
| `views/system/dict/` | 字典管理。 |
| `views/campus/student/` | 学生管理。 |
| `views/campus/teacher/` | 教师管理。 |
| `views/campus/leaveInfo/` | 请假管理。 |
| `views/monitor/logininfo/` | 登录日志。 |
| `views/monitor/operlog/` | 操作日志。 |
| `views/monitor/online/` | 在线用户。 |
| `views/ai/knowledge/` | 知识库、可见范围和文档管理。 |
| `views/ai/chat/` | 多会话流式知识问答与引用展示。 |

## 2026-05-29 宿舍公寓管理补充

- `views/campus/dorm/apartment/index.vue` 已补齐从空数据开始的资源建档入口：新增/编辑/删除楼栋，新增/编辑/删除房间，新增/编辑/删除床位，按房间容量批量生成床位，以及床位锁定/解锁。
- 公寓管理页面直接展示操作按钮，不在前端判断 `dorm:building:*`、`dorm:room:*`、`dorm:bed:*` 权限；实际操作权限由后端接口校验。
- 床位编辑表单不提供入住学生字段；入住变化仍只能通过分配、自选、退宿、调宿流程产生。

## API 封装

## 2026-08-12 数据字典补充

- `src/constants/dictTypes.js` 集中管理字典类型，`src/utils/dict.js` 提供 `useDict`、`getDictLabel` 和数值归一化，`src/store/dict.js` 提供会话级缓存。
- `src/components/DictTag/index.vue` 根据 `listClass` 统一显示 Element Plus 标签；未配置样式也不影响字典生效。
- 用户、角色、部门、学生、教师、请假、公寓管理和宿舍分配记录页已移除局部字符串映射，改为通用数值字典。
- 字典表单选项使用 `:value="item.value"`，不得将数值编码转换为数字字符串提交。
- 数据字典管理页支持类型和数据增删改查、样式选择、排序与缓存刷新；本轮不支持 Excel 导出和使用计数。
- 当前前端不实现按钮级权限隐藏，已删除未接通权限数据源的 `utils/permission.js`；页面操作是否允许以后端 `@PreAuthorize` 校验结果为准。

主要 API 目录：

- `api/login.js`：登录、验证码、退出。
- `api/system/`：用户、角色、菜单、部门。
- `api/campus/`：学生、教师、请假、宿舍。
- `api/monitor/`：登录日志、操作日志、在线用户。
- `api/upload.js`：图片和头像上传。
- `api/ai/knowledge.js`：知识库与文档管理。
- `api/ai/conversation.js`：知识问答、会话与消息历史。

## 构建命令

```bash
cd campus-web
npm install
npm run dev
npm run build
npm run preview
```

开发服务默认使用 Vite 配置中的 `port: 80`，如果本机端口被占用，需要临时调整端口或以管理员权限运行。

## 2026-05-30 响应消息提示约定

- `campus-web/src/utils/request.js` 统一处理后端 `Result.message`：写操作成功且后端返回非默认 `success` 时由响应拦截器弹出成功提示；错误提示也由响应拦截器统一处理。
- 页面组件不再对同一个 API 成功/失败响应额外调用 `ElMessage.success` 或 `ElMessage.error`，避免一次操作出现多条提示。
- 页面内仍可保留本地交互提示，例如表单校验、取消确认、文件类型校验、导出下载结果和流式请求错误提示。
- 如某个请求需要静默成功提示，可在 axios 配置中传入 `showSuccess: false` 或 `silent: true`。

## 2026-05-30 教师新增表单补充

- `views/campus/teacher/index.vue` 新增教师表单中 `teacherId` 教师工号为必填项，并随 `POST /teacher/addTeacher` 请求提交给后端。
