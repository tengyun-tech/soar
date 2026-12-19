# Soar

`Soar` 由两个子工程组成：

- `soar-web`: Vue 3 + Vite 前端框架仓
- `soar-boot`: Spring Boot 3 后端平台仓

根目录负责统一工程治理，子工程继续保留各自的构建边界。

## 环境要求

- Node.js `20.19.0`
- pnpm `9`
- JDK `17`
- Maven `3.9+`

## 快速开始

建议先验证本机环境基线：

```bash
make doctor
```

如需把环境诊断结果保存成 JSON，便于排障或共享给其他协作者，可使用：

```bash
make doctor-report
```

默认会输出到 `artifacts/environment/env-baseline.json`，即使命令失败也会先写出当前机器的实际版本和不匹配项。

前端：

```bash
make web-install
make web-check
```

后端：

```bash
make boot-verify
```

如需在本地运行基于 Testcontainers 的 starter 集成测试，优先使用：

```bash
bash infra/scripts/run-boot-testcontainers.sh
```

该脚本会优先补齐 `DOCKER_HOST` / 临时 `DOCKER_CONFIG`，并默认注入 `TESTCONTAINERS_RYUK_DISABLED=true` 以规避部分 Docker Desktop 场景下的 Ryuk 兼容噪声；如果本机 Docker API 仍无法被 Testcontainers 正常识别，相关 IT 会按 `disabledWithoutDocker` 约定自动跳过，而不是误报为仓库 wiring 失败。

如需执行与 CI 对齐的根级治理入口，优先使用：

```bash
make governance-ci
```

如需把根级治理门禁的通过/失败结果保存成结构化报告，可使用：

```bash
make governance-report-artifact
```

如需在发布前查看当前工作区是否具备“可追踪发布”的最小条件，可使用：

```bash
make release-ready-check
```

这条检查当前除了 `changeset`、Git 提交和工作区状态外，也会同步纳入本机 `Node / pnpm / JDK / Maven` 环境基线；如果机器版本不符合蓝图要求，可继续执行 `make doctor` 或 `make doctor-report` 查看详细修复建议。

当前根目录也已经把 Node / JDK 基线锚定到 [`.nvmrc`](.nvmrc) 和 [`.java-version`](.java-version)，便于新机器优先按仓库事实对齐版本，再执行治理脚本确认。

如果想直接查看推荐的环境对齐命令，可执行：

```bash
make doctor-bootstrap
```

仅查看阻塞原因而不让命令失败时，可使用：

```bash
make release-readiness-report
```

如需把发布就绪状态保存成结构化产物，便于 CI 或发布记录复用，可使用：

```bash
make release-readiness-artifact
```

如需单独查看“正式发前端包、Maven 制品、参考应用镜像还差什么”，可使用：

```bash
make release-publish-plan
```

如需本地直接演练参考应用镜像构建，可使用：

```bash
make boot-app-image
```

如需快速生成一个新的后端业务 app 骨架，可使用：

```bash
make boot-new-app-bootstrap APP_NAME=crm-sales
```

如果希望前后端统一走同一套 CLI 体验，也可以直接使用：

```bash
cd soar-web
pnpm create:workspace -- crm-sales --kind backend
pnpm create:app -- billing --kind backend
```

当输出目录位于 `soar-boot/apps/` 下时，这条脚本现在还会默认把新 app 自动接入 `framework-v2-skeleton`、`boot-skeleton-validate`、`boot-app-contract-test` 和 `boot-app-image`。如果只想先生成目录、不改 root lanes，可追加 `APP_AUTO_REGISTER=false`。

如需本地演练前端公共包/模板发包但不真正上传，可使用：

```bash
make web-release-config-bootstrap
make web-publish-dry-run
```

当前脚本会读取 `SOAR_NPM_REGISTRY`，或读取本地 `soar-web/release.config.json`；仓库内附带了 `soar-web/release.config.example.json` 作为模板。
注意：模板中的示例 registry 只用于占位提示，不会被发布脚本或 `release-publish-plan` 视为真实可用配置。

