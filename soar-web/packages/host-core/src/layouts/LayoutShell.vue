<script setup lang="ts">
import { onBeforeMount, onBeforeUnmount, onMounted, provide, ref } from "vue";
import { StoreGeneric, storeToRefs } from "pinia";

import TagsView from "@soar/component/tagsView/index.vue";
import { useAppStore } from "@soar/core/stores";
import { isMobile } from "@soar/core/common/device";
import { setSkin } from "@soar/core/common/setting";
import { buildApiUrl } from "@soar/core/api/common";
import { themeUrl } from "@soar/core/api/userSetting";
import { loadDynamicCss } from "@soar/shared/utils/loadRes";

import HostAside from "../components/Aside.vue";
import HostAppMain from "../components/AppMain.vue";

const MENU_SHOW_MIN_WIDTH = 1024;
const { body } = document;

const appStore = useAppStore();
const { collapse, projectInfo, device } = storeToRefs(<StoreGeneric>appStore);

const appMainRef = ref(null);

const setCollapse = function (value: boolean) {
  appStore.setCollapse(value);
};

const toggleDevice = function (value: string) {
  appStore.toggleDevice(value);
};

onBeforeMount(() => {
  window.addEventListener("resize", resizeHandler);
});

onBeforeUnmount(() => {
  window.removeEventListener("resize", resizeHandler);
});

onMounted(() => {
  resizeHandler();
  loadDynamicCss(`${buildApiUrl(themeUrl())}?t=${new Date().getTime()}`);
  setSkin(projectInfo.value.skin);
});

const isHiddenMenu = function () {
  const rect = body.getBoundingClientRect();
  return rect.width - 1 < MENU_SHOW_MIN_WIDTH;
};

const resizeHandler = function () {
  if (!document.hidden) {
    const mobile = isMobile();
    const hidden = isHiddenMenu();

    setCollapse(!mobile && hidden);
    toggleDevice(mobile ? "mobile" : "desktop");
  }
};

const select = function () {
  if (device.value === "mobile") {
    setCollapse(!collapse.value);
  }
};

const reload = () => {
  (appMainRef.value as any).reload();
};

provide("reload", reload);
</script>

<template>
  <el-container class="layout">
    <el-header class="layout-header">
      <slot name="header" />
    </el-header>
    <el-container>
      <el-aside :class="collapse ? ' aside-collapse' : ''" v-if="device === 'desktop'">
        <HostAside :is-collapse="collapse" @select="select" />
      </el-aside>
      <el-drawer v-model:visible="collapse" direction="ltr" :with-header="false" size="220px" v-else>
        <HostAside :is-collapse="!collapse" @select="select" />
      </el-drawer>
      <el-main id="layout_main" class="layout-main" :class="{ hasTagsView: true }">
        <tags-view />
        <HostAppMain ref="appMainRef" height="calc(100vh - var(--header-height) - 41px)" />
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped lang="scss">
.layout {
  width: 100%;
  height: 100%;

  .layout-header {
    background: var(--header-bkcolor);

    &.el-header {
      --el-header-height: var(--header-height);
    }
  }

  .el-aside {
    height: 100%;
    transition: width 0.28s;
    border-right: var(--el-aside-border);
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

  .el-tab-pane {
    height: 100%;
    width: 100%;
  }
}

.el-tabs__content {
  height: calc(100% - 39px);
  padding: 0 !important;
  width: 100%;
}

.layout-main {
  padding: 0 !important;
}
</style>
