# System Runtime

`@soar/system-runtime` 用来承载可复用的“系统管理前端能力”。

目标很简单：

- 让 `apps/system` 继续作为系统应用和模块联邦暴露层存在
- 让真正的页面实现沉淀到可发布、可复用的 package 里
- 让新项目不必再复制一份壳代码和系统管理页面代码

## 当前定位

建议按下面的职责拆分：

- `@soar/host-core`
  - 宿主壳运行时
  - 登录态、菜单装配、路由守卫、remote 加载
- `@soar/system-api`
  - 系统管理相关 API 类型和请求封装
- `@soar/system-runtime`
  - 系统管理页面、编辑页、详情页等可直接复用的 Vue 页面组件
- `apps/system`
  - 系统应用入口
  - 对外 expose 保持稳定
  - 每个页面只保留一层薄 wrapper

## 推荐目录模式

当一个系统页面需要沉淀为可复用能力时，推荐保持下面的结构：

```text
packages/system-runtime/src/
  Notice.vue
  NoticeEdit.vue
  NoticeView.vue
  index.ts

apps/system/src/views/system/
  Notice.vue
  NoticeEdit.vue
  NoticeView.vue
```

其中：

- `packages/system-runtime/src/*.vue` 放真实实现
- `apps/system/src/views/system/*.vue` 只做包裹转发

wrapper 示例：

```vue
<script setup lang="ts">
import { SystemNotice } from "@soar/system-runtime";
</script>

<template>
  <system-notice />
</template>
```

这样做的好处是：

- `apps/system` 的路由路径不用改
- 模块联邦 expose 路径不用改
- 新项目可以直接消费 `@soar/system-runtime`
- 历史项目还能沿用原来的页面入口

## 新页面抽离步骤

推荐按下面顺序操作：

1. 把原页面实现复制到 `packages/system-runtime/src/<Name>.vue`
2. 如果页面引用了同目录组件，优先一起迁入 `system-runtime`
3. 如果页面引用了 `@/views/system/...`，改成 package 内相对引用
4. 在 `packages/system-runtime/src/index.ts` 导出 `System<Name>`
5. 把 `apps/system/src/views/system/<Name>.vue` 改成薄 wrapper
6. 执行类型和构建校验

建议校验命令：

```bash
corepack pnpm --pm-on-fail=ignore --filter @soar/system-runtime typecheck
corepack pnpm --pm-on-fail=ignore --filter @soar/system-runtime build:types
corepack pnpm --pm-on-fail=ignore --filter system build
```

## 新项目如何复用

### 方案一：单体项目直接复用

如果新项目本身就是一个单体前端，可以直接：

- 引入 `@soar/system-api`
- 引入 `@soar/system-runtime`
- 在自己的路由里注册这些页面

示意：

```ts
import { createRouter, createWebHistory } from "vue-router";
import { SystemUser, SystemRole, SystemNotice } from "@soar/system-runtime";

export default createRouter({
  history: createWebHistory(),
  routes: [
    { path: "/system/user", component: SystemUser },
    { path: "/system/role", component: SystemRole },
    { path: "/system/notice", component: SystemNotice },
  ],
});
```

适合：

- 内部管理后台
- 不需要模块联邦拆分的项目

### 方案二：微前端项目复用

如果是微前端体系，建议：

- 宿主项目基于 `templates/host-app`
- 统一壳能力走 `@soar/host-core`
- 系统应用继续通过 `apps/system` 暴露页面
- 业务项目只在菜单和 remote 清单里接入系统模块

适合：

- 多个业务前端共享同一套壳和系统页
- 需要独立部署业务应用

## 宿主项目怎么接入

宿主项目只做两件事：

1. 在 `src/federation/remotes.json` 注册 system remote
2. 在菜单来源里挂系统菜单

这里的“菜单来源”分两种：

- 正式项目：通常是后端数据库菜单表
- 模板/演示/本地联调：可以先用 `src/router/menus.json`
- 当前 `templates/host-app` 默认关闭静态菜单，只有设置 `VITE_APP_USE_STATIC_MENUS=true` 才会启用该 fallback

宿主不应该再维护：

- 系统用户页源码
- 系统角色页源码
- 系统字典页源码
- 系统通知页源码

这些实现应尽量来自 `apps/system` 或 `@soar/system-runtime`，而不是再次复制。

## 最小实战示例

下面给一个“新建宿主并接入系统模块”的最小流程。

### 1. 生成宿主项目

在仓库内：

```bash
APP_KIND=host APP_NAME=portal-admin node ./scripts/bootstrap-web-app.mjs
```

生成后，重点关注：

- `apps/portal-admin/src/federation/remotes.json`
- `apps/portal-admin/src/router/menus.json`

如果你的菜单来自数据库，这里的 `menus.json` 只作为本地示例，不是最终菜单源。

