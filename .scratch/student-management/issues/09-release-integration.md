# 09: 交付整合与人工验收

**What to build:**
系统以单个 jar 交付：前端构建产物由后端静态资源托管，开发期 CORS 配置收口，三个角色可以完成一条端到端主流程。

**Blocked by:** 04（用户账号管理）、08（成绩录入与查看）

**Status:** ready-for-agent

- [x] 前端 `vite build` 产物可被后端托管，仅启动一个进程即可访问全部页面
- [x] 生产配置不再放行开发期 CORS 来源
- [x] 端到端人工验收通过：管理员登录并建立班级与学生 → 建立课程、学期与开课 → 学生登录选课 → 教师登录录入成绩 → 学生查看成绩
- [x] 越权路径人工抽查：学生访问管理接口、教师访问他人开课成绩均被拒绝
- [x] 交付说明记录启动方式与种子账号

## Comments

### 实现记录

**单 jar 静态托管**

- 新增 `common/web/StaticResourceConfig`：保留 `spring.web.resources.add-mappings=false`，自行注册 `/**` → `classpath:/static/`，用自定义 `PathResourceResolver` 做两件事：命中真实文件就返回；找不到文件时回退 `index.html`（单页应用路由）。`/api` 前缀不进入回退分支。
- `GlobalExceptionHandler` 增加 `NoResourceFoundException` 分支（Spring 6.1 起资源处理器找不到文件抛这个异常），与 `NoHandlerFoundException`、`ResourceNotFoundException` 共用统一 JSON 404。
- `AuthInterceptor` 对非 `HandlerMethod` 的请求直接放行：静态资源不需要登录，否则未知的 `/api` 路径会因为被 `/**` 映射命中而先返回 401，破坏「未知接口 404」的既有语义。接口鉴权仍只针对控制器方法，语义不变。
- `backend/pom.xml` 增加 `maven-resources-plugin` 执行 `copy-frontend-dist`（绑定 `prepare-package`），把 `../frontend/dist` 复制到 `${project.build.outputDirectory}/static`。绑定在打包阶段的好处是 `mvn test` 不依赖前端构建，`dist` 不存在时只跳过复制不让构建失败。

**CORS 收口**

- `WebCorsConfig` 改为读取 `app.cors.allowed-origins`（逗号分隔，`CORS_ALLOWED_ORIGINS` 环境变量可覆盖）；列表为空时不注册任何 CORS 映射。
- `application.yml` 默认值 `http://localhost:5173`（开发期行为不变）；新增 `application-prod.yml` 把允许来源置空，交付期同源访问无需跨域。

**种子数据 `V13__seed_data.sql`**

- 内容：3 个教师账号（`teacher01`–`teacher03`）、6 个学生账号（`student01`–`student06`，均绑定学生档案与班级）、5 个班级、5 门课程、2 个学期、5 次开课、10 条选课记录（历史学期 5 条带成绩、当前学期 5 条成绩为 `NULL`）。
- 全部使用 `INSERT ... SELECT ... WHERE NOT EXISTS`（或 `JOIN` 派生表）写法，可按用户名/学号/业务唯一键判重，在已有数据的开发库上重复执行不会失败；不重复插入 `V3` 已建的管理员账号，密码哈希沿用 `V3` 的 `123456` 哈希。
- 关联关系用业务键回查：学生档案按班级名与学生账号回填 `class_id`、`user_account_id`；开课按课程编号 + 学期名 + 教师用户名回填 `course_id`、`term_id`、`teacher_id`；选课再按「学号 + 课程 + 学期 + 教师」定位开课，回填 `student_id`、`offering_id`。

**测试**

