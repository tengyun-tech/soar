# Host App Template

这个模板用于生成新的微前端宿主应用，定位是“薄壳”：

- 运行时能力走 `@soar/host-core`
- 模块联邦构建走 `@soar/build`
- 项目只保留自己的 `Header`、登录页、静态菜单和 remote 清单

当前模板已经包含：

- 最小宿主应用入口 `src/main.ts`
- 通用壳包装 `src/layout/Layout.vue`
- 轻量头部 `src/components/Header.vue`
- 登录、修改密码、个人中心的基础页面
- `src/router/menus.json` 和 `src/federation/remotes.json` 两个主要定制点

注意：

- 如果你的项目菜单是维护在数据库表中，数据库菜单才是正式来源
- 当前模板里的 `src/router/menus.json` 更适合做本地示例、初始化数据或后端未接通时的兜底
- 也就是说，`menus.json` 不是必须长期保留的正式菜单源
- 当前模板默认关闭静态菜单，只有设置 `VITE_APP_USE_STATIC_MENUS=true` 时才会启用 `src/router/menus.json`

推荐配套方式：

- 壳运行时优先复用 `@soar/host-core`
- 系统管理页面优先复用 `@soar/system-runtime`
- 系统模块联邦暴露优先沿用 `apps/system`

优先改的地方：

- `src/federation/remotes.json`
- `src/router/menus.json`
- `src/components/Header.vue`
- `src/views/user/Login.vue`

如果要在仓库外消费，建议把 `workspace:*` 依赖替换成已发布的 `@soar/*` 版本。

如果你希望多个项目共享同一套壳和系统页，而不是各自维护一份，优先看：

- [packages/system-runtime/README.md](soar-web/packages/system-runtime/README.md)

最小接入步骤：

1. 生成宿主项目。
2. 在 `src/federation/remotes.json` 保留或补上 `system` remote。
3. 如果菜单来自数据库，在后端菜单表里维护类似 `system/views/system/User` 的组件路径。
4. 如果后端菜单还没接好，可以先设置 `VITE_APP_USE_STATIC_MENUS=true`，临时用 `src/router/menus.json` 演示联调。
5. 联调时同时启动宿主和 `system` 应用。

一个最小菜单示例：

```json
[
  {
    "name": "system_user",
    "title": "用户管理",
    "path": "/system/user",
    "component": "system/views/system/User"
  }
]
```

如果你的菜单表有 `component` 字段，这里这类值就应该落到数据库里，而不是长期写死在模板 JSON 中。

优先使用 CLI 生成：

```bash
soar create my-host --kind host
```

仓库内如果要本地调试 CLI，也可以：

```bash
pnpm create:app -- my-host --kind host
```

旧的脚本入口继续保留，作为兼容方式：

```bash
APP_KIND=host APP_NAME=my-host node ./scripts/bootstrap-web-app.mjs
```
