# CI 约定

当前主流水线位于根目录 [ci.yml](.github/workflows/ci.yml:1)。

约定：

- PR 额外执行 `dependency-review`，对依赖漏洞变更做高危阻断
- 根级 `governance` job 会生成并校验整组 release artifacts，并上传 `artifacts/release` 作为 CI 产物；其中包含 `release-manifest.json`、`release-readiness.json`、`governance-report.json`、`frontend-release-notes.md`、`backend-release-notes.md` 等发布追踪快照
- 前端以 `soar-web` 为工作目录执行 `lint / prettier / stylelint / typecheck / unit test / build`，并在同一条检查链里额外执行 `coverage`
- 前端 E2E 当前以 `templates/business-app` 为 smoke 基线，CI 里会先执行 `pnpm test:e2e:install` 再跑 `pnpm test:e2e`
- 前端覆盖率当前通过 `pnpm test:coverage` 收口到阶段性公共包基线文件，并固定 `70%` 的 `statements / branches / functions / lines` 阈值
- 前端公共包与模板的变更，需先通过 `bash infra/scripts/check-frontend-changeset.sh`
- 后端以 `soar-boot` 为工作目录执行 `mvn verify`
- 后端当前也会先执行 `mvn spotless:check`，把 Java 格式基线收进主干流水线
- 后端 `framework-v2-skeleton` 的 `validate` 会覆盖 `BOM + kernel + starter + module + app` 当前主干骨架
- 后端 `with-report` 额外执行独立 `validate`，覆盖 `soar-dependencies-bom + soar-kernel-common + soar-kernel-api + soar-impl-report + soar-module-report`
- 后端 `boot-unit-test` 当前会统一覆盖 starter 自动配置测试、module auto-configuration 测试（含 `with-report` 下的 `soar-module-report`），以及 admin/example app 的 HTTP 契约测试
- 后端框架骨架还会额外执行 admin/example app 的 HTTP 契约测试，确保 `/framework/...` 端点在真实应用装配下可用
- 后端 starter 集成测试统一走 `bash infra/scripts/run-boot-testcontainers.sh`
- `governance`、`web`、`boot` 三个 job 分别统一走 `make governance-ci`、`PNPM_INSTALL_FLAGS=--frozen-lockfile make web-ci`、`make boot-ci`
- 根目录 `Makefile` 需要与 CI 门禁保持同步
