# 学生管理系统

单校、单实例的学生管理系统：后端提供 REST API，前端提供 Web 界面，管理员、教师、学生各用一套工作区，覆盖「建班级与学生 → 建课程/学期/开课 → 选课 → 录成绩 → 查成绩」的完整流程。

[![CI](https://github.com/Mqrise/matt-stu-manage-system/actions/workflows/ci.yml/badge.svg)](https://github.com/Mqrise/matt-stu-manage-system/actions/workflows/ci.yml)

**当前状态**：工单 01–10 全部完成，交付形态为单 jar；后端 134 条集成测试，前端的 ESLint、构建与后端测试由 CI 在每次推送时执行。

需求范围见[规格](.scratch/student-management/spec.md)，逐张工单见[工单目录](.scratch/student-management/issues/)。

## 环境前提

| 项 | 要求 | 说明 |
| --- | --- | --- |
| JDK | 17 | Maven 必须指向 JDK 17 |
| Maven | 3.8+ | |
| MySQL | 8.x | 库 `student_management`，连接信息见 [application.yml](backend/src/main/resources/application.yml) |
| Node | 20+ | 本机 24.x，Vite 5 要求 Node 18+ |

开发期端口：后端 8080、前端 5173。开发期 CORS 只放行 `http://localhost:5173`，交付配置不放行任何来源（见[交付与启动](#交付与启动)）。

## 上手步骤

每步都有完成标准，四步全过说明本地环境可用。

1. **准备数据库**：`mysql -uroot -p123456 -e "CREATE DATABASE IF NOT EXISTS student_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci; select 1"` 返回结果即成功。建表交给 Flyway。
2. **跑后端测试**：`cd backend && mvn test`，134 条集成测试全绿，空库首次执行时日志出现 `Successfully applied 13 migrations`。
3. **起后端**：`cd backend && mvn spring-boot:run`，`curl http://localhost:8080/api/health` 返回 `{"status":"UP"}`。
4. **起前端**：`cd frontend && npm install && npm run dev`，打开 `http://localhost:5173`，用 `admin` / `123456` 登录进入管理员工作台。

前端检查命令：`npm run lint`、`npm run build`。

## 交付与启动

### 单 jar

前端构建产物由 Spring Boot 静态资源托管，只需启动一个进程。构建顺序固定：先前端、后后端。

```
cd frontend && npm install && npm run build     # 产出 frontend/dist
cd ../backend && mvn package -DskipTests         # 把 dist 复制进 jar 的 classpath:/static/
java -jar target/student-management-0.1.0-SNAPSHOT.jar
```

- 访问 `http://localhost:8080/` 即前端登录页；`/login`、`/admin/students` 等前端路由直接刷新也能打开（单页应用回退到 `index.html`）。
- `/api/**` 的未知路径仍返回统一 JSON 404，不会回退成页面。
- `frontend/dist` 不存在时后端构建照常成功，只是 jar 里没有前端页面。
- 交付配置用 prod profile 启动：`java -jar target/*.jar --spring.profiles.active=prod`。

### 种子账号（`V13__seed_data.sql`，密码统一 `123456`）

| 用户名 | 角色 | 姓名 |
| --- | --- | --- |
| `admin` | 管理员 | 系统管理员 |
| `teacher01` / `teacher02` / `teacher03` | 教师 | 王建国 / 李慧敏 / 赵志强 |
| `student01`–`student06` | 学生 | 张伟 / 李娜 / 王强 / 刘洋 / 陈静 / 杨帆 |

种子数据还包含 5 个班级、5 门课程、2 个学期（`2025-2026 学年第二学期`为历史学期、`2026-2027 学年第一学期`为当前学期）、5 次开课与对应选课：历史学期已出分，当前学期成绩为 `null`（待录入）。脚本全部使用「不存在才插入」的写法，可在已有数据的库上重复执行。

### 开发期双进程

`cd backend && mvn spring-boot:run`（8080）+ `cd frontend && npm run dev`（5173），前端 `/api` 由 Vite 代理到 8080，无需跨域配置即可联调。

### CORS

- 开发期（默认 profile）：`app.cors.allowed-origins` 默认 `http://localhost:5173`，可用环境变量 `CORS_ALLOWED_ORIGINS` 覆盖（逗号分隔多个来源）。
- 交付期（`--spring.profiles.active=prod`）：`application-prod.yml` 把允许来源置空，同源访问不需要跨域；确需额外来源时用 `CORS_ALLOWED_ORIGINS` 显式列出。

## 关键行为

- **登录身份校验**：登录页先选管理员 / 教师 / 学生，账号角色与所选身份不一致时返回 403 并提示应选择的身份；凭证错误统一返回 401「用户名或密码错误」。
- **建档即开号**：新增学生默认同时创建登录账号（用户名=学号，初始密码取 `app.student.default-password`），档案与账号在同一事务内创建；也可改为关联已有账号或取消建号。
- **数据范围在服务层限制**：教师只能读写自己的开课与成绩；学生只能访问自己的档案、选课与成绩。

## 目录结构

```
backend/   Spring Boot 工程，Flyway 迁移在 src/main/resources/db/migration
frontend/  Vite + Vue 3 工程
.github/   CI 工作流
.scratch/  规格与本特性全部工单
docs/      ADR 与 agent 约定
prototype/ 一次性 UI 原型，仅作参考，不进入生产代码
```

## 开发约定与检查

- 提交前本地自检：前端 `npm run lint && npm run build`，后端 `mvn test`；与 [ci.yml](.github/workflows/ci.yml) 的检查一致。
- CI 在推送 master 或提 PR 时运行；纯文档、原型、工单改动不触发，同一分支连续推送会取消上一轮未完成的运行。
- 审查规则见 [CODING_STANDARDS.md](CODING_STANDARDS.md)，agent 在本仓库的工作约定见 [AGENTS.md](AGENTS.md)。

## 已知限制与后续事项

- **教师数据范围只到「开课」一级**：规格要求教师读自己任课的班级与学生，但 `offering` 与 `classroom` 没有关联字段，需产品先定义「开课↔班级」关系后再实现。
- **用户账号页仍可单独创建学生账号**，未绑定学生档案时会产生孤儿数据。
- **班级列表的学生数逐行统计**：分页 10 条即 10 次 count 查询，数据量上来后应改成聚合查询。
- **开课对话框的下拉一次取前 100 条**，没有远程搜索。
- **业务表唯一键覆盖软删除行**：删除后用同样的值重建会返回 409；`revoked_token` 除外。
- **开发与测试共用一个数据库**，集成测试靠 `@Transactional` 回滚隔离，不要写不可回滚的 DDL。
- **`application.yml` 中的连接密码、JWT 密钥与初始密码仅限本地**，部署前必须用环境变量覆盖。
- **种子学期日期是固定的**：当前日期超出 `2026-2027 学年第一学期` 区间时，学生端「可选开课」为空属于预期行为。
- **已应用迁移被补正后会出现 checksum mismatch**：一次性 `DELETE FROM flyway_schema_history WHERE version = '<版本>'` 后重跑，代码不保留自动 repair。

## 文档索引

- [规格](.scratch/student-management/spec.md)：范围、数据模型、权限矩阵、API 契约、测试决策
- [工单目录](.scratch/student-management/issues/)：01–10，逐张实现
- [术语表](GLOSSARY.md)：领域术语以此为准
- [课程与开课分离的决策](docs/adr/0001-course-and-offering.md)
- [编码标准](CODING_STANDARDS.md)：审查阶段使用的判断类规则
- [AGENTS.md](AGENTS.md)：agent 在本仓库的工作约定