如需查看前端 `changeset` 门禁到底命中了哪些包、模板和工作区改动，可使用：

```bash
make changeset-report
```

如需一次性生成完整的发布治理产物集，可使用：

```bash
make release-artifacts
```

当前这组产物还会包含一个目录级入口：

- `artifacts/release/env-baseline.json`
- `artifacts/release/governance-report.json`
- `artifacts/release/release-readiness.json`
- `artifacts/release/release-publish-plan.json`
- `artifacts/release/migration-gap-inventory.json`
- `artifacts/release/migration-reduction-plan.json`
- `artifacts/release/blueprint-completion-report.json`
- `artifacts/release/worktree-staging-plan.md`
- `artifacts/release/release-artifacts-index.json`
- `artifacts/release/release-artifacts-summary.md`

如需顺手校验这组产物及其索引是否自洽，可使用：

```bash
make release-artifacts-check
```

这条命令当前会同时校验 `release-manifest`、`frontend-changeset-report`、`release-readiness`、`governance-report`、`env-baseline`、`release-publish-plan` 六份核心 JSON 的关键字段结构，以及 `release-manifest` 里的质量门禁矩阵和 `release-artifacts-index.json` 对它们的索引关系。

如需在本地演练与 GitHub Actions 对齐的完整 job 级入口，可直接使用：

```bash
make web-ci
make boot-ci
```

`make web-ci` 当前会先执行 `web-install`，再继续 changeset、check（含 `vitest` 覆盖率 `70%` 阶段性门禁）和 E2E 流程；如需保留 CI 的锁文件语义，可追加 `PNPM_INSTALL_FLAGS=--frozen-lockfile`。

如果 Docker Hub 较慢，可额外追加 `SOAR_TESTCONTAINERS_USE_MIRROR=1`。

脚本会自动补齐 `DOCKER_HOST`、临时空白 `DOCKER_CONFIG`、`TESTCONTAINERS_PULL_PAUSE_TIMEOUT`、`TESTCONTAINERS_CHECKS_DISABLE` 等本地兼容配置；如需自定义镜像，可继续通过 `SOAR_TESTCONTAINERS_REDIS_IMAGE`、`SOAR_TESTCONTAINERS_MINIO_IMAGE`、`SOAR_TESTCONTAINERS_RYUK_IMAGE` 覆盖。

说明：

- `soar-impl-report` 目前默认不参与主干构建。
- 如需启用报表模块，可显式打开 `with-report` profile。
- 当前 `with-report` 已补齐独立 reactor 依赖，可直接运行 `mvn -B -ntp -Denforcer.skip=true -Pwith-report -pl dependencies/soar-dependencies-bom,kernel/soar-kernel-common,kernel/soar-kernel-api,soar-impl-report,modules/soar-module-report -am validate`。
- `ureport` 在线设计器 servlet 仍未恢复，现阶段保留的是预览和导出能力，HTML 预览通过适配器直出，不再依赖旧 servlet 控制台。
- 文件上传根目录建议通过 `SOAR_FILE_STORAGE` 环境变量外置配置；默认回落到 `${user.home}/.soar/files`。

## 工程治理与仓库结构

根目录包含以下公共工程资产：

- `soar-web/`：Vue 3 + Vite + TypeScript 前端框架与公共包工作区
- `soar-boot/`：Spring Boot 3 + Java 17 后端平台与多模块工程
- `soar.sql`：MySQL 初始化数据库表结构脚本
- `.agents/`：AI 编程助手项目级 Skill 配置目录（内置 `init-soar-project` 脚手架引导技能）
- `.editorconfig`：基础代码格式约定
- `.github/workflows/ci.yml`：前后端基础 CI 流水线
- `.nvmrc` / `.java-version`：Node.js 与 JDK 版本基线
- `Makefile`：本地与 CI 共用的常用校验与构建命令入口
- `infra/`：CI 门禁、环境检查、可观测性告警样板与发布治理脚本目录
- `LICENSE`：Apache License 2.0 开源协议

## 开源协议

本项目基于 [Apache License 2.0](LICENSE) 协议开源。
