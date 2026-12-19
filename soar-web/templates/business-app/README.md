# Business App Template

这个目录作为新业务前端应用模板入口，当前已经补了最小骨架：

- `index.html`
- `package.json`
- `tsconfig.json`
- `vite.config.js`
- `src/main.ts`
- `src/style.css`

当前模板在框架仓库内会纳入 `pnpm workspace`，在仓库外生成时则会自动切换为消费已发布的 `@soar/*` 包版本，用于验证新应用脚手架的最小可交付性。

当前模板还内置了最小前端可观测基线：

- 通过 `@soar/config` 初始化统一运行时配置
- 通过 `@soar/core/observability` 自动接入页面访问、错误和性能事件采集
- 通过 `VITE_APP_OBSERVABILITY` 与 `VITE_APP_TELEMETRY_ENDPOINT` 控制开关和上报地址

模块联邦方面，模板也已经对齐统一约定：

- `remotes.js` 统一走 `@soar/build/federation`
- `src/federation/remotes.json` 作为 remote 清单入口
- 新业务新增 remote 时优先改清单，而不是在多个文件里重复拼接地址

当前模板还额外补了两块可直接复用的业务骨架：

- `src/router/index.ts`：最小路由骨架和页面标题约定
- `src/views/FrameworkCapabilitiesView.vue`：通过 `@soar/core/api/framework` 调用 `/framework/.../capabilities` 的统一列表示例
- `src/views/FrameworkAuditsView.vue`：通过 `@soar/core/api/framework` 调用 `/framework/.../audits` 的统一审计列表示例
- `src/views/FrameworkTelemetryView.vue`：通过 `@soar/core/api/framework` 调用 `/framework/.../telemetry` 的统一前端观测列表示例

默认环境变量约定：

- `VITE_APP_API_SERVER`：后端 API 基地址，默认 `/api`
- `VITE_APP_FRAMEWORK_BASE_PATH`：框架能力端点基路径，默认 `/framework/example`
- `VITE_APP_OBSERVABILITY` / `VITE_APP_TELEMETRY_ENDPOINT`：前端可观测开关和上报地址

后续用于继续沉淀：

- host / remote 标准目录结构
- 统一应用配置 schema
- 模块联邦接入协议
- 默认测试、类型检查与发布脚本

当前阶段先保留模板目录与说明，避免新业务继续直接复制历史应用代码。

优先使用 CLI 生成：

```bash
soar create crm-sales
```

仓库内如果要本地调试 CLI，也可以：

```bash
pnpm create:app -- crm-sales
```

旧的根级脚本入口继续保留，作为兼容方式：

```bash
APP_KIND=business APP_NAME=crm-sales node ./scripts/bootstrap-web-app.mjs
```

可选变量：

- `APP_TITLE`: 自定义页面和运行时标题，例如 `APP_TITLE="CRM Sales"`
- `APP_FRAMEWORK_BASE_PATH`: 自定义框架能力端点基路径，例如 `APP_FRAMEWORK_BASE_PATH=/framework/crm-sales`
- `APP_COPYRIGHT_COMPANY`: 自定义版权公司名
- `APP_DRY_RUN=true`: 先只查看将生成的目录和替换项

脚本会把模板白名单文件复制到 `soar-web/apps/<APP_NAME>`，并同步替换包名、页面标题、默认 framework base path 与版权占位。

如果要生成到 `soar` 仓库外，额外传：

```bash
APP_KIND=business APP_TARGET_DIR=/absolute/path/my-app APP_FRAMEWORK_VERSION=1.0.0 APP_NAME=my-app node ./scripts/bootstrap-web-app.mjs
```

这时脚本不会保留 `workspace:*`，而会改写成普通版本依赖，并把 `tsconfig` 调整为消费 `@soar/tsconfig`。
