<script setup lang="ts">
import { StoreGeneric, storeToRefs } from "pinia";
import { useRouter } from "vue-router";
import { ArrowDown, House, SwitchButton, User } from "@element-plus/icons-vue";

import { useAppStore, useUserStore } from "@soar/core/stores";
import { HostLogo } from "@soar/host-core";
import logoSmall from "@soar/assets/logo/logo_small.png";

const router = useRouter();
const appStore = useAppStore();
const userStore = useUserStore();
const { logoSrc, logoTitle } = storeToRefs(<StoreGeneric>appStore);
const { userInfo } = storeToRefs(<StoreGeneric>userStore);

const goHome = () => {
  router.push("/");
};

const goProfile = () => {
  router.push("/user/profile");
};

const logout = async () => {
  await userStore.logout();
  await router.push("/login");
};
</script>

<template>
  <div class="host-header">
    <div class="brand">
      <HostLogo :src="logoSrc || logoSmall" :title="logoTitle" />
    </div>
    <div class="actions">
      <el-button text @click="goHome">
        <el-icon><House /></el-icon>
        <span>首页</span>
      </el-button>
      <el-dropdown>
        <span class="user-entry">
          <el-icon><User /></el-icon>
          <span>{{ userInfo?.name || userInfo?.userName || "当前用户" }}</span>
          <el-icon><ArrowDown /></el-icon>
        </span>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item @click="goProfile">个人中心</el-dropdown-item>
            <el-dropdown-item @click="logout">
              <el-icon><SwitchButton /></el-icon>
              <span>退出登录</span>
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </div>
</template>

<style scoped lang="scss">
.host-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 100%;
  padding: 0 16px 0 0;
}

.brand {
  min-width: 220px;
}

.actions {
  display: flex;
  align-items: center;
  gap: 16px;
  color: #fff;
}

.user-entry {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: #fff;
}
</style>
