<script setup lang="ts">
import { useRoute } from "vue-router";

import { buildApiUrl } from "@soar/core/api/common";
import IframeComponent from "@soar/component/iframe/IframeComponent.vue";

const route = useRoute();
const rawUrl = route.meta?.url as string;
const url = /^https?:\/\/.*/.test(rawUrl) ? rawUrl : buildApiUrl(rawUrl);
</script>

<template>
  <iframe-component class="iframe" width="100%" height="100%" :src="url" frameborder="0" />
</template>

<style scoped lang="scss">
.iframe {
  height: calc(100vh - 125px);
}
</style>
