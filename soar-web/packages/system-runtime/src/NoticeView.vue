<template>
  <el-dialog
    :title="dialog.title"
    v-model="dialog.dialogFormVisible"
    @close="onClose"
    align-center
    destroy-on-close
    width="800px"
  >
    <div class="notice-container">
      <el-row class="notice-info">
        <el-col :spa="24">
          <div class="notice-head">
            <div class="title">{{ noticeModel.title }}</div>
            <div>
              <span class="read-cnt">阅读量：{{ noticeModel.readCnt || 0 }}</span>
              <span>{{ noticeModel.author || "" }} 发布于 {{ noticeModel.updatedAt || noticeModel.createdAt }}</span>
            </div>
          </div>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="24">
          <div v-html="noticeModel.content"></div>
        </el-col>
      </el-row>
    </div>
  </el-dialog>
</template>

<script setup lang="ts">
import { readNotice, type NoticeRecord } from "@soar/core/api/notice";
import type { ApiResult } from "@soar/shared";
import { nextTick, reactive } from "vue";

const dialog = reactive<{
  dialogFormVisible: boolean;
  title: string;
}>({
  dialogFormVisible: false,
  title: "通知阅读",
});

const noticeModel = reactive<NoticeRecord>({
  cover: "",
  type: "",
  title: "",
  description: "",
  content: "",
  files: "",
  readCnt: 0,
  author: "",
  createdAt: "",
  updatedAt: "",
  recvs: [],
  fileList: [],
});

function show(data?: NoticeRecord) {
  if (!data?.id) {
    return;
  }
  readNotice(data.id).then((ret: ApiResult<NoticeRecord>) => {
    if (ret.code === 0) {
      Object.assign(noticeModel, ret.data);
    }
    dialog.dialogFormVisible = true;
  });
}

function reset(): void {
  Object.assign(noticeModel, {
    cover: "",
    type: "",
    title: "",
    description: "",
    content: "",
    files: "",
    readCnt: 0,
    author: "",
    createdAt: "",
    updatedAt: "",
    recvs: [],
    fileList: [],
  });
}

function onClose() {
  nextTick(() => {
    reset();
  });
}

defineExpose({ show });
</script>

<style scoped>
.notice-container {
  height: calc(100vh - 110px);
  overflow: auto;
  padding: 10px 20px;

  .notice-head {
    border-bottom: 1px solid #f4f4f4;
    padding: 10px 0;
    margin-bottom: 15px;

    .read-cnt {
      margin-right: 20px;
    }

    .title {
      font-size: 18px;
      font-weight: bold;
      margin-bottom: 5px;
    }
  }
}
</style>
