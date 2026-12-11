# 01: 工程骨架与测试基座

**What to build:**
前后端两个工程可以从零启动，并且具备后续所有工单共用的地基：后端可运行、Flyway 可建表、统一错误响应、分页参数解析、CORS 放行、以及一条能跑通的 API 层集成测试。

**Blocked by:** None (can start immediately)

**Status:** ready-for-agent

- [x] `backend/` 为 Maven 工程，`spring-boot:run` 可启动；`frontend/` 为 Vite 工程，`npm run dev` 可启动
- [x] 接入 Flyway，空库执行基线迁移后版本表记录正确
- [x] 提供健康检查接口，返回 200
- [x] 全局异常处理器生效：访问不存在的资源返回 `{code, message, details}` 且状态码为 404
- [x] 列表接口的 `page`（从 1 开始）与 `size`（默认 20、上限 100）参数可被解析并校验
- [x] CORS 仅放行 `http://localhost:5173`
- [x] 存在一条 MockMvc 集成测试，连接 MySQL 测试库并跑通

## Comments

### 实现记录

- 后端位于 `backend/`：Spring Boot 3.3.13 + MyBatis-Plus 3.5.5（`mybatis-plus-spring-boot3-starter`）+ Flyway 10.10.0 + MySQL Connector/J 8.0.33，Java 17，入口类 `StudentManagementApplication`。
- 校验注解与测试使用 `jakarta.validation.*`（Spring Boot 3 起不再使用 `javax.validation.*`）。
- 基线迁移 `V1__baseline.sql` 只建立 Flyway 版本基线（`SELECT 1`），各业务表由后续工单自己的迁移文件创建，避免工单之间互相阻塞。
- 统一错误响应由 `GlobalExceptionHandler` 承担，覆盖业务资源不存在（`ResourceNotFoundException`）、未知路径（`NoHandlerFoundException`）、参数校验失败与参数类型错误，兜底 500 不泄露堆栈。
- 分页参数封装为 `PageQuery`（`page` 最小 1，`size` 默认 20、范围 1–100，越界或类型错误返回 400）。本工单尚无真实列表接口，参数解析与校验通过测试内的探针接口验证。
- 为让未知路径也返回统一响应体，配置了 `spring.mvc.throw-exception-if-no-handler-found=true` 与 `spring.web.resources.add-mappings=false`。工单 09 做静态资源托管时需要重新调整这两项。
- 数据库只建了一个库 `student_management`，开发与测试共用，集成测试通过事务回滚隔离数据。
- 环境：JDK 17.0.7（`JAVA_HOME=E:\java_develop\develop_env\jdk17`）、Maven 3.8.8、Node 24.15.0、MySQL 8.4.5。
- 验证结果：升级到 Spring Boot 3.3.13 / Java 17 / Node 24 后重跑，`mvn test` 10 条测试全部通过；`mvn spring-boot:run` 启动后 `GET /api/health` 返回 200，未知路径返回 404 统一响应体；`npm run build` 在 Node 24 下构建成功，`npm run dev` 在 5173 端口正常启动。
