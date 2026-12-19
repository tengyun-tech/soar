<script setup lang="ts">
import { StoreGeneric, storeToRefs } from "pinia";

import { useUserStore } from "@soar/core/stores";

const userStore = useUserStore();
const { userInfo } = storeToRefs(<StoreGeneric>userStore);
</script>

<template>
  <div class="profile-page">
    <el-card>
      <template #header>
        <strong>个人中心</strong>
      </template>
      <dl class="profile-grid">
        <dt>用户名</dt>
        <dd>{{ userInfo?.userName || "-" }}</dd>
        <dt>姓名</dt>
        <dd>{{ userInfo?.name || "-" }}</dd>
        <dt>手机号</dt>
        <dd>{{ userInfo?.phoneNumber || "-" }}</dd>
        <dt>邮箱</dt>
        <dd>{{ userInfo?.email || "-" }}</dd>
      </dl>
    </el-card>
  </div>
</template>

<style scoped lang="scss">
.profile-page {
  padding: 24px;
}

.profile-grid {
  display: grid;
  grid-template-columns: 120px 1fr;
  gap: 12px 16px;
  margin: 0;
}

.profile-grid dt {
  font-weight: 600;
  color: #4b5563;
}

.profile-grid dd {
  margin: 0;
}
</style>
