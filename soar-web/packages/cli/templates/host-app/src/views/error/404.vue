<template>
  <div class="not-found">
    <h1>404</h1>
    <p>页面不存在或尚未接入这个宿主应用。</p>
    <el-link href="/#/">返回首页</el-link>
  </div>
</template>

<style scoped lang="scss">
.not-found {
  display: grid;
  place-items: center;
  min-height: 70vh;
  text-align: center;
  gap: 12px;
}

.not-found h1 {
  margin: 0;
  font-size: 72px;
}
</style>