### 2. 配置 system remote

`remotes.json` 最小示例：

```json
[
  {
    "name": "system",
    "port": 3001,
    "entry": "entry.js"
  }
]
```

含义是：

- remote 名叫 `system`
- 本地开发默认从 `http://localhost:3001/entry.js` 加载

### 3. 挂一个系统菜单

如果是数据库菜单，建议在菜单表里维护下面这样的 `component` 值。

如果后端菜单还没接通，也可以先在 `menus.json` 里临时写成这样：

```json
[
  {
    "name": "system_index",
    "title": "系统首页",
    "path": "/system/index",
    "visible": false,
    "index": true,
    "component": "system/views/Home"
  },
  {
    "name": "system_user",
    "title": "用户管理",
    "path": "/system/user",
    "component": "system/views/system/User"
  }
]
```

这里的关键是 `component` 字段：

- `system/views/Home` 对应 `apps/system` 暴露的 `./views/Home`
- `system/views/system/User` 对应 `apps/system` 暴露的 `./views/system/User`

而 `apps/system/src/views/system/User.vue` 现在只是一个薄 wrapper，真实实现已经来自 `@soar/system-runtime`。

### 4. 启动联调

至少启动这两个应用：

```bash
corepack pnpm --filter system dev
corepack pnpm --filter portal-admin dev
```

然后访问宿主应用里的：

- `/system/index`
- `/system/user`

如果菜单来源和 remote 配置正确，宿主就会直接加载系统应用暴露的页面。

### 5. 后续新增系统页怎么做

如果后面还要接入更多系统功能，优先复用已暴露页面，比如：

- `system/views/system/Role`
- `system/views/system/Dept`
- `system/views/system/Notice`
- `system/views/system/Logs`

如果系统应用里还没有这个 expose 对应的页面入口，再去 `apps/system` 增加 wrapper；如果页面本身是可共享系统能力，再继续沉淀到 `@soar/system-runtime`。

## 常用系统页面清单

下面这些 `component` 值可以直接写进宿主的菜单来源里。

如果你们项目是数据库菜单，那这些值应该存到菜单表的 `component` 字段，而不是写死在本地 JSON。

### 首页与基础管理

- 系统首页: `system/views/Home`
- 应用管理: `system/views/system/App`
- 用户管理: `system/views/system/User`
- 角色管理: `system/views/system/Role`
- 部门管理: `system/views/system/Dept`
- 机构管理: `system/views/system/Org`
- 岗位管理: `system/views/system/Post`
- 菜单管理: `system/views/system/Menu`
- 菜单权限: `system/views/system/MenuAccess`

### 参数与字典

- 参数配置: `system/views/system/Param`
- 系统配置: `system/views/system/Config`
- 字典管理: `system/views/system/Dict`
- 字典项管理: `system/views/system/DictItem`
- 地区管理: `system/views/system/Area`

### 内容与通知

- 文章管理: `system/views/system/Article`
- 消息管理: `system/views/system/Msg`
- 新闻管理: `system/views/system/News`
- 通知公告: `system/views/system/Notice`

### 运维与日志

- 缓存管理: `system/views/system/Cache`
- 操作日志: `system/views/system/Logs`
- 登录日志: `system/views/system/LoginLog`

### 其他系统能力

- 意见反馈: `system/views/system/Idea`
- 个人设置: `system/views/system/UserSetting`

如果你是做菜单配置，优先挂列表页入口；像 `Edit`、`View`、`Reply` 这类页面通常作为列表页内部跳转，不建议直接作为一级菜单暴露。

## 可直接粘贴的菜单示例

如果你想先快速搭一个“系统管理”菜单组，可以直接从下面这段开始。

正式项目里，这一组结构通常对应数据库中的一棵菜单树；本地开发时也可以先把它当成 `menus.json` 示例：

```json
[
  {
    "name": "system_index",
    "title": "系统首页",
    "path": "/system/index",
    "visible": false,
    "index": true,
    "component": "system/views/Home"
  },
  {
    "name": "system",
    "title": "系统管理",
    "path": "/system",
    "children": [
      {
        "name": "system_user",
        "title": "用户管理",
        "path": "/system/user",
        "component": "system/views/system/User"
      },
      {
        "name": "system_role",
        "title": "角色管理",
        "path": "/system/role",
        "component": "system/views/system/Role"
      },
      {
        "name": "system_dept",
        "title": "部门管理",
        "path": "/system/dept",
        "component": "system/views/system/Dept"
      },
      {
        "name": "system_org",
        "title": "机构管理",
        "path": "/system/org",
        "component": "system/views/system/Org"
      },
      {
        "name": "system_post",
        "title": "岗位管理",
        "path": "/system/post",
        "component": "system/views/system/Post"
      },
      {
        "name": "system_menu",
        "title": "菜单管理",
        "path": "/system/menu",
        "component": "system/views/system/Menu"
      },
      {
        "name": "system_dict",
        "title": "字典管理",
        "path": "/system/dict",
        "component": "system/views/system/Dict"
      },
      {
        "name": "system_param",
        "title": "参数配置",
        "path": "/system/param",
        "component": "system/views/system/Param"
      },
      {
        "name": "system_config",
        "title": "系统配置",
        "path": "/system/config",
        "component": "system/views/system/Config"
      },
      {
        "name": "system_notice",
        "title": "通知公告",
        "path": "/system/notice",
        "component": "system/views/system/Notice"
      },
      {
        "name": "system_logs",
        "title": "操作日志",
        "path": "/system/logs",
        "component": "system/views/system/Logs"
      },
      {
        "name": "system_login_log",
        "title": "登录日志",
        "path": "/system/login-log",
        "component": "system/views/system/LoginLog"
      }
    ]
  }
]
```

