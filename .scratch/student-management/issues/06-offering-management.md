# 06: 开课管理

**What to build:**
管理员可以在某个**学期**为一门**课程**创建**开课**，指定授课教师与容量；同一课程、学期、教师不可重复开课。开课列表展示已选人数与容量状态，教师只能看到自己的开课。

**Blocked by:** 05（课程与学期管理）

**Status:** ready-for-agent

- [x] 建立开课表（课程、学期、教师、容量），容量必须大于 0
- [x] 同一课程 + 学期 + 教师重复创建返回 409
- [x] 管理员可增删改查开课；教师只能读取自己的开课，学生只能读取开课列表
- [x] 前端「课程与开课」页的开课 tab 展示课程、学期、教师、已选/容量、是否已满
- [x] 教师进入「我的开课」只看到本人的开课
- [x] 集成测试覆盖：重复开课 409、容量非法 400、教师越权写 403、教师只读到自己开课

## Comments

### 实现记录

- 数据表：`V9__offering.sql` 建立 `offering`（`course_id`、`term_id`、`teacher_id`、`capacity`），唯一键 `uk_course_term_teacher(course_id, term_id, teacher_id)`，带软删除与时间戳。
- 后端新增 `offering` 包，接口为 `GET/POST /api/offerings`、`GET/PUT/DELETE /api/offerings/{id}`；列表支持 `courseId`、`termId`、`teacherId` 筛选并走 `PageResponse`。
- 响应体由服务层批量补齐课程编号、课程名称、学分、学期名称与教师姓名，避免逐行查询；容量使用时返回 `enrolled` 与 `full`。
- 校验：课程、学期、教师任一不存在返回 404（教师还要求账号角色为 `TEACHER`）；`capacity` 用 `@Min(1)` 校验，0 与 -1 落到统一 400 `INVALID_PARAMETER`；课程 + 学期 + 教师重复返回 409。
- 权限：写接口 `@RequireRole(ADMIN)`；列表与详情对三种角色开放，但教师查询时服务层用当前登录账号 id 覆盖 `teacherId`，读取他人开课详情返回 403，学生可读全部。
- 前端：`CoursesView.vue` 增加第三个 tab「开课」，表格列为课程、学期、授课教师、已选/容量、是否已满，并带新增/编辑对话框（课程、学期、教师三个下拉 + 容量）与删除确认；教师下拉数据来自扩展后的 `GET /api/users?role=TEACHER`。`TeacherHomeView.vue` 的占位提示替换为「我的开课」列表，只调 `GET /api/offerings`，由后端强制过滤本人。菜单文案改为「课程与开课」。
- **已选人数延后**：选课表属于工单 07，本次 `enrolled` 固定返回 0、`full` 恒为 `false`，工单 07 落地后改为按选课表统计。
- 已验证：`OfferingApiTest` 10 条集成测试全绿；全量 `mvn test` 75 条通过；`npm run build` 通过。
- 顺带修正：`ClassroomStudentApiTest` 的两条列表断言原以「学生表全局为空」为前提，共用开发库中存在手工验收数据时会误报；改为按自建班级过滤与使用 `hasItem/everyItem` 断言，测试不再依赖库内既有数据。
