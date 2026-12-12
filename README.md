# 学生管理系统

单校、单实例的学生管理系统：后端提供 REST API，前端提供 Web 界面，管理员、教师、学生三种角色各用一套工作界面。

**当前状态：工单 01（工程骨架与测试基座）、02（登录与角色路由）、03（班级与学生管理）、04（用户账号管理）、05（课程与学期）、06（开课管理）已完成。**

需求范围见[规格](.scratch/student-management/spec.md)，逐张工单在[工单目录](.scratch/student-management/issues/)。

## 环境前提

| 项     | 要求   | 说明                                                                                         |
| ----- | ---- | ------------------------------------------------------------------------------------------ |
| JDK   | 17   | Maven 必须指向 JDK 17（本机 `JAVA_HOME` 指向 jdk17）                                              |
| Maven | 3.8+ | 本机 3.8.8                                                                                   |
| MySQL | 8.x  | 库 `student_management`，连接信息见 [application.yml](backend/src/main/resources/application.yml) |
| Node  | 24   | 本机 24.15.0，Vite 5 要求 Node 18+                                                             |

开发期端口：后端 8080，前端 5173。CORS 只放行 `http://localhost:5173`。

## 上手步骤

每步都有完成标准，四步全过说明本地环境可用。

1. **准备数据库**：`mysql -uroot -p123456 -e "CREATE DATABASE IF NOT EXISTS student_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci; select 1"` 返回结果即成功。库不存在时这一步会建出来，已存在则无副作用；建表交给 Flyway，不要手动建业务表。
2. **跑后端测试**：`cd backend` 后 `mvn test`，75 条集成测试全绿，日志出现 `Successfully applied 9 migrations`（空库首次执行时）。
3. **起后端**：`mvn spring-boot:run`，`curl http://localhost:8080/api/health` 返回 `{"status":"UP"}`。
4. **起前端**：`cd frontend` 后 `npm install` 与 `npm run dev`，浏览器打开 `http://localhost:5173` 能看到登录页，用 `admin` / `123456` 登录进入管理员工作台。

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
02 → 10（注销与令牌即时失效，待评估）
```

**工单 01–06 已完成**。下一步是 07（选课），它依赖 05 与 06；随后 08，09 依赖 04 与 08。工单 10 为新增需求，需先评估方案，不阻塞上述工单。

## 交接要点

### 工单 01 留下的取舍

- **后端已升级到 Spring Boot 3.3.13 + Java 17**。Boot 3.3 自带 Flyway 10.10.0，不再覆盖 `flyway.version`；MyBatis-Plus 改用 `mybatis-plus-spring-boot3-starter`；`javax.*` 导入已迁移为 `jakarta.*`。升级后 `mvn test` 10 条测试仍全绿。
- **基线迁移 `V1__baseline.sql` 只建版本基线**（`SELECT 1`）。业务表按工单各自建表，例如用户账号表属于工单 02，不要集中到 V1。
- **为让未知路径也返回统一 404**，`application.yml` 里设了 `spring.mvc.throw-exception-if-no-handler-found=true` 与 `spring.web.resources.add-mappings=false`。后半句会关掉静态资源映射，**工单 09 做 jar 内前端托管时必须重新调整**。
- **分页基座 `PageQuery` 目前没有真实使用者**，解析与校验由测试内的探针接口验证；工单 03 的第一个列表接口落地后，探针可以删掉。
- **只有一个数据库** `student_management`，开发与测试共用，集成测试靠事务回滚隔离。若后续要拆测试库，改 `application.yml` 并让测试读独立 profile。
- **连接密码明文写在 `application.yml`**，仅限本地练手环境；引入部署环境前应先外置为环境变量。
- 种子数据只预置了管理员 `admin` / `123456`（`V3__seed_admin_user.sql`）。规格里写了完整种子集（3 教师、6 学生、5 班级、5 课程、2 学期、5 次开课），但**没有任何一张工单明确认领它**，只有工单 09 提到交付说明记录种子账号。接手时建议把完整种子脚本显式挂到工单 09 或单独补一张工单。

### 工单 02 留下的取舍

- **认证用自建拦截器 + JWT，不引入 Spring Security 过滤器链**。只引入 `spring-security-crypto` 使用 BCrypt；权限判断在后续工单按角色处理，未认证统一 401。
- **用户账号表带 `display_name`**，`GET /api/me` 的「姓名」取自该字段。学生、教师档案表尚未建立，未来一对一关联时不要另起名字字段。
- **`/api/**` 默认受保护**，公开接口必须显式加入 `AuthConfig` 的排除列表（目前是登录与健康检查）。
- **JWT 密钥可用 `JWT_SECRET` 环境变量覆盖**，`application.yml` 里的默认值仅供本地开发，上线前必须替换。
- **前端 `/api` 走 Vite 代理**到 8080；工单 09 同源托管时相对路径可直接复用。收到 401 会清空本地凭证并回到登录页。
- **角色默认页目前是占位页**（`/admin`、`/teacher`、`/student`）。后续工单把新页面登记到 `frontend/src/auth/roles.js` 的菜单表，并用路由 `meta.roles` 声明可访问角色。
- **目前只预置管理员账号**。教师、学生角色的菜单过滤与越权拦截要等完整种子脚本或工单 04 新增账号后才能人工验收。
- **退出登录目前只清空前端凭证**，服务端不做失效处理，旧 token 在有效期内仍可用。注销接口与令牌即时失效见工单 10（待评估）。

### 工单 03–05 留下的取舍

- **新增迁移 V4–V8**：`V4__class.sql`（`classroom`，避开 `class` 关键字）、`V5__student.sql`、`V6__course.sql`、`V7__term.sql`、`V8__class_grade_and_head_teacher.sql`（班级补充年级与班主任）。已在旧库上顺序执行，`mvn test` 与 `mvn spring-boot:run` 都会自动迁移。
- **权限分两类**：班级增删改与列表、学生列表与写操作、用户账号管理统一 `@RequireRole(ADMIN)`；班级详情额外放行给该班级的学生本人；课程与学期的读接口对所有已登录角色开放，写接口用方法级 `@RequireRole(ADMIN)` 收紧。方法级注解优先于类级，新增接口时注意别被类级注解误伤。
- **学生详情放开给学生本人**：服务层比对 `student.user_account_id` 与当前账号 id，不匹配返回 403。教师读取学生档案与班级详情目前同样是 403，数据范围控制留到工单 06/07。
- **删除学生时同步禁用关联账号**，否则已归档学生仍可登录；学生与账号的绑定字段 `user_account_id` 在新增/编辑接口中直接透传，前端暂不暴露。
- **唯一键不含软删除**：`student_no`、`classroom.name`、`course.code`、`term.name` 的唯一键覆盖已软删除行，删除后用同样的值重建会返回 409。若要允许复用，需要改成「未删除行唯一」的写法（例如唯一键加上 `deleted` 或改用应用层校验）。
- **分页基座 `PageQuery` 已被真实接口使用**，`ProjectSkeletonApiTest` 里的分页探针仍在（仍计入 10 条骨架测试），可以后续清理。
- **班级列表的学生数是逐行统计**，分页 10 条时是 10 次 count 查询；数据量上来后应改成一次 `group by` 聚合。
- **前端新增四个管理页**：`StudentsView.vue`、`ClassesView.vue`、`CoursesView.vue`（课程/学期两个 tab，工单 06 追加「开课」tab）、`UserAccountsView.vue`，并填充了顶栏的「修改密码」对话框。菜单与路由在 02 已登记，本次只是替换占位组件。
- **工单 03–05 结束时测试总量 65 条**：`AuthApiTest` 8、`ClassroomStudentApiTest` 19、`CourseTermApiTest` 14、`UserAccountApiTest` 14、`ProjectSkeletonApiTest` 10。集成测试共用开发库 `student_management`，靠 `@Transactional` 回滚隔离，不要在其中写不可回滚的 DDL。
- **规格里的「排序字段走白名单」尚未实现**：四个列表接口都固定按 id 升序，没有排序参数。工单 03–05 未要求排序，交给后续需要排序的页面（成绩、选课）一并落地，验收时按 400 处理非法排序字段。

### 工单 06 留下的取舍

- **新增迁移 `V9__offering.sql`**：`offering` 表字段为 `course_id`、`term_id`、`teacher_id`、`capacity`，唯一键 `uk_course_term_teacher(course_id, term_id, teacher_id)`；`teacher_id` 指向 `user_account.id` 且要求角色为 `TEACHER`，教师取账号的 `display_name`。唯一键同样覆盖软删除行，删除后重建同样的开课会返回 409。
- **`enrolled` 与 `full` 是占位值**：选课表属工单 07，开课响应里的 `enrolled` 目前固定为 0，`full` 因此恒为 `false`。工单 07 落地时把 `OfferingService.ENROLLED_PLACEHOLDER` 换成按 `enrollment` 表统计即可，前端无需改动。
- **教师的数据范围在服务层强制**：`GET /api/offerings` 对教师忽略传入的 `teacherId`，用当前登录账号 id 覆盖；教师读取他人开课详情返回 403。新增选课、成绩接口时应沿用「服务层校验归属」而非只靠角色注解。
- **`GET /api/users` 增加可选 `role` 筛选**（仍是 `@RequireRole(ADMIN)`）：前端开课对话框的教师下拉用它取值，`role` 非法值会落到统一 400。教师、学生角色本身没有用户列表接口。
- **前端开课 tab 的下拉一次性取前 100 条**：课程、学期、教师三个下拉都按 `size=100` 拉取且没有远程搜索，数据量超出后需要改成远程搜索接口。
- **测试隔离的一条教训**：`ClassroomStudentApiTest` 曾以「学生表全局为空」为断言前提，库里有手工验收数据时（例如管理员在页面上建的学生）就会误报。凡是共用开发库的集成测试，断言都应限定在本次新建的数据范围内。
- **测试总量 75 条**：在 65 条基础上新增 `OfferingApiTest` 10 条，覆盖开课 CRUD、唯一冲突 409、容量非法 400、引用不存在 404、教师越权写 403、教师只读本人、学生可读、未登录 401 与用户按角色筛选。

## 文档索引

- [规格](.scratch/student-management/spec.md)：范围、数据模型、权限矩阵、API 契约、测试决策
- [工单目录](.scratch/student-management/issues/)：01–10，逐张实现
- [术语表](GLOSSARY.md)：领域术语以此为准
- [课程与开课分离的决策](docs/adr/0001-course-and-offering.md)
- [AGENTS.md](AGENTS.md)：agent 在本仓库的工作约定（工单追踪、分诊标签、领域文档）
