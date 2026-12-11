# 05: 课程与学期管理

**What to build:**
管理员可以维护**课程**模板与**学期**：课程编号唯一、含学分；学期含起止日期。教师与学生只能读取。

**Blocked by:** 02（登录与角色路由）

**Status:** ready-for-agent

- [x] 建立课程表与学期表；课程编号唯一、学期名称唯一
- [x] 课程与学期的增删改查接口可用
- [x] 重复课程编号或学期名称返回 409
- [x] 教师与学生调用写接口返回 403，读取正常
- [x] 前端「课程与开课」页提供课程与学期两个 tab，可增删改查
- [x] 集成测试覆盖：课程编号唯一 409、学期名称唯一 409、越权 403

## Comments

### 实现记录

- 数据表：`V6__course.sql` 建立 `course`（编号唯一、名称、`credits DECIMAL(3,1)`）；`V7__term.sql` 建立 `term`（名称唯一、`start_date`、`end_date`），均带软删除与时间戳。
- 后端新增 `course` 与 `term` 两个包，接口为 `GET/POST /api/courses`、`GET/PUT/DELETE /api/courses/{id}`，`/api/terms` 同构，列表统一走 `PageResponse` 并支持 `keyword` 模糊匹配。
- 权限：读接口对所有已登录角色开放，写接口用方法级 `@RequireRole(ADMIN)` 限制，教师与学生调用写接口返回 403。
- 校验：课程编号与学期名称重复抛 `ConflictException`（409）；学分必须大于 0 且不超过 20；学期起止日期必填且开始日期必须早于结束日期，日期先后用 `@AssertTrue` 校验，失败落到统一 400 `INVALID_PARAMETER`。
- 前端：`CoursesView.vue` 用 `el-tabs` 提供「课程」「学期」两个 tab，各自具备搜索、分页、新增/编辑对话框与删除确认。
- 取舍：软删除后的编号/名称仍占用唯一键，用同一编号重建会返回 409；若后续要复用需改成「软唯一」约束，暂按唯一语义处理。
- 已验证：`CourseTermApiTest` 14 条集成测试全绿；全量 `mvn test` 65 条通过；`npm run build` 通过；浏览器验收两个 tab 切换与表格渲染正常。
