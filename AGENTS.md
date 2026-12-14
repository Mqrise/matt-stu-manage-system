## Agent skills

### Issue 追踪

本仓库的 issue 以 markdown 文件形式存放在 `.scratch/<feature-slug>/` 下。详见 `docs/agents/issue-tracker.md`。

### 分诊标签

采用默认的五个分诊角色，标签字符串与角色名一致。详见 `docs/agents/triage-labels.md`。

### 领域文档

单上下文布局：仓库根目录的 `GLOSSARY.md` 加 `docs/adr/`。详见 `docs/agents/domain.md`。

### 本地启动与验证

前后端启动方式、默认账号与端口约定见 `README.md` 的「交付与启动」：前端 5173、后端 8080，改后端代码后必须重启进程才生效。前端检查跑 `npm run lint` 与 `npm run build`，后端跑 `mvn test`，与 `.github/workflows/ci.yml` 一致。审查规则见 `CODING_STANDARDS.md`。
