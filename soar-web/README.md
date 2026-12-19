# soar-web

`soar-web` 是前端的框架层仓库，承载公共包和公共应用壳。

## 目录

- `packages/assets`: 公共静态资源
- `packages/shared`: 基础工具和通用能力
- `packages/core`: 框架级核心能力
- `packages/component`: 公共组件
- `packages/build`: Vite 和模块联邦构建配置
- `packages/host-core`: 宿主应用壳运行时与骨架组件
- `apps/main`: 主应用壳，默认端口 `3000`
- `apps/system`: 系统管理子应用，默认端口 `3001`
- `templates/host-app`: 新宿主应用模板
- `templates/business-app`: 新单体业务应用模板

`main`、`system` 以及外部业务子应用统一通过 `@soar/build` 提供的构建能力接入 Vite 和模块联邦配置。

## 安装

推荐使用 Node.js `20.19.0`，仓库根目录提供了 `.nvmrc`：

```bash
nvm use
```

在仓库根目录执行：

```bash
pnpm install
```

## 开发

启动主应用：

```bash
pnpm dev:main
```

启动系统子应用：

```bash
pnpm dev:system
```

同时启动 `system` 和 `main`：

```bash
pnpm dev:all
```

如果需要联调整体前端，请到业务系统根目录执行：

```bash
pnpm dev:all
```

这个命令会同时启动：

- `main`，端口 `3000`
- `system`，端口 `3001`

## 构建

构建主应用：

```bash
pnpm build:main
```

构建系统子应用：

```bash
pnpm build:system
```

说明：

- `build:main` 与 `build:system` 现在会先自动执行公共包声明产物预构建，补齐 `@soar/shared`、`@soar/auth`、`@soar/http`、`@soar/config`、`@soar/core`、`@soar/component` 的 `dist/types`，避免应用构建对本地残留产物产生隐式依赖。
- 如果直接进入 `apps/main` 或 `apps/system` 目录执行 `pnpm build`，也会通过 `prebuild` 走同样的依赖预热流程。

构建整个框架仓：

```bash
pnpm build
```

## 测试

单元测试：

```bash
pnpm test:unit
```

模板级 E2E 关键页面 smoke：

```bash
pnpm --filter @soar-template/business-app build
pnpm test:e2e:install
pnpm test:e2e
```

当前 smoke 用例会覆盖模板中的框架能力页、审计页、前端观测页和接入说明路由，作为业务模板最小可用性的基线验证。

## 模板生成

推荐使用全局 CLI：

```bash
pnpm add -g @soar/cli
soar init yuedong
soar create crm-sales
soar create portal-admin --kind host
soar init crm-sales --kind backend
soar create billing --kind backend
```

如果只是临时执行：

```bash
pnpm dlx @soar/cli create crm-sales
pnpm dlx @soar/cli init crm-sales --kind backend
```

如果要直接生成一个完整工作区：

```bash
pnpm dlx @soar/cli init yuedong
```

在框架仓库内本地调试 CLI：

```bash
pnpm create:app -- crm-sales
pnpm create:app -- portal-admin --kind host
pnpm create:app -- billing --kind backend
pnpm create:workspace -- crm-sales --kind backend
```

CLI 默认行为：

- `soar create <name>` 默认生成 `business` 应用
- `--kind host` 生成微前端宿主应用
- `soar init <name> --kind backend` 初始化完整后端项目结构
- `soar create <name> --kind backend` 在现有后端项目里新增一个 module
- `--kind backend-app` 直接按给定名字生成 Spring Boot 后端 app 骨架，不再默认拼接 `soar-` 和 `-app`
- `--kind backend-app --multi-module` 在现有后端项目里新增 app 时，同时生成 companion `impl` / `module`
- `soar init <project>` 生成完整工作区，默认包含 `apps/main`、`apps/system`、`packages/`
- 默认只生成文件，不自动安装依赖
- 如果当前目录是 `soar-web` 根目录，默认生成到 `apps/<name>`
- 否则默认生成到当前目录下的 `./<name>`

生成新的宿主应用：

```bash
APP_KIND=host APP_NAME=my-host node ./scripts/bootstrap-web-app.mjs
```

预览将生成什么：

```bash
APP_KIND=host APP_NAME=my-host APP_DRY_RUN=true node ./scripts/bootstrap-web-app.mjs
```

生成新的单体业务应用：

```bash
APP_KIND=business APP_NAME=my-app node ./scripts/bootstrap-web-app.mjs
```

上面这组 `APP_KIND=... node ./scripts/bootstrap-web-app.mjs` 入口会继续保留，作为兼容方式；新项目优先使用 `soar create`。

## 与 swms-web 的关系

- `soar-web` 负责框架层和公共应用壳
- `main`、`system` 和业务系统统一通过 `@soar/build`、`@soar/component`、`@soar/core`、`@soar/shared` 接入本仓库
- 业务系统`package.json` 中的 `dev:main`、`dev:system`、`build:main`、`build:system` 会直接调用本仓库命令
- 项目级发布脚本不放在本仓库，由具体业务仓自行维护

## Git 建议

本仓库已经初始化为独立 git 仓，可直接在根目录执行：

```bash
git status
git add .
git commit -m "chore: initialize soar-web framework repository"
```

如果后续要接远端仓库，再补充：

```bash
git remote add origin <your-remote-url>
git push -u origin main
```
