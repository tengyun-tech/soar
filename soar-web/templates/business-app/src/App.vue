<template>
  <div class="shell">
    <header class="hero">
      <div class="hero-copy">
        <p class="eyebrow">Framework Blueprint</p>
        <h1>Business App Template</h1>
        <p class="hero-text">
          这个模板直接复用统一运行时配置、分页协议、可观测能力和框架自描述接口，作为新业务应用的最小起点。
        </p>
      </div>
      <dl class="hero-facts">
        <div>
          <dt>Runtime Config</dt>
          <dd>`@soar/config`</dd>
        </div>
        <div>
          <dt>Observability</dt>
          <dd>`@soar/core/observability`</dd>
        </div>
        <div>
          <dt>Framework API</dt>
          <dd>`/framework/.../capabilities`</dd>
        </div>
      </dl>
    </header>

    <nav class="tabs">
      <RouterLink to="/" class="tab" active-class="is-active">框架能力</RouterLink>
      <RouterLink to="/audits" class="tab" active-class="is-active">审计轨迹</RouterLink>
      <RouterLink to="/telemetry" class="tab" active-class="is-active">前端观测</RouterLink>
      <RouterLink to="/about" class="tab" active-class="is-active">接入说明</RouterLink>
    </nav>

    <main class="content">
      <RouterView />
    </main>
  </div>
</template>

<script setup lang="ts">
import {RouterLink, RouterView} from "vue-router";
</script>
