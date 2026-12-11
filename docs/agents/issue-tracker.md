# Issue 追踪：本地 Markdown

本仓库的 issue 与规格文档以 markdown 文件形式存放在 `.scratch/` 下。

## 约定

- 一个特性一个目录：`.scratch/<feature-slug>/`
- 规格文件为 `.scratch/<feature-slug>/spec.md`
- 实现类 issue 每张工单一个文件，路径为 `.scratch/<feature-slug>/issues/<NN>-<slug>.md`，从 `01` 开始编号，禁止把所有工单合并到一个文件
- 分诊状态记录在每个 issue 文件顶部附近的 `Status:` 行（角色字符串见 `triage-labels.md`）
- 评论与对话记录追加到文件末尾的 `## Comments` 标题下

## 当技能要求「发布到 issue 追踪器」时

在 `.scratch/<feature-slug>/` 下新建文件（目录不存在则创建）。

## 当技能要求「获取相关工单」时

读取指定路径的文件。用户通常会直接给出路径或 issue 编号。

## Wayfinding 操作

供 `/wayfinder` 使用。**map** 是一个文件，对应每张工单另有一个 **child** 文件。

- **Map**：`.scratch/<effort>/map.md`（正文为 Notes / Decisions-so-far / Fog）。
- **Child 工单**：`.scratch/<effort>/issues/NN-<slug>.md`，从 `01` 开始编号，正文写问题本身。`Type:` 行记录工单类型（`research`/`prototype`/`grilling`/`task`）；`Status:` 行记录 `claimed`/`resolved`。
- **阻塞关系**：顶部附近写 `Blocked by: NN, NN` 行。当它列出的文件全部为 `resolved` 时，该工单解除阻塞。
- **Frontier**：扫描 `.scratch/<effort>/issues/`，找出处于打开、未阻塞、未认领状态的工单；编号最小者优先。
- **认领**：开始任何工作前，先把 `Status:` 置为 `claimed` 并保存。
- **解决**：在 `## Answer` 标题下追加答案，把 `Status:` 置为 `resolved`，再把上下文指针（要点 + 链接）追加到 `map.md` 的 Decisions-so-far 中。
