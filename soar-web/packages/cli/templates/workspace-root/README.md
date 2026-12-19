# Soar Workspace Project

`Soar Workspace Project` 是一个基于 `@soar/*` 发布包搭建的完整前端工作区。

目录说明：

- `apps/main`: 宿主壳应用
- `apps/system`: 系统管理子应用
- `packages`: 项目私有包扩展目录

安装依赖：

```bash
corepack pnpm install
```

启动联调：

```bash
corepack pnpm dev:all
```

单独启动：

```bash
corepack pnpm dev:main
corepack pnpm dev:system
```

构建：

```bash
corepack pnpm build:main
corepack pnpm build:system
```

说明：

- 当前工作区默认消费 `@soar/*` 发布包，不内置框架源码
- `apps/main` 默认通过 `system` remote 对接 `apps/system`
- 如需私有扩展包，可在 `packages/` 下新增
