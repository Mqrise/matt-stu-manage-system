# 08: 成绩录入与查看

**What to build:**
教师可以为自己开课下的选课学生录入或修改 0 到 100 的整数**成绩**；学生只能查看自己的成绩与已出分平均分；管理员可按开课查看全部成绩。已有成绩的选课不可退课。

**Blocked by:** 07（学生选课与退课）

**Status:** ready-for-agent

- [x] 选课记录增加可空成绩字段，空值表示待录入
- [x] 教师批量提交成绩成功，覆盖修改生效且不保留历史
- [x] 成绩小于 0 或大于 100 返回 400；非整数返回 400
- [x] 教师只能录入本人开课的成绩，越权返回 403
- [x] 已有成绩的选课退课返回 409
- [x] 学生只能读取自己的成绩；待录入在响应中为 `null`
- [x] 前端交付教师「录入成绩」页、学生「我的成绩」页、管理员「成绩管理」页
- [x] 集成测试覆盖：0 与 100 边界、非法值 400、覆盖生效、越权 403、有成绩退课 409、待录入为 null

## Comments

### 实现记录

**数据库迁移**

- 新增 `backend/src/main/resources/db/migration/V11__enrollment_score.sql`：`ALTER TABLE enrollment ADD COLUMN score INT NULL`，空值表示待录入，0 到 100 的整数约束由服务层与请求校验保证（未加数据库 CHECK）。
- `Enrollment` 实体补 `score` 字段；选课、退课、名单接口原样返回该列，不改动原有响应结构。

**后端接口与权限**

- 新增 `com.example.studentmanagement.enrollment` 包下的成绩实现：`GradeController`、`GradeService`、`GradeRequest`、`GradeItemResponse`、`MyGradeItem`（成绩挂在选课记录上，故与选课同包）。
- `PUT /api/offerings/{id}/grades`：`@RequireRole(TEACHER)`，管理员与学生调用直接 403；服务层再校验 `offering.teacher_id` 等于当前账号 id，操作他人开课 403；开课不存在 404。请求体 `{grades: [{studentId, score}]}`，逐条定位该开课下的选课记录并覆盖写入（`updateById`），不保留历史；某学生不在该开课名单中或学生不存在，统一 404「该学生未选此开课」——沿用仓库既有语义「引用的对象不存在走 404（如课程/学期/教师不存在）」，而不是 400。成功后返回该开课的最新成绩单，前端可直接替换表格。
- `GET /api/offerings/{id}/grades`：`@RequireRole({ADMIN, TEACHER})`，管理员读全部，教师在服务层比对归属、读他人开课 403，学生 403，开课不存在 404；返回完整数组（不分页），每条含 `enrollmentId`、`studentId`、`studentNo`、`studentName`、`score`。
- `GET /api/me/grades`：`@RequireRole(STUDENT)`，按当前账号关联的学生档案过滤，返回 `enrollmentId`、`offeringId`、`courseCode`、`courseName`、`credits`、`termName`、`teacherName`、`score`；待录入的 `score` 为 `null`。管理员与教师 403。
- `DELETE /api/enrollments/{id}`（工单 07 接口）：退课前增加 `score != null` 判断，已有成绩返回 409「该选课已录入成绩，不能退课」；待录入仍可正常退课。
- 成绩校验：`@NotEmpty` 保证列表非空，每条 `@Min(0)`/`@Max(100)`，越界返回 400 `INVALID_PARAMETER`。为让非整数也返回 400，`application.yml` 关闭 Jackson 的 `accept-float-as-int`（否则 `85.5` 会被静默截断成 `85`），并在 `GlobalExceptionHandler` 新增 `HttpMessageNotReadableException` → 400，覆盖小数、非数字字符串等解析失败场景（此前这类请求会落到 500）。

**前端**

- `frontend/src/views/TeacherGradesView.vue`「录入成绩」：下拉选择本人开课（教师调 `/offerings` 时服务层已强制只看本人），表格列学号、姓名、当前成绩（待录入用 `el-tag` 标记）与录入输入框；保存时前端先校验 0 到 100 整数，留空的行不提交；成功后用响应回填整张表，失败沿用 `ElMessage.error` 的统一文案。
- `frontend/src/views/StudentGradesView.vue`「我的成绩」：展示课程、学分、学期、教师与成绩，待录入显示「待录入」标签；顶部统计已选课程数、已出分数与已出分平均分（前端按已出分记录的算术平均计算，保留一位小数）。
- `frontend/src/views/admin/GradesView.vue`「成绩管理」：选择开课（带课程、学期、教师信息）后只读展示名单与成绩，并用 `el-progress` 显示录入进度与平均分。
- `frontend/src/auth/roles.js` 与 `frontend/src/router/index.js` 登记 `/admin/grades`、`/teacher/grades`、`/student/grades` 三条路由与对应中文菜单，访问控制走 `meta.roles`。三个页面均使用 `el-empty` 空态与 `el-alert` 无数据提示。

**测试与验证**

- 新增 `backend/src/test/java/com/example/studentmanagement/GradeApiTest.java` 10 条，覆盖：批量录入后开课成绩单与学生自查同步（含 0 与 100 边界）、越界与非整数（`-1`、`101`、`85.5`、`"abc"`）400 且不落库、覆盖修改生效、教师录入他人开课 403、管理员与学生录入 403、未选课学生 404、已有成绩退课 409 而待录入可退课、管理员读全部与教师只读本人、学生读名单 403、学生只能看到自己的成绩且待录入为 `null`、管理员与教师读 `/me/grades` 403。
- `mvn -q test`（cwd=`backend`）全绿：99 条（原 89 条 + 新增 10 条）。
- `npm install` 后 `npm run build`（cwd=`frontend`）通过。

**遗留取舍**

- 成绩只能被覆盖为 0 到 100 的整数，接口不支持把已录入成绩清空回「待录入」；前端留空的行按「不修改」处理。
- 平均分是已出分记录的简单算术平均，不按学分加权，也不按学期分组，且只在前端计算，接口不返回平均分。
- 批量提交逐条 `updateById`，未加事务锁；同一请求里出现重复 `studentId` 时以最后一条为准，不额外报错。
- 关闭 `accept-float-as-int` 是全局 Jackson 设置，其它接口的整数字段同样不再接受小数，行为更严格但属于全局影响。
- 开课选择一次只取前 100 条、无远程搜索，数据量增大后需要补远程搜索；成绩单不分页。

### 审查修复记录

- **批量提交加事务**：`GradeService.submit` 加 `@Transactional`，并改为先定位全部选课记录再统一写入；批量中任一 `studentId` 不在该开课名单时整批不落库（仍返回 404「该学生未选此开课」），消除「前几条已写入、后面失败」的半批状态。
- **学生详情回填成绩**：`GET /api/students/{id}` 的响应新增 `enrollments`（课程编号、课程名称、学期名称、成绩），成绩取自本包同一条 `enrollment.score`，待录入为 `null`；管理员与学生本人可读，教师仍 403（实现见工单 03 的审查修复记录）。
- **测试**：`GradeApiTest` 新增 2 条——批量含未选课学生时前一条合法成绩不落库、学生详情回填选课与成绩（含待录入 `null`、学生读他人详情 403）。该类 12 条全绿。