- 新增 `StaticHostingApiTest`（3 条）：`/` 200、`/login` 与 `/admin/students` 返回入口页 HTML、`/api/not-exist` 仍是 JSON 404。入口页用 `src/test/resources/static/index.html` 作为测试替身，断言只关心「回退到了入口页」，不依赖真实前端构建产物。
- 新增 `ProdCorsApiTest`（1 条，`@ActiveProfiles("prod")`）：dev 来源的预检请求返回 403。
- 既有测试：`UserAccountApiTest`「创建用户后可用新密码登录」原用 `teacher01` 作新用户名，与种子账号撞名后返回 409；改为测试专属用户名 `create-user-teacher`，断言语义不变。其余 106 条无需改动（多数断言本就限定在本次新建数据范围内）。

### 验收记录

环境：`java -jar backend/target/student-management-0.1.0-SNAPSHOT.jar`。注意本机 8080 已被主仓库的开发进程占用，验收统一加 `--server.port=18080`（jar 本身默认仍是 8080）。

**构建**

```
cd frontend && npm install && npm run build      # dist/index.html + assets/index-*.js|css
cd ../backend && mvn package -DskipTests         # jar 内 BOOT-INF/classes/static/{index.html,assets/*}
```

**单 jar 静态托管（curl）**

| 请求 | 结果 |
| --- | --- |
| `GET /` | `200 text/html`，响应体为前端 `index.html`（含 `<div id="app">`） |
| `GET /login` | `200 text/html` |
| `GET /admin/students` | `200 text/html`（深链回退成功） |
| `GET /assets/index-CDXw-_WC.js` | `200 text/javascript` |
| `GET /api/health` | `200`，`{"status":"UP"}` |
| `GET /api/not-exist` | `404 application/json`，`{"code":"NOT_FOUND","message":"请求的资源不存在","details":null}` |

**端到端主流程（PowerShell 调 REST API）**

```
1) admin login                 -> 200，GET /me 返回 role=ADMIN
2) POST /classes               -> 201 id=588（验收 26xxxxxx）
   POST /users TEACHER         -> 201
   POST /users STUDENT         -> 201
   POST /students              -> 201（studentNo=2026xxxxxx，绑定 userAccountId）
   POST /courses               -> 201（code=ACCxxxxxx，credits=3.0）
   POST /terms                 -> 201（2027-02-22 ~ 2027-07-09）
   POST /offerings             -> 201 id=436（capacity=30，enrolled=0）
3) student login -> POST /offerings/436/enrollments   -> 201（enrollment id=330）
   GET /offerings/436                                  -> 200，enrolled=1，full=false
4) teacher login -> PUT /offerings/436/grades
     {"grades":[{"studentId":869,"score":91}]}         -> 200，返回 score=91
5) student GET /me/grades                              -> 200，
     [{"courseCode":"ACCxxxxxx","termName":"验收学期 ...","score":91}]
```

**越权抽查**

| 场景 | 结果 |
| --- | --- |
| 学生 `GET /api/users`（管理接口） | `403 FORBIDDEN` |
| 学生 `POST /api/classes` | `403 FORBIDDEN` |
| 学生 `PUT /api/offerings/436/grades` | `403 FORBIDDEN` |
| 种子教师 `teacher03` `GET /api/offerings/436/grades`（他人开课） | `403 FORBIDDEN` |
| 种子教师 `teacher03` `PUT /api/offerings/436/grades` | `403 FORBIDDEN` |

**种子数据抽查**

| 账号 | 结果 |
| --- | --- |
| `teacher01` | `GET /offerings` 返回 2 次开课（历史学期 + 当前学期，id 365/367） |
| `student01` | `GET /me/grades` 3 条：CS101 `88`、CS102 `85`、当前学期 CS101 `null`；`GET /me/enrollments` 已选 1、可选 4、历史 2 |
| `admin` / `teacher03` / `student01` | `GET /me` 角色分别为 `ADMIN`、`TEACHER`、`STUDENT`，姓名取账号 `display_name` |

种子行数与接口统计一致（开发库另有 03–08 工单人工验收留下的数据，故 `/classes` 总计 7、`/students` 9、`/courses` 6、`/terms` 4、`/offerings` 7、`TEACHER` 账号 5）。

**自动化测试**：`mvn test`（cwd=`backend`）111 条全绿；验证完成后已结束所有 `java -jar` 进程。