建议用法：

- 第一阶段先直接复制这段，保证 remote 和菜单链路跑通
- 第二阶段再按项目需要删减菜单项
- 如果你的菜单协议还支持 `icon`、`permission`、`visible`、`sort` 等字段，再在此基础上补充

如果现有 `menus.json` 里已经有其他业务菜单，通常只需要把上面的 `system` 节点合并进去，不需要整体替换。

## 数据库菜单表字段示例

如果正式菜单维护在数据库里，前端真正关心的核心字段通常是这些：

- `id`
  - 菜单主键
- `parentId`
  - 父级菜单 ID，顶级菜单一般为空、`0` 或根节点 ID，按你们后端约定为准
- `menuName`
  - 菜单名称
- `menuType`
  - 菜单类型
  - `M` = 目录
  - `C` = 菜单页
  - `F` = 按钮权限
- `orderNum`
  - 排序
- `path`
  - 路由路径，通常前端会优先用这个字段
- `url`
  - 有些后端把菜单地址放这里
- `target`
  - 打开方式，常见值是 `_self`、`_blank`
- `component`
  - 组件路径
  - 微前端 system 页面这里就写 `system/views/system/User` 这类值
- `redirect`
  - 目录默认跳转地址，常用于 `M` 类型
- `icon`
  - 菜单图标
- `visible`
  - 是否显示
- `perms`
  - 权限标识
- `remark`
  - 备注

按当前前端实现，建议这样理解：

- `M` 类型
  - 目录
  - `component` 建议为 `Layout`
  - 可以带 `redirect`
- `C` 类型
  - 可访问页面
  - `component` 必须是真正的页面路径
- `F` 类型
  - 按钮权限
  - 通常不出现在左侧菜单
  - 主要用于 `perms`

## 一组可录入的 system 菜单样例

下面这组不是 SQL，而是“接近菜单表字段”的示意数据，方便你录表或转换成初始化脚本。

```json
[
  {
    "id": 1000,
    "parentId": 0,
    "menuName": "系统管理",
    "menuType": "M",
    "orderNum": 100,
    "path": "/system",
    "url": "/system",
    "target": "_self",
    "icon": "fa fa-cogs",
    "visible": true,
    "component": "Layout",
    "redirect": "/system/user",
    "perms": "",
    "remark": "system 顶级目录"
  },
  {
    "id": 1001,
    "parentId": 1000,
    "menuName": "用户管理",
    "menuType": "C",
    "orderNum": 1,
    "path": "/system/user",
    "url": "/system/user",
    "target": "_self",
    "icon": "fa fa-user",
    "visible": true,
    "component": "system/views/system/User",
    "redirect": "",
    "perms": "system:user:list",
    "remark": "system 用户列表页"
  },
  {
    "id": 1002,
    "parentId": 1000,
    "menuName": "角色管理",
    "menuType": "C",
    "orderNum": 2,
    "path": "/system/role",
    "url": "/system/role",
    "target": "_self",
    "icon": "fa fa-users",
    "visible": true,
    "component": "system/views/system/Role",
    "redirect": "",
    "perms": "system:role:list",
    "remark": "system 角色列表页"
  },
  {
    "id": 1003,
    "parentId": 1000,
    "menuName": "部门管理",
    "menuType": "C",
    "orderNum": 3,
    "path": "/system/dept",
    "url": "/system/dept",
    "target": "_self",
    "icon": "fa fa-sitemap",
    "visible": true,
    "component": "system/views/system/Dept",
    "redirect": "",
    "perms": "system:dept:list",
    "remark": "system 部门列表页"
  },
  {
    "id": 1004,
    "parentId": 1000,
    "menuName": "通知公告",
    "menuType": "C",
    "orderNum": 4,
    "path": "/system/notice",
    "url": "/system/notice",
    "target": "_self",
    "icon": "fa fa-bullhorn",
    "visible": true,
    "component": "system/views/system/Notice",
    "redirect": "",
    "perms": "system:notice:list",
    "remark": "system 通知公告列表页"
  },
  {
    "id": 1005,
    "parentId": 1000,
    "menuName": "操作日志",
    "menuType": "C",
    "orderNum": 5,
    "path": "/system/logs",
    "url": "/system/logs",
    "target": "_self",
    "icon": "fa fa-file-text-o",
    "visible": true,
    "component": "system/views/system/Logs",
    "redirect": "",
    "perms": "system:logs:list",
    "remark": "system 操作日志列表页"
  },
  {
    "id": 1006,
    "parentId": 1001,
    "menuName": "用户删除",
    "menuType": "F",
    "orderNum": 1,
    "path": "",
    "url": "",
    "target": "_self",
    "icon": "",
    "visible": false,
    "component": "",
    "redirect": "",
    "perms": "system:user:remove",
    "remark": "用户管理删除按钮权限"
  }
]
```

