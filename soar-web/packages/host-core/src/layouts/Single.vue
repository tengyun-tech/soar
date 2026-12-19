<script setup lang="ts">
import { provide, ref } from "vue";

import AppMain from "../components/AppMain.vue";

const backgroundColor = ref("#222d32");
provide("backgroundColor", backgroundColor);
</script>

<template>
  <el-container class="layout">
    <el-container class="main">
      <AppMain height="100vh" />
    </el-container>
  </el-container>
</template>

<style scoped lang="scss">
.layout {
  width: 100%;
  height: 100%;

  .el-aside {
    height: 100%;
    transition: width 0.28s;
  }

  .main {
    width: 100%;
    transition: width 0.28s;

    .header {
      padding: 0;
    }

    .content {
      padding: 0;
    }

    .footer {
      padding: 0;
    }
  }
}
</style>
