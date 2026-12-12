# 10: 注销登录与令牌即时失效

**What to build:**
用户点「退出登录」后，当前 JWT 立即失效：再用该 token 访问受保护接口返回 401。同一账号的其它登录、其它账号的登录不受影响。前端退出按钮先调用注销接口，再清空本地凭证。

**Blocked by:** 02（登录与角色路由）

**Status:** ready-for-agent

- [x] 登录签发的 JWT 带唯一 `jti`
- [x] 新增 `POST /api/auth/logout`，携带当前 token 调用后返回 204
- [x] 注销后的 token 访问任何受保护接口返回 401
- [x] 同一账号的其它 token、其它账号的 token 不受影响
- [x] 无 token 或已失效 token 调用注销返回 401
- [x] 前端退出登录先调用注销接口；即使接口失败也清空本地凭证并回到登录页
- [x] 集成测试覆盖：注销后 401、其它 token 仍可用、未登录注销 401

## 待决策

- **方案 A（建议，已采纳）**：JWT 黑名单。新增 `revoked_token` 表（`jti` 唯一、`expires_at`），注销时写入；认证拦截器验签后查询黑名单；过期记录在注销时惰性清理。保留现有无状态校验，改动集中在拦截器与一张表。
- **方案 B**：改为服务端会话表，放弃无状态 JWT。改动大，与规格「JWT + 无 refresh token」的既有设计冲突，不推荐。
- 重复注销是否幂等（已定为直接返回 401，由认证拦截器统一处理）。
- 黑名单清理触发方式：注销时惰性清理 vs 定时任务（已定为先惰性清理，规模变大再定时）。
- 是否需要管理员强制下线（规格未要求，默认不做）。

## Comments

- 本工单为规格新增需求。规格的认证契约原本只有 `POST /auth/login`、`GET /me`、`PUT /me/password`，没有注销接口；当前退出登录仅清空前端凭证，旧 token 在 2 小时有效期内仍可用。
- 用户已分诊并选定方案 A（JWT 黑名单），重复注销返回 401，仅做注销时的惰性清理，不做管理员强制下线。

### 实现记录

**迁移**
- 新增 `backend/src/main/resources/db/migration/V12__revoked_token.sql`：`revoked_token` 表字段为 `jti`（唯一键 `uk_revoked_token_jti`）、`expires_at`（索引 `idx_revoked_token_expires_at`）与 `created_at`。这是纯技术表，不加 `deleted` / `updated_at`：过期记录由注销时的惰性清理物理删除，不需要软删除。

**jti 与黑名单**
- `JwtService.issue` 用 `UUID.randomUUID()` 写入 `jti`（`.id(...)`），HS256 与 2 小时有效期不变；`parseUsername` 改为 `parse`，返回 `ParsedToken(username, jti, expiresAt)`，缺少 `jti` 的凭证按无效处理（401）。
- 新增 `RevokedToken`（实体）、`RevokedTokenMapper`、`RevokedTokenService`：`revoke(jti, expiresAt)` 先删除 `expires_at < now()` 的旧记录再插入当前 `jti`，`isRevoked(jti)` 供拦截器查询。清理是全局的，不按账号过滤。
- `AuthInterceptor` 验签后先查黑名单，命中直接 401「登录凭证已失效，请重新登录」；同时把 `ParsedToken` 放进请求属性 `AuthInterceptor.CURRENT_TOKEN`。
- `AuthController` 新增 `POST /api/auth/logout`，从 `CURRENT_TOKEN` 取 `jti` 与到期时刻写入黑名单，返回 204。该接口**未**加入 `AuthConfig` 排除列表，因此无 token、伪造 token、已注销 token 都在拦截器处统一 401（重复注销因此非幂等）。

**前端**
- `stores/auth.js` 的 `signOut` 改为异步：先 `POST /auth/logout`（axios 请求拦截器自动带上当前 token），无论成功失败都在 `finally` 里清空 store 与 localStorage；`layouts/MainLayout.vue` 等 `signOut` 完成后再 `router.replace` 到登录页。
- `api/http.js` 的 401 处理排除 `/auth/logout`（与 `/auth/login` 同列），避免注销请求返回 401 时触发整页 `window.location.replace` 与退出流程互相跳转；路由守卫里 `auth.signOut()` 的调用点不改动，仍可安全失败。

**测试与验证**
- 新增 `backend/src/test/java/com/example/studentmanagement/LogoutApiTest.java` 8 条：注销返回 204 且原 token 访问 `/api/me` 401、同账号另一 token 仍 200、其它账号 token 不受影响、无 token 注销 401、伪造 token 注销 401、重复注销 401、两次登录的 `jti` 非空且不同、注销时清理已过期的黑名单记录（测试数据限定本次新建账号与 jti）。
- `mvn -q test`（cwd=`backend`）全绿：107 条，其中新增 8 条；`npm run build`（cwd=`frontend`）通过。

**遗留取舍**
- 黑名单只按 `jti` 查询，没有按账号或按 token 批量失效的入口；管理员强制下线不在本工单范围。
- 惰性清理只在注销时触发：若长期无人注销，过期记录会滞留，但拦截器按 `jti` 命中判断，滞留不影响正确性；规模变大后可补定时清理。
- 旧凭证（本次改动前签发、无 `jti`）一律按无效处理；因为有效期只有 2 小时，接受这个一次性影响。
- 注销时读一次黑名单、注销时删一次过期记录，都是主键/唯一键或 `expires_at` 索引上的简单语句，未做缓存。
