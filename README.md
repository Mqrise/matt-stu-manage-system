# 学生管理系统

单校、单实例的学生管理系统：后端提供 REST API，前端提供 Web 界面，管理员、教师、学生三种角色各用一套工作界面。

**当前状态：工单 01–10 全部完成，三个角色可完成「建班级与学生 → 建课程/学期/开课 → 选课 → 录成绩 → 查成绩」的端到端流程。学生档案与登录账号的绑定已补齐，且新增学生默认「建档即开号」（见文末「学生档案与登录账号绑定」）。**

需求范围见[规格](.scratch/student-management/spec.md)，逐张工单在[工单目录](.scratch/student-management/issues/)。

## 环境前提

| 项     | 要求   | 说明                                                                                         |
| ----- | ---- | ------------------------------------------------------------------------------------------ |
| JDK   | 17   | Maven 必须指向 JDK 17（本机 `JAVA_HOME` 指向 jdk17）                                              |
| Maven | 3.8+ | 本机 3.8.8                                                                                   |
| MySQL | 8.x  | 库 `student_management`，连接信息见 [application.yml](backend/src/main/resources/application.yml) |
| Node  | 24   | 本机 24.15.0，Vite 5 要求 Node 18+                                                             |

开发期端口：后端 8080，前端 5173。开发期 CORS 只放行 `http://localhost:5173`（交付配置不放行任何来源，见[交付与启动](#交付与启动)）。

## 上手步骤

每步都有完成标准，四步全过说明本地环境可用。

1. **准备数据库**：`mysql -uroot -p123456 -e "CREATE DATABASE IF NOT EXISTS student_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci; select 1"` 返回结果即成功。库不存在时这一步会建出来，已存在则无副作用；建表交给 Flyway，不要手动建业务表。
2. **跑后端测试**：`cd backend` 后 `mvn test`，131 条集成测试全绿，日志出现 `Successfully applied 13 migrations`（空库首次执行时）。
3. **起后端**：`mvn spring-boot:run`，`curl http://localhost:8080/api/health` 返回 `{"status":"UP"}`。
4. **起前端**：`cd frontend` 后 `npm install` 与 `npm run dev`，浏览器打开 `http://localhost:5173` 能看到登录页，用 `admin` / `123456` 登录进入管理员工作台。

## 交付与启动

### 单 jar（交付方式）

前端构建产物由 Spring Boot 静态资源托管，只需启动一个进程。构建顺序固定：先前端、后后端。

```
cd frontend && npm install && npm run build     # 产出 frontend/dist
cd ../backend && mvn package -DskipTests         # 把 dist 复制进 jar 的 classpath:/static/
java -jar target/student-management-0.1.0-SNAPSHOT.jar
```

- 访问 `http://localhost:8080/` 即前端登录页；`/login`、`/admin/students` 等前端路由直接刷新也能打开（单页应用回退到 `index.html`）。
- `/api/**` 的未知路径仍返回统一 JSON 404（`{"code":"NOT_FOUND",...}`），不会回退成页面。
- `frontend/dist` 不存在时后端构建照常成功，只是 jar 里没有前端页面。
- 交付配置用 prod profile 启动：`java -jar target/*.jar --spring.profiles.active=prod`。

### 种子账号（`V13__seed_data.sql`，密码统一 `123456`）

| 用户名 | 角色 | 姓名 | 说明 |
| --- | --- | --- | --- |
| `admin` | 管理员 | 系统管理员 | 由 `V3__seed_admin_user.sql` 预置 |
| `teacher01` / `teacher02` / `teacher03` | 教师 | 王建国 / 李慧敏 / 赵志强 | 分别有历史学期与当前学期的开课 |
| `student01`–`student06` | 学生 | 张伟 / 李娜 / 王强 / 刘洋 / 陈静 / 杨帆 | 已绑定学生档案与班级 |

种子数据还包含 5 个班级、5 门课程、2 个学期（`2025-2026 学年第二学期`为历史学期、`2026-2027 学年第一学期`为当前学期）、5 次开课与对应选课：历史学期已出分，当前学期成绩为 `null`（待录入）。脚本全部使用「不存在才插入」的写法，可在已有数据的库上重复执行。

### 开发期双进程

`cd backend && mvn spring-boot:run`（8080）+ `cd frontend && npm run dev`（5173），前端 `/api` 由 Vite 代理到 8080，无需跨域配置即可联调。

### CORS

- 开发期（默认 profile）：`app.cors.allowed-origins` 默认 `http://localhost:5173`，可用环境变量 `CORS_ALLOWED_ORIGINS` 覆盖（逗号分隔多个来源）。
- 交付期（`--spring.profiles.active=prod`）：`application-prod.yml` 把允许来源置空，前后端同源不需要跨域；确需额外来源时用 `CORS_ALLOWED_ORIGINS` 显式列出。

## 目录结构

```
backend/   Spring Boot 工程，含 Flyway 迁移（src/main/resources/db/migration）
frontend/  Vite + Vue 3 工程
.scratch/student-management/  规格与本特性全部工单
prototype/  一次性原型，仅作 UI 参考，不晋级为生产代码
docs/  agents 约定与 ADR
```

## 当前进度与下一步

工单之间的阻塞关系（数字是 [issues](.scratch/student-management/issues/) 下的文件名前缀）：

```
02 → 03 / 04 / 05        05 → 06        03 + 06 → 07 → 08        04 + 08 → 09
02 → 10（注销与令牌即时失效）
```

**工单 01–10 全部完成**，交付形态为单 jar（见上文「交付与启动」）。后续若要继续演进，优先处理各工单「交接要点」里记录的取舍项（唯一键不含软删除、班级学生数逐行统计、下拉一次性取 100 条等）。

## 交接要点

### 工单 01 留下的取舍

- **后端已升级到 Spring Boot 3.3.13 + Java 17**。Boot 3.3 自带 Flyway 10.10.0，不再覆盖 `flyway.version`；MyBatis-Plus 改用 `mybatis-plus-spring-boot3-starter`；`javax.*` 导入已迁移为 `jakarta.*`。升级后 `mvn test` 10 条测试仍全绿。
- **基线迁移 `V1__baseline.sql` 只建版本基线**（`SELECT 1`）。业务表按工单各自建表，例如用户账号表属于工单 02，不要集中到 V1。
- **为让未知路径也返回统一 404**，`application.yml` 里设了 `spring.mvc.throw-exception-if-no-handler-found=true` 与 `spring.web.resources.add-mappings=false`。后半句会关掉静态资源映射，**工单 09 做 jar 内前端托管时必须重新调整**——工单 09 已按此保留 `add-mappings=false`，改由 `StaticResourceConfig` 自行注册 `/**` 映射并做单页应用回退，未知的 `/api` 路径仍返回统一 JSON 404。
- **分页基座 `PageQuery` 目前没有真实使用者**，解析与校验由测试内的探针接口验证；工单 03 的第一个列表接口落地后，探针可以删掉。
- **只有一个数据库** `student_management`，开发与测试共用，集成测试靠事务回滚隔离。若后续要拆测试库，改 `application.yml` 并让测试读独立 profile。
- **连接密码明文写在 `application.yml`**，仅限本地练手环境；引入部署环境前应先外置为环境变量。
- 种子数据最初只预置了管理员 `admin` / `123456`（`V3__seed_admin_user.sql`）。规格里的完整种子集（3 教师、6 学生、5 班级、5 课程、2 学期、5 次开课）由工单 09 的 `V13__seed_data.sql` 补齐，清单见上文「交付与启动」。

### 工单 02 留下的取舍

- **认证用自建拦截器 + JWT，不引入 Spring Security 过滤器链**。只引入 `spring-security-crypto` 使用 BCrypt；权限判断在后续工单按角色处理，未认证统一 401。
- **用户账号表带 `display_name`**，`GET /api/me` 的「姓名」取自该字段。学生、教师档案表尚未建立，未来一对一关联时不要另起名字字段。
- **`/api/**` 默认受保护**，公开接口必须显式加入 `AuthConfig` 的排除列表（目前是登录与健康检查）。
- **JWT 密钥可用 `JWT_SECRET` 环境变量覆盖**，`application.yml` 里的默认值仅供本地开发，上线前必须替换。
- **前端 `/api` 走 Vite 代理**到 8080；工单 09 的单 jar 同源托管直接复用了这个相对路径。
- **角色默认页目前是占位页**（`/admin`、`/teacher`、`/student`）。后续工单把新页面登记到 `frontend/src/auth/roles.js` 的菜单表，并用路由 `meta.roles` 声明可访问角色。
- **目前只预置管理员账号**（工单 09 已补齐教师与学生账号，见「交付与启动」）。教师、学生角色的菜单过滤与越权拦截在种子账号齐全后可人工验收。
- **退出登录目前只清空前端凭证**，服务端不做失效处理，旧 token 在有效期内仍可用。**工单 10 已实现注销接口与令牌即时失效**（`V12__revoked_token.sql`），此条仅作历史记录。

### 工单 03–05 留下的取舍

- **新增迁移 V4–V8**：`V4__class.sql`（`classroom`，避开 `class` 关键字）、`V5__student.sql`、`V6__course.sql`、`V7__term.sql`、`V8__class_grade_and_head_teacher.sql`（班级补充年级与班主任）。已在旧库上顺序执行，`mvn test` 与 `mvn spring-boot:run` 都会自动迁移。
- **权限分两类**：班级增删改与列表、学生列表与写操作、用户账号管理统一 `@RequireRole(ADMIN)`；班级详情额外放行给该班级的学生本人；课程与学期的读接口对所有已登录角色开放，写接口用方法级 `@RequireRole(ADMIN)` 收紧。方法级注解优先于类级，新增接口时注意别被类级注解误伤。
- **学生详情放开给学生本人**：服务层比对 `student.user_account_id` 与当前账号 id，不匹配返回 403。教师读取学生档案与班级详情目前同样是 403，数据范围控制留到工单 06/07。
- **删除学生时同步禁用关联账号**，否则已归档学生仍可登录；学生与账号的绑定字段 `user_account_id` 在新增/编辑接口中原先只做透传、前端不暴露，**现已补齐前端入口与服务端校验**，见文末「学生档案与登录账号绑定」。
- **唯一键不含软删除**：`student_no`、`classroom.name`、`course.code`、`term.name` 的唯一键覆盖已软删除行，删除后用同样的值重建会返回 409。若要允许复用，需要改成「未删除行唯一」的写法（例如唯一键加上 `deleted` 或改用应用层校验）。
- **分页基座 `PageQuery` 已被真实接口使用**，`ProjectSkeletonApiTest` 里的分页探针仍在（仍计入 10 条骨架测试），可以后续清理。
- **班级列表的学生数是逐行统计**，分页 10 条时是 10 次 count 查询；数据量上来后应改成一次 `group by` 聚合。
- **前端新增四个管理页**：`StudentsView.vue`、`ClassesView.vue`、`CoursesView.vue`（课程/学期两个 tab，工单 06 追加「开课」tab）、`UserAccountsView.vue`，并填充了顶栏的「修改密码」对话框。菜单与路由在 02 已登记，本次只是替换占位组件。
- **工单 03–05 结束时测试总量 65 条**：`AuthApiTest` 8、`ClassroomStudentApiTest` 19、`CourseTermApiTest` 14、`UserAccountApiTest` 14、`ProjectSkeletonApiTest` 10。集成测试共用开发库 `student_management`，靠 `@Transactional` 回滚隔离，不要在其中写不可回滚的 DDL。
- **规格里的「排序字段走白名单」当时尚未实现**：四个列表接口都固定按 id 升序，没有排序参数。工单 03–05 未要求排序。**已在集成分支审查修复中落地**，见文末「集成分支审查修复记录」。

### 工单 06 留下的取舍

- **新增迁移 `V9__offering.sql`**：`offering` 表字段为 `course_id`、`term_id`、`teacher_id`、`capacity`，唯一键 `uk_course_term_teacher(course_id, term_id, teacher_id)`；`teacher_id` 指向 `user_account.id` 且要求角色为 `TEACHER`，教师取账号的 `display_name`。唯一键同样覆盖软删除行，删除后重建同样的开课会返回 409。
- **`enrolled` 与 `full` 曾是占位值**：选课表属工单 07，当时开课响应里的 `enrolled` 固定为 0。**工单 07 已改为按 `enrollment` 表统计**，前端无需改动。
- **教师的数据范围在服务层强制**：`GET /api/offerings` 对教师忽略传入的 `teacherId`，用当前登录账号 id 覆盖；教师读取他人开课详情返回 403。新增选课、成绩接口时应沿用「服务层校验归属」而非只靠角色注解。
- **`GET /api/users` 增加可选 `role` 筛选**（仍是 `@RequireRole(ADMIN)`）：前端开课对话框的教师下拉用它取值，`role` 非法值会落到统一 400。教师、学生角色本身没有用户列表接口。
- **前端开课 tab 的下拉一次性取前 100 条**：课程、学期、教师三个下拉都按 `size=100` 拉取且没有远程搜索，数据量超出后需要改成远程搜索接口。
- **测试隔离的一条教训**：`ClassroomStudentApiTest` 曾以「学生表全局为空」为断言前提，库里有手工验收数据时（例如管理员在页面上建的学生）就会误报。凡是共用开发库的集成测试，断言都应限定在本次新建的数据范围内。
- **测试总量 75 条**：在 65 条基础上新增 `OfferingApiTest` 10 条，覆盖开课 CRUD、唯一冲突 409、容量非法 400、引用不存在 404、教师越权写 403、教师只读本人、学生可读、未登录 401 与用户按角色筛选。

### 工单 09 留下的取舍

- **静态托管由 `StaticResourceConfig` 自己注册 `/**` 映射**（`add-mappings` 仍为 `false`）：命中真实文件就返回文件，否则回退 `index.html`；`/api` 前缀不参与回退，未知接口路径由全局异常处理器返回统一 JSON 404。因此认证拦截器对「非 `HandlerMethod`」的请求直接放行（静态资源不需要登录），接口鉴权语义不变。
- **前端产物在 `prepare-package` 阶段复制**进 `target/classes/static`，所以 `mvn test` 不依赖前端构建；`frontend/dist` 缺失时只跳过复制。
- **CORS 来源改为可配置**（`app.cors.allowed-origins`）：开发默认放行 5173，prod profile 置空即不放行任何来源。跨域测试分两个 profile 各断言一次。
- **种子脚本 `V13__seed_data.sql` 全部是「不存在才插入」**，可在已有数据的库上重复执行；学期日期以 `2026-2027 学年第一学期`为当前学期，若当前日期超出该学期，学生端「可选开课」会变空，属于预期行为。
- **测试总量 111 条**：在 107 条基础上新增 `StaticHostingApiTest` 3 条与 `ProdCorsApiTest` 1 条。`UserAccountApiTest` 里「创建用户」用的用户名改为 `create-user-teacher`，避免与种子账号 `teacher01` 撞名。

### 工单 07/08/10 留下的取舍

- **`accept-float-as-int=false` 是全局 Jackson 设置**：为了让成绩 `85.5` 返回 400 而不是被静默截断成 `85`，`application.yml` 关闭了「小数转整数」。副作用是所有接口的整数字段都不再接受小数（`capacity`、`1.5` 之类的请求直接 400），这是有意收紧，不是成绩接口的局部配置。
- **开课名单、成绩单、我的选课不分页**：`GET /offerings/{id}/enrollments`、`GET /offerings/{id}/grades` 返回完整数组，因为名单规模受开课容量约束，且「录入成绩」需要一次取全整张表来批量提交与回显；`GET /me/enrollments` 还要一次算出已选/可选/历史三组。真要超出容量设定时再改分页或远程搜索。
- **成绩提交体是 `{grades: [{studentId, score}]}`**：规格字面写「批量提交 `{studentId, score}` 列表」，实现用 `grades` 包一层，好处是请求体仍是对象、以后能加字段（例如按学期提交），前端按此实现。差异只在信封，语义未变。
- **`revoked_token` 不加软删除与 `updated_at`**：它是 JWT 黑名单，只在注销时插入、到期后被惰性清理物理删除，没有「修改」语义；加软删除会让 `jti` 唯一键与清理逻辑都变复杂。这是与业务表软删除惯例的有意例外，见 `V12__revoked_token.sql` 注释。
- **种子学期日期与「可选开课」联动**：`V13__seed_data.sql` 把 `2026-2027 学年第一学期`（`2026-09-07`–`2027-01-15`）当作当前学期，学生端「可选开课」只列 `term.end_date` 不早于今天的开课。当前日期超出该区间时「可选开课」为空属于预期行为。要长期演示得改种子学期日期；改动已应用的迁移会触发 Flyway 校验和校验，需要对开发库做一次性历史对齐（见下节）。
- **教师的数据范围只落到「开课」一级（规格冲突，需产品决策）**：规格要求教师读「自己任课的班级/学生」，但数据模型里 `offering` 只关联 `course`/`term`/`user_account`，与 `classroom` 没有任何关联字段，无法在不臆造关系的前提下实现。因此教师读学生档案与班级详情仍返回 403，等产品补出「开课↔班级」的关联后再实现。
- **排序字段白名单**：六个分页列表已支持 `sort` + `order`（`asc`/`desc`），非法字段或方向返回 400 `INVALID_PARAMETER`，缺省仍按 id 升序；允许字段见各 Service 顶部的 `SORTS` 常量，联表字段（班级名、课程名、教师名）不参与排序。

### 集成分支审查修复记录（`fix/review-findings`）

- **退课后可复选同一开课**：`enrollment` 唯一键覆盖软删除行，原来退课后复选会命中唯一键返回 409「数据已存在」。现在 `EnrollmentService.enroll` 先用 `EnrollmentMapper.selectIncludingDeleted` 查含软删除的记录：命中未删除记录仍返回 409，命中已退课记录则恢复原记录（`deleted = 0` 并刷新时间戳），不再插入新行。
- **选课限制在当前学期**：`POST /api/offerings/{id}/enrollments` 增加服务端校验，开课所属学期 `end_date` 早于今天返回 409（统一错误响应）。测试里的学期日期改为相对今天计算以避免时间漂移，历史选课场景改为直接落库构造。
- **成绩批量提交加事务**：`GradeService.submit` 加 `@Transactional`，并改为先定位全部选课记录再统一写入，批量中任一 `studentId` 不在该开课名单时整批不落库（仍返回 404）。
- **`Enrollment` 实体补齐 `updatedAt`**：表早有 `updated_at` 列，实体此前漏字段，现与 `Student`/`Classroom` 写法一致。
- **学生详情回填选课与成绩**：`GET /api/students/{id}` 改用 `StudentDetailResponse`，新增 `enrollments`（`offeringId`、`courseCode`、`courseName`、`termName`、`score`，待录入为 `null`）；管理员可读全部，学生只能读自己，教师仍 403。前端学生详情抽屉新增「选课与成绩」表格，待录入显示标签。
- **排序白名单**：`PageQuery` 增加 `sort`/`order`，新增 `SortWhitelist` 与 `InvalidParameterException`（→ 400 `INVALID_PARAMETER`），六个列表接口统一接入。
- **`V13__seed_data.sql` 补齐 `deleted = 0`**：第 8 段（选课）的 `user_account`、`offering` 两个 JOIN 原来漏了 `deleted = 0`，会把软删除的账号/开课关联进来，已补上；脚本头部补充了「JOIN 一律带 `deleted = 0`，`WHERE NOT EXISTS` 守卫刻意不带」的口径说明。守卫不加过滤是有原因的：各业务表唯一键覆盖软删除行，给守卫加 `deleted = 0` 会在软删除数据存在时触发唯一键冲突，脚本反而无法重复执行。
- **改动已应用的迁移会撞 Flyway 校验和（一次性对齐，无自动 repair）**：V13 在交付前被补正，本地开发库的 `flyway_schema_history` 与之校验和不一致，直接启动会报 `Migration checksum mismatch`。处理方式是**一次性**对齐：`DELETE FROM flyway_schema_history WHERE version = '13';` 后重跑 `mvn test`，让 Flyway 重新应用 V13（脚本幂等，重复执行不报错，也不会重复插入数据）。代码里不保留任何自动 repair 机制——自动 repair 会在迁移执行到一半失败时也触发重试，可能重复执行数据迁移，并且永久放弃「已应用脚本被误改」的校验。其它环境（含全新库）无需任何额外操作。
- **测试总量 118 条**：在 111 条基础上新增 7 条（`EnrollmentApiTest` 2、`GradeApiTest` 2、`ListSortingApiTest` 3）。

### 学生档案与登录账号绑定

- **问题**：规格要求「用户账号与学生档案一对一」，但此前前端表单没有「关联登录账号」字段（`userAccountId` 恒为 `null`），后端也不校验绑定关系。先建学生还是先建学生账号都会产生「孤儿档案 + 未绑定账号」，学生登录后调 `GET /api/me/enrollments` 会拿到 403「当前账号未绑定学生档案」。
- **绑定入口在「学生管理」页**：新增/编辑学生的对话框里有「关联登录账号」下拉，数据取自 `GET /api/users?role=STUDENT&unbound=true&size=100`（只列未绑定的学生账号），清空即不绑定或解绑；编辑已绑定档案时当前账号不在该列表里，前端用学生响应里的 `accountUsername` 补一个选项。用户账号页只做提示（「学生档案」列显示已绑定/未绑定），不在那里建立绑定。
- **接口变化**：学生请求体沿用既有 `userAccountId`（`null` 表示不绑定/解绑，更新时允许清空）；`StudentResponse` 与 `StudentDetailResponse` 增加 `accountUsername`（列表一次批量补齐账号用户名，不逐行查询）；`UserResponse` 增加 `boundStudent`（非学生账号恒为 `false`，同样批量查询，无 N+1）；`GET /api/users` 增加可选 `unbound` 参数，`unbound=true` 时用一次子查询排除已被未删除学生档案引用的账号。
- **校验语义**（`StudentService.create/update`，`userAccountId` 非空时）：账号不存在或已软删除 → 404；账号角色不是 `STUDENT` → 400 `INVALID_PARAMETER`；该账号已被其它未删除学生档案绑定 → 409；传 `null` 不校验直接解绑。档案软删除后账号重新变成「未绑定」（`student.deleted = 0` 才参与判断）。
- **解绑依赖 `Student.userAccountId` 的 `updateStrategy = ALWAYS`**：MyBatis-Plus 默认忽略 null 字段，不加这条注解 `updateById` 永远写不进 `null`，解绑会静默失效。
- **无需新迁移**：`V5__student.sql` 已有 `idx_student_user_account_id`，`unbound` 子查询与绑定唯一性校验都走该索引。
- **测试总量 126 条**：新增 `StudentAccountBindingApiTest` 8 条（绑定成功并回显账号名、账号不存在/已删除 404、非学生角色 400、重复绑定 409、解绑、`unbound` 筛选与 `boundStudent` 标记、学生列表回填 `accountUsername`）。

### 建档即开号（新增学生默认创建登录账号）

- **规则**：管理员新增学生时，表单里「同时创建登录账号（用户名=学号）」默认勾选。保存后由后端在同一事务内创建并绑定一个学生账号：用户名=学号、显示名=学生姓名、角色 `STUDENT`、启用。取消勾选则不建号（也可以改为关联已有账号）。
- **优先级**：显式传了 `userAccountId` → 按既有校验绑定该账号且不建号；否则缺省或 `autoCreateAccount=true` → 自动开号；显式 `autoCreateAccount=false` → 只建档案不建号。编辑（PUT）不自动建号，`autoCreateAccount` 被忽略。
- **用户名与密码**：用户名固定为学号；初始密码取 `app.student.default-password`（默认 `123456`，可用环境变量 `STUDENT_DEFAULT_PASSWORD` 覆盖），与其他账号一样以 BCrypt 存储。改密码走用户账号页的「重置密码」（`POST /api/users/{id}/reset-password`）或账号本人在顶栏改密码。
- **接口契约**：`POST /api/students` 请求体新增可选 `autoCreateAccount`（布尔，缺省 `true`）；响应改为创建专用结构 `StudentCreateResponse`，在列表字段之上多一个 `initialPassword`，仅本次自动建号时非空、其余情况为 `null`。列表与详情响应的结构未变。
- **冲突语义**：学号与已有 `user_account.username` 重复时返回 409「登录账号已存在，用户名与学号相同」，不会静默复用别的账号。唯一键覆盖软删除行，所以已软删除的同名账号也会命中 409。
- **事务**：学生插入与账号插入在 `StudentService.create` 的同一 `@Transactional` 内，任一失败整体回滚，不会留下「有账号没档案」或「有档案没账号」的半成品。
- **取消勾选后怎么补账号**：编辑该学生 → 「登录账号」下拉里选一个未绑定的学生账号（下拉取 `GET /api/users?role=STUDENT&unbound=true`）；如需新账号，先在「用户账号」页建一个学生账号再回来绑定（此时用户名由管理员自定，不强制等于学号）。
- **测试总量 131 条**：新增 `StudentAutoAccountApiTest` 5 条（缺省自动开号且能用学号+初始密码登录、显式关闭不建号、显式传账号只绑定不建号、学号与账号同名 409、账号插入失败时学生与账号一并回滚）。回滚用例不参与测试事务（`Propagation.NOT_SUPPORTED`）才能观察到真实回滚，自建数据在 `finally` 里物理清理，因此该用例会短暂提交一行班级与软删除学生记录后再删除。

## 文档索引
- [规格](.scratch/student-management/spec.md)：范围、数据模型、权限矩阵、API 契约、测试决策
- [工单目录](.scratch/student-management/issues/)：01–10，逐张实现
- [术语表](GLOSSARY.md)：领域术语以此为准
- [课程与开课分离的决策](docs/adr/0001-course-and-offering.md)
- [AGENTS.md](AGENTS.md)：agent 在本仓库的工作约定（工单追踪、分诊标签、领域文档）
