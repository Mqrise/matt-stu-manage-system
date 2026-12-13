# 03: 班级与学生管理

**What to build:**
管理员可以维护**班级**与**学生**档案：新增、修改、软删除、按姓名或学号搜索、按班级和学籍状态筛选、分页浏览，并在详情中看到该学生的选课与成绩。学生登录后只能看到自己的档案。

班级与学生相互依赖（学生归属班级、班级页面要统计与查看学生），因此合并为一张工单交付。

**Blocked by:** 02（登录与角色路由）

**Status:** ready-for-agent

- [x] 建立班级表与学生表，学生只保存当前班级，学号唯一
- [x] 班级增删改查可用；班级名称唯一；班级下仍有学生时删除返回 409
- [x] 学生增删改查可用；软删除后列表不可见、详情返回 404，数据仍保留
- [x] 学生列表支持姓名或学号搜索、按班级与学籍状态筛选、分页
- [x] 从班级页可跳转到已按该班筛选的学生列表
- [x] 学生只能读取自己的档案，越权返回 403；管理员可读写全部
- [x] 前端交付班级页、学生页与学生详情抽屉
- [x] 集成测试覆盖：学生 CRUD、软删除后不可见、搜索与分页、学生越权 403、删除有学生的班级 409

## Comments

### 实现记录

- 数据表：`V4__class.sql` 建立 `classroom`（名称唯一，避开 `class` 关键字）；`V5__student.sql` 建立 `student`（学号唯一、`class_id`、`gender`、`status`、`phone`、`enrollment_date`、可空 `user_account_id`），两者都带软删除与时间戳；`V8__class_grade_and_head_teacher.sql` 按规格的数据模型给 `classroom` 补上 `grade`（年级）与 `head_teacher`（班主任，文本）。
- 后端新增 `classroom` 与 `student` 两个包，接口为 `GET/POST /api/classes`、`GET/PUT/DELETE /api/classes/{id}`、`GET/POST /api/students`、`GET/PUT/DELETE /api/students/{id}`，列表统一返回 `PageResponse`。
- 权限：班级接口与学生的列表、写操作要求 `ADMIN`；`GET /api/students/{id}` 放开给学生本人，`GET /api/classes/{id}` 放开给该班级的学生本人：服务层分别比对 `student.user_account_id` 与当前账号 id、`student.class_id` 与目标班级，不匹配抛 `ForbiddenException`（403）。班级列表仍仅管理员可用。
- 业务规则：班级名称与学号重复抛 `ConflictException`（409）；删除仍有未删除学生的班级返回 409；删除学生时同步把关联 `user_account.enabled` 置 0，避免已删除学生仍能登录。
- 前端：`ClassesView.vue` 提供班级增删改查、学生数统计与「查看学生」跳转（`/admin/students?classId=`），表单可填年级与班主任；`StudentsView.vue` 提供搜索、班级与学籍状态筛选、分页、详情抽屉，并在进入时读取 `classId` 查询参数初始化筛选。
- 取舍：详情中的「选课与成绩」依赖 `offering`、`enrollment`、`grade` 表，属于工单 06–08，本工单未实现，接口响应暂不包含这两个字段，待 07/08 落地后回填详情；教师可读的学生与班级范围留到工单 06/07 再放开，目前教师读取任意学生档案或班级详情返回 403。
- 已验证：`ClassroomStudentApiTest` 19 条集成测试全绿（含班级年级/班主任、学生读自己班级 200 与读其他班级 403）；全量 `mvn test` 65 条通过；`npm run build` 通过；浏览器验收班级新增、学生页与筛选入口正常。

### 审查修复记录

- **详情已回填选课与成绩**：`GET /api/students/{id}` 改用 `StudentDetailResponse`，在原字段之后新增 `enrollments` 数组（`offeringId`、`courseCode`、`courseName`、`termName`、`score`，成绩为 `null` 表示待录入），数据由 `EnrollmentService.summariesOf` 按学生汇总。权限保持原状：管理员可读全部、学生只能读自己、教师 403。
- **列表响应不变**：`StudentResponse` 结构未改，`enrollments` 只出现在详情，不影响学生分页列表的报文。
- **前端**：`StudentsView.vue` 学生详情抽屉新增「选课与成绩」表格（课程编号、课程名称、学期、成绩，待录入用标签标记），抽屉宽度放宽到 560px。
- **测试**：回填行为由 `GradeApiTest` 覆盖（详情含两条选课、已录入成绩、待录入 `null`、学生读他人详情 403）。
