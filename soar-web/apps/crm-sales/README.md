# CRM Sales Pilot App

这个目录是当前仓库内首个按 `templates/business-app` 标准生成并保留在 workspace 中的内部业务试点前端 app。

它用于验证三件事：

- 新业务 app 可以通过模板脚手架生成，而不是手工复制历史壳工程
- 框架能力页、审计页和接入说明页可以直接作为试点验收入口
- `typecheck`、`build` 与根级治理脚本能够把试点 app 当成正式工作区成员持续校验

当前试点锚点包括：

- `src/main.ts`：通过 `@soar/config` 与 `@soar/core/observability` 初始化统一配置和前端观测
- `src/router/index.ts`：把 `/framework/crm-sales` 作为默认框架能力端点基路径
- `src/views/FrameworkCapabilitiesView.vue`
- `src/views/FrameworkAuditsView.vue`
- `src/views/FrameworkTelemetryView.vue`
- `.env.development/.test/.staging/.production`

最小验证命令：

```bash
cd soar-web
corepack pnpm --filter crm-sales typecheck
corepack pnpm --filter crm-sales build
```

如需重新生成同类业务 app，仍优先走根级入口：

```bash
make web-new-app-bootstrap APP_NAME=crm-sales
```
