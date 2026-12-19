<script setup lang="ts">
import IframeComponent from "@soar/component/iframe/IframeComponent.vue";
const url = "/api/druid/index.html";
</script>

<template>
  <iframe-component class="iframe" :src="url" />
</template>

<style scoped lang="scss">

</style>

