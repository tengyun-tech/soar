<script setup lang="ts">
import { useUserStore } from "@soar/core/stores";
import PasswordInput from "@soar/component/PasswordInput.vue";

const userStore = useUserStore();
</script>

<template>
  <div>
    <h1>hello {{ userStore.name }}</h1>
    <PasswordInput />
  </div>
</template>
