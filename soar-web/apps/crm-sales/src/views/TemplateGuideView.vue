<template>
  <section class="panel guide-panel">
    <div class="panel-head">
      <div>
        <p class="section-kicker">Template Guide</p>
        <h2>最小接入清单</h2>
      </div>
    </div>

    <div class="guide-grid">
      <article>
        <h3>1. 初始化运行时配置</h3>
        <p>入口文件优先调用 `initConfig`，把品牌信息、接口地址和观测开关集中到统一 schema。</p>
      </article>
      <article>
        <h3>2. 复用公共列表协议</h3>
        <p>列表查询默认走 `PageQuery`，统一 `pageNum`、`pageSize`、`keyword`、`sortBy`、`sortOrder`。</p>
      </article>
      <article>
        <h3>3. 接入框架能力端点</h3>
        <p>示例页通过 `getFrameworkCapabilities` 访问 `/framework/.../capabilities`，可直接换成业务自己的框架 app 基路径。</p>
      </article>
      <article>
        <h3>4. 保留观测和路由骨架</h3>
        <p>模板已接好 `vue-router` 和前端观测埋点，新业务只需要继续扩展页面与领域 API。</p>
      </article>
    </div>
  </section>
</template>
