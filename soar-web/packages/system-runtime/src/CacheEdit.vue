<template>
  <el-dialog
    v-model="dialog.dialogFormVisible"
    @close="onClose"
    align-center
    destroy-on-close
    width="80%"
    lock-scroll
  >
    <template #header>
      <div class="el-dialog-header">
        <el-icon>
          <View />
        </el-icon>
        KEY:<span style="margin: 0 20px 0 10px">{{ cacheModel.key }}</span>
        TTL:<span style="margin: 0 10px">{{ cacheModel.expire }}</span>
      </div>
    </template>
    <div class="el-dialog-container">
      <vue-json-pretty :data="cacheModel.value" :show-length="true" :show-icon="false" />
    </div>
    <template #footer>
      <div class="dialog-footer">
        <el-button v-if="dialog.canRefresh" type="primary" @click="handleRefresh">刷 新</el-button>
        <el-button type="danger" @click="handleDelete">删 除</el-button>
        <el-button @click="dialog.dialogFormVisible = false">取 消</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import toast from "@soar/core/common/toast";
import { getCacheInfo, refreshCache, removeCache, type CacheRecord } from "@soar/system-api/system/cache";
import type { ApiResult } from "@soar/shared";
import { View } from "@element-plus/icons-vue";
import VueJsonPretty from "vue-json-pretty";
import "vue-json-pretty/lib/styles.css";
import { nextTick, reactive } from "vue";

const dialog = reactive<{
  dialogFormVisible: boolean;
  canRefresh: boolean;
}>({
  dialogFormVisible: false,
  canRefresh: false,
});

const cacheModel = reactive<CacheRecord>({
  id: 0,
  type: "",
  name: "",
  key: "",
  value: "",
  expire: "",
  size: "",
});

function initData(key: string) {
  if (!key) {
    return;
  }
  getCacheInfo(key).then((ret: ApiResult<CacheRecord>) => {
    if (ret.code === 0) {
      Object.assign(cacheModel, ret.data);
      if (!ret.data.expire && ret.data.value) {
        refreshTTL();
      }
    }
  });
}

function show(data?: CacheRecord) {
  if (data) {
    dialog.canRefresh = data.type === "1";
    Object.assign(cacheModel, data);
    initData(data.key);
  }
  dialog.dialogFormVisible = true;
}

function reset(): void {
  Object.assign(cacheModel, {
    id: 0,
    type: "",
    name: "",
    key: "",
    value: "",
    expire: "",
    size: "",
  });
}

function refreshTTL() {
  setTimeout(() => {
    initData(cacheModel.key);
  }, 1000);
}

function handleRefresh() {
  toast
    .confirm("确定要删除选定缓存吗？", "警告", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    })
    .then(() => {
      return refreshCache(cacheModel.key);
    })
    .then((ret: ApiResult<CacheRecord>) => {
      if (ret.code === 0) {
        refreshTTL();
        toast.success("刷新成功");
      }
    })
    .catch((e) => {
      console.error(e);
    });
}

function handleDelete() {
  toast
    .confirm("确定要删除该缓存吗？", "警告", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    })
    .then(() => {
      return removeCache(cacheModel.key);
    })
    .then((ret: ApiResult<null>) => {
      if (ret.code === 0) {
        dialog.dialogFormVisible = false;
        toast.success("删除成功");
      }
    })
    .catch((e) => {
      console.error(e);
    });
}

function onClose() {
  nextTick(() => {
    reset();
  });
}

defineExpose({ show });
</script>

<style scoped lang="scss">
.el-dialog-container {
  height: calc(100vh - 200px);
  overflow: auto;
}
</style>
