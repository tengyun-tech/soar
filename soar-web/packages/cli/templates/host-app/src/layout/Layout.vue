<script setup lang="ts">
import { HostLayoutShell } from "@soar/host-core";

import Header from "@/components/Header.vue";
</script>

<template>
  <HostLayoutShell>
    <template #header>
      <Header />
    </template>
  </HostLayoutShell>
</template>
