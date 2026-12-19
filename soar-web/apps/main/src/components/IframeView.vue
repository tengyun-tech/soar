<script setup lang='ts'>
import { useRoute } from 'vue-router'
import { routeFullPath } from '@/router'
import IframeComponent from "@soar/component/iframe/IframeComponent.vue"

const route = useRoute();
const url = routeFullPath(route.meta?.url as string);
</script>
<template>
  <iframe-component class='iframe' width='100%' height='100%' :src='url' frameborder='0' />
</template>

<style scoped lang='scss'>
  .iframe{
    height: calc(100vh - 125px);
  }
</style>

