<template>
  <div class="desktop-page">
    <section class="hero-card">
      <p class="eyebrow">Host Template</p>
      <h1>新的宿主应用可以从这里起步</h1>
      <p class="summary">
        当前模板已经接入统一菜单权限、模块联邦运行时和头部插槽。
        正式项目优先走数据库菜单；如果后端菜单还没接通，也可以临时启用静态菜单兜底。
      </p>
    </section>
    <section class="tips-grid">
      <el-card>
        <template #header>改 remote</template>
        <code>src/federation/remotes.json</code>
      </el-card>
      <el-card>
        <template #header>接数据库菜单</template>
        <code>menu.component = system/views/system/User</code>
      </el-card>
      <el-card>
        <template #header>静态菜单兜底</template>
        <code>VITE_APP_USE_STATIC_MENUS=true</code>
      </el-card>
      <el-card>
        <template #header>改头部样式</template>
        <code>src/components/Header.vue</code>
      </el-card>
    </section>
  </div>
</template>

<style scoped lang="scss">
.desktop-page {
  display: grid;
  gap: 20px;
  padding: 16px;
}

.hero-card {
  padding: 28px;
  border-radius: 24px;
  background: linear-gradient(135deg, #eff6ff, #ecfeff);
}

.eyebrow {
  margin: 0 0 8px;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  color: #2563eb;
}

.hero-card h1 {
  margin: 0 0 12px;
  font-size: 32px;
}

.summary {
  max-width: 720px;
  margin: 0;
  line-height: 1.8;
  color: #334155;
}

.tips-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
}
</style>
