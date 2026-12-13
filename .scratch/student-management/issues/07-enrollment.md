# 07: 学生选课与退课

**What to build:**
学生登录后可以为自己**选课**或**退课**：看到本学期已选与可选的开课、每门开课的容量与是否已满；容量满或重复选课被拒绝。教师可以查看自己开课的选课名单，管理员只读。

**Blocked by:** 03（班级与学生管理）、06（开课管理）

**Status:** ready-for-agent

- [x] 建立选课记录，学生与开课唯一
- [x] 学生选课成功；重复选课返回 409；开课已满返回 409
- [x] 学生退课成功；退课后名单与已选人数同步变化
- [x] 管理员不能代选、不能退课，返回 403
- [x] 教师可读取自己开课的选课名单，读取他人开课名单返回 403
- [x] 前端学生端「我的选课」展示已选、可选（含已满状态）与历史选课
- [x] 集成测试覆盖：选课成功、重复 409、满员 409、退课、管理员 403、教师名单范围

## Comments

### 实现记录

**数据库迁移**

- 新增 `backend/src/main/resources/db/migration/V10__enrollment.sql`：`enrollment` 表含 `student_id`、`offering_id`、`deleted`、`created_at`、`updated_at`；唯一键 `uk_student_offering(student_id, offering_id)` 覆盖软删除行（沿用仓库既有惯例），另加 `idx_enrollment_offering_id` 支撑按开课统计已选人数。
- 本工单**不加成绩列**，成绩字段与「已有成绩不可退课」属工单 08。

**后端接口与权限**

- 新增 `com.example.studentmanagement.enrollment` 包：`Enrollment`、`EnrollmentMapper`、`EnrollmentResponse`、`MyEnrollmentItem`、`MyEnrollmentsResponse`、`EnrollmentService`、`EnrollmentController`。
- `POST /api/offerings/{id}/enrollments`：`@RequireRole(STUDENT)`，学生身份由当前登录账号反查 `student.user_account_id` 得到，账号未绑定学生档案返回 403；重复选课 409、容量已满 409、开课不存在 404。
- `DELETE /api/enrollments/{id}`：`@RequireRole(STUDENT)`，只允许本人退课，退他人记录 403，记录不存在或已退课 404。
- `GET /api/offerings/{id}/enrollments`：`@RequireRole({ADMIN, TEACHER})`，管理员可读全部，教师在服务层比对 `offering.teacher_id`，读取他人开课 403；学生按规格只能看自己的 `/api/me/enrollments`，访问名单 403。
- `GET /api/me/enrollments`：`@RequireRole(STUDENT)`，返回 `enrolled`（学期未结束的已选）、`available`（学期未结束且尚未选，带容量与 `full`）、`history`（学期 `end_date` 已过）三组；每项为 `{enrollmentId, enrolledAt, offering}`，可选开课的 `enrollmentId`/`enrolledAt` 为 `null`。
- `OfferingService`：删除 `ENROLLED_PLACEHOLDER`，改为一次查询按 `offering_id` 分组统计选课记录，开课列表与详情都返回真实 `enrolled`/`full`；把原先私有的 `toResponses` 开放为 `describe(...)` 供选课接口复用，避免重复拼装课程/学期/教师信息。
- 容量校验为「先 count 再 insert」，未加行锁。

**前端**

- `frontend/src/views/StudentHomeView.vue` 由占位页替换为「我的选课」：三个 tab（已选 / 可选 / 历史）分别展示课程、学分、学期、教师、已选/容量与选课时间；可选列表用标签显示「可选/已满」，已满禁用选课按钮；选课与退课都弹 `ElMessageBox` 确认，成功后刷新分组并切到已选；无数据时用 `el-empty`，错误沿用 `ElMessage.error` 的统一文案。
- 教师端名单展示本工单未做（契约：工单 08 的录入成绩页会用同一份名单接口）。

**测试与验证**

- 新增 `backend/src/test/java/com/example/studentmanagement/EnrollmentApiTest.java` 14 条，覆盖选课成功与已选人数/满员同步、重复 409、满员 409、退课与名单同步、重复退课 404、退他人记录 403、管理员与教师选课/退课 403、未绑定学生档案 403、资源不存在 404、管理员读名单、教师只读本人开课名单、学生读名单 403、`/me/enrollments` 三组分组与容量状态、管理员与教师读我的选课 403。
- `mvn -q test`（cwd=`backend`）全绿：89 条（原 75 条 + 新增 14 条）。
- `npm install` 后 `npm run build`（cwd=`frontend`）通过。

**遗留取舍**

- 唯一键覆盖软删除行：退课后再选同一开课会命中唯一键，返回 409「数据已存在」。若需支持复选，要改成「未删除行唯一」或在退课后恢复原记录。
- 名单接口返回完整数组、不分页：名单规模受开课容量约束，工单 08 批量录入成绩需要一次拿到完整名单。
- 未限制「只能选学期未结束的开课」，学生直接调接口仍可给已结束学期选课；前端只展示未结束学期的可选开课。
- 容量校验与插入非原子，高并发下可能略超容量；本阶段未引入行锁或唯一性兜底。

### 审查修复记录

- **退课后可复选同一开课**：`enrollment` 唯一键覆盖软删除行，原来退课后再次选同一开课会命中唯一键返回 409「数据已存在」。现在 `enroll` 先用 `EnrollmentMapper.selectIncludingDeleted` 查含软删除的记录：命中未删除记录仍返回 409（未退课时重复选课的语义不变），命中已退课记录则恢复该记录（`deleted = 0` 并刷新时间戳），不再插入新行，响应仍是同一条记录 id。
- **选课限制在当前学期**：服务层新增校验，开课所属学期 `end_date` 早于今天时返回 409「该开课所属学期已结束，无法选课」，与容量、重复选课一样走统一错误响应；学期被软删除时保持原行为（不拦截）。
- **`Enrollment` 实体补 `updatedAt`**：`V10__enrollment.sql` 建表即有 `updated_at` 列，实体此前漏字段，现已与 `Student`/`Classroom` 写法一致。
- **测试**：`EnrollmentApiTest` 新增 2 条（退课后复选恢复原记录并同步已选人数、已结束学期选课 409 且名单为空）；「我的选课」里的历史选课改为直接落库构造，因为已结束学期已不能通过接口选课。该类 16 条全绿。
