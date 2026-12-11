# 04: 用户账号管理

**What to build:**
管理员可以维护**用户账号**：新增、修改、禁用、重置密码；教师与学生可以修改自己的密码。被禁用或删除的账号无法再登录。

**Blocked by:** 02（登录与角色路由）

**Status:** ready-for-agent

- [x] 用户账号接口支持增删改查与禁用，用户名唯一
- [x] 管理员可重置任意账号密码；重置后旧密码登录失败、新密码成功
- [x] 教师与学生可修改自己的密码，改密后需用新密码登录
- [x] 账号禁用或删除后登录返回 401
- [x] 非管理员访问用户账号管理接口返回 403
- [x] 前端交付用户账号页，并在登录后提供「修改密码」入口
- [x] 集成测试覆盖：重置密码、禁用后登录失败、改密、越权 403

## Comments

### 实现记录

- 复用 `user_account` 表，不新增迁移。后端新增 `user` 包：`UserService`、`UserAccountController`（`/api/users`，类级 `@RequireRole(ADMIN)`）、`MePasswordController`（`PUT /api/me/password`）。
- 管理员接口：列表（`keyword` 模糊匹配用户名或姓名、分页、不返回密码）、新增（用户名唯一 409、密码 6–32）、修改姓名/角色/启用状态（用户名不可改）、软删除、重置密码（6–32）。为防误操作，不允许禁用或删除当前登录账号，返回 409。
- 自助改密对所有已登录角色开放，原密码错误返回 400「原密码错误」；因共享的 `GlobalExceptionHandler` 不透出该文案，控制器直接构造 `ApiError` 响应，未改公共异常处理。
- 禁用与软删除都会让登录返回 401，且已签发的 token 会因 `AuthService.findActiveAccount` 找不到有效账号而立即失效。
- 前端：`UserAccountsView.vue` 提供列表、搜索、新增/编辑、启用停用、删除与重置密码；`PasswordChangeDialog.vue` 挂在 `MainLayout` 顶栏的「修改密码」入口，表单校验两次输入一致。
- 已验证：`UserAccountApiTest` 14 条集成测试全绿；全量 `mvn test` 65 条通过；`npm run build` 通过；浏览器验收用户账号页与管理员菜单正常。
