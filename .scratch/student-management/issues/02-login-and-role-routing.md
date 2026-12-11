# 02: 登录与角色路由

**What to build:**
用户可以登录系统。管理员、教师、学生用同一个登录页，登录后按**角色**进入各自的默认页面，菜单只显示该角色可访问的入口；未登录访问任何页面会回到登录页，凭证过期后同样要求重新登录。

**Blocked by:** 01（工程骨架与测试基座）

**Status:** ready-for-agent

- [x] 建立**用户账号**表（用户名唯一、BCrypt 密码、角色、启用状态）并预置管理员账号
- [x] 登录接口校验成功返回 JWT；凭证有效期 2 小时
- [x] 密码错误与账号不存在返回同样的 401 与提示文案
- [x] 无 token、伪造 token、过期 token 访问受保护接口均返回 401
- [x] `GET /me` 返回当前账号的用户名、姓名、角色
- [x] 前端登录页可用，登录成功后进入角色默认页
- [x] 前端路由守卫拦截未登录访问；菜单按角色过滤
- [x] 集成测试覆盖：登录成功、密码错误 401、无 token 401

## Comments

### 实现记录

- 数据表：`V2__user_account.sql` 建立 `user_account`（用户名唯一、`password_hash`、`display_name`、`role`、`enabled`、软删除与时间戳）；`V3__seed_admin_user.sql` 预置管理员 `admin` / `123456`（BCrypt）。
- 密码使用 `spring-security-crypto` 的 `BCryptPasswordEncoder`，只引入加密模块，不引入 Spring Security 过滤器链。
- JWT 使用 jjwt 0.12.6（HS256，2 小时，无 refresh token）。密钥取 `app.jwt.secret`，可通过 `JWT_SECRET` 环境变量覆盖，默认值仅限本地开发。
- 认证由 `AuthInterceptor` 承担，覆盖 `/api/**`，排除 `/api/auth/login` 与 `/api/health`；未带、伪造、过期 token 以及禁用账号统一返回 401 `{code:"UNAUTHORIZED"}`。
- 登录失败（账号不存在、密码错误、账号禁用）统一返回 401 与「用户名或密码错误」；`GET /api/me` 返回 `{username, name, role}`，角色取值为 `ADMIN` / `TEACHER` / `STUDENT`。
- 前端新增 Vue Router、Pinia、axios、Element Plus：登录页、按角色进入 `/admin`、`/teacher`、`/student` 默认页，路由守卫拦截未登录与越权访问，菜单按角色过滤，收到 401 清空凭证并回到登录页。
- 开发期前端通过 Vite 代理把 `/api` 转发到 `http://localhost:8080`；生产环境同源托管的前端继续使用 `/api` 相对路径。
- 验证结果：`mvn test` 18 条集成测试全绿（新增 `AuthApiTest` 8 条）；`npm run build` 通过；浏览器人工验收登录、错误提示、守卫重定向与管理员菜单过滤均符合预期。