### 录表时的实用规则

- 顶级“系统管理”目录一般建成 `M` 类型，`component` 写 `Layout`
- 真正页面菜单建成 `C` 类型，`component` 写 `system/views/...`
- 按钮权限建成 `F` 类型，重点填 `perms`
- `Edit`、`View`、`Reply` 这类内部页通常不需要单独建一级菜单
- `visible` 的最终存储格式要以你们后端接口实际返回给前端的格式为准
  - 当前代码对 `true/false`、`1/0`、部分字符串值都有兼容
  - 但最稳妥的是和现有菜单接口保持一致，不要单独发明一套

### 对宿主最关键的一列

如果只记一条，记 `component` 就够了：

- 宿主本地页：`@/views/...` 或本地解析后的视图路径
- system 微前端页：`system/views/system/User`
- system 首页：`system/views/Home`

只要数据库菜单把这一列维护对了，宿主就能通过现有模块联邦加载到对应页面。

## 模板项目怎么拿到最新能力

模板本身只解决“新建时的一致性”。

如果 `templates/host-app` 后续升级了，已经创建过的项目不会自动同步。推荐三种升级方式：

- 方式一：宿主尽量薄，核心能力都放到 `@soar/host-core`
- 方式二：系统页尽量放到 `@soar/system-runtime`
- 方式三：模板里只保留少量项目个性化文件

这样以后升级时：

- 壳能力升级主要靠升级 `@soar/host-core` 版本
- 系统页升级主要靠升级 `@soar/system-runtime` 版本
- 项目自身只需要处理少量模板差异

换句话说，模板不是升级通道，package 才是升级通道。

## 哪些代码应该放模板，哪些应该放包

建议按这个原则判断：

- 放模板
  - 项目名称
  - Logo/Header 样式
  - 登录页文案
  - remotes 清单
  - 菜单初始化数据
- 放 `@soar/host-core`
  - 壳布局
  - 鉴权和路由装配
  - 模块联邦运行时接入
  - 通用宿主启动逻辑
- 放 `@soar/system-runtime`
  - 用户、角色、部门、岗位、菜单
  - 字典、参数、配置、缓存
  - 通知、新闻、文章、留言
  - 日志、登录日志、意见反馈

如果一段代码预期会被多个项目长期共享，优先不要放模板，优先放 package。

## 当前已沉淀的系统页面

当前 `@soar/system-runtime` 已经包含这批系统页面：

- `SystemHome`
- `SystemApp`
- `SystemArea` / `SystemAreaEdit`
- `SystemArticle` / `SystemArticleEdit`
- `SystemCache` / `SystemCacheEdit`
- `SystemConfig`
- `SystemDept`
- `SystemDict` / `SystemDictEdit`
- `SystemDictItem` / `SystemDictItemEdit`
- `SystemIdea` / `SystemIdeaEdit` / `SystemIdeaReply`
- `SystemLoginLog`
- `SystemLogs`
- `SystemMenu`
- `SystemMenuAccess` / `SystemMenuAccessEdit`
- `SystemMsg` / `SystemMsgEdit`
- `SystemNews` / `SystemNewsEdit` / `SystemNewsView`
- `SystemNotice` / `SystemNoticeEdit` / `SystemNoticeView`
- `SystemOrg` / `SystemOrgEdit`
- `SystemParam`
- `SystemPost`
- `SystemRole`
- `SystemUser`
- `SystemUserChoose`
- `SystemUserSetting` / `SystemUserSettingEdit`

导出清单以 [src/index.ts](soar-web/packages/system-runtime/src/index.ts) 为准。

## 一条实用规则

后面新增系统功能时，优先问自己一句：

“这是某个项目特有的页面，还是未来多个项目都要复用的系统能力？”

如果答案偏向“多个项目都要复用”，就直接落到 `@soar/system-runtime`，不要再先堆回 `apps/system` 里。
