<script setup lang="ts">
import { ref } from "vue";
import { StoreGeneric, storeToRefs } from "pinia";
import { useRoute, useRouter } from "vue-router";

import { useAppStore } from "@soar/core/stores";

import LoginBox from "@/components/LoginBox.vue";
import PassModify from "@/views/user/PassModify.vue";
import { setupFederation } from "@/federation";

const appStore = useAppStore();
const router = useRouter();
const route = useRoute();
const { projectInfo } = storeToRefs(<StoreGeneric>appStore);
const modifyPwdDlg = ref(null);

const goHome = async function () {
  let path: any = "/";
  const query = route.query;
  if (query && query.redirect) {
    path = query.redirect || "";
    delete query.redirect;
  }
  await setupFederation();
  await router.replace({ path, query });
};

const handleModifyPass = function () {
  modifyPwdDlg.value && (modifyPwdDlg.value as any).show(true);
};
</script>

<template>
  <div class="login">
    <div class="login-panel">
      <div class="hero">
        <h1>{{ projectInfo.name }}</h1>
        <p>统一宿主壳模板，适合复用布局、菜单、权限和远程模块接入。</p>
      </div>
      <LoginBox @success="goHome" @password="handleModifyPass" />
    </div>
    <div class="el-login-footer">
      <div>建议使用谷歌浏览器、火狐浏览器或 360 浏览器极速模式访问本系统</div>
      <span>Copyright © {{ projectInfo.copyrightYear }} {{ projectInfo.copyrightCompany }} All Rights Reserved.</span>
      <p>
        <a target="_blank" href="https://beian.miit.gov.cn">{{ projectInfo.icp }}</a>
      </p>
    </div>
    <PassModify ref="modifyPwdDlg" />
  </div>
</template>

<style lang="scss" scoped>
.login {
  min-height: 100%;
  background:
    radial-gradient(circle at top left, rgba(14, 165, 233, 0.25), transparent 32%),
    linear-gradient(135deg, #0f172a, #111827 55%, #1f2937);
}

.login-panel {
  display: grid;
  grid-template-columns: 1.2fr 420px;
  gap: 48px;
  align-items: center;
  min-height: calc(100vh - 100px);
  padding: 40px 72px 120px;
}

.hero {
  color: #e5eefc;

  h1 {
    margin: 0 0 16px;
    font-size: 44px;
    line-height: 1.1;
  }

  p {
    max-width: 560px;
    margin: 0;
    font-size: 18px;
    line-height: 1.7;
    color: rgba(229, 238, 252, 0.82);
  }
}

.el-login-footer {
  position: fixed;
  bottom: 0;
  width: 100%;
  height: 100px;
  line-height: 30px;
  text-align: center;
  color: #fff;
  font-size: 14px;

  p a {
    color: #fff;
  }
}
</style>
