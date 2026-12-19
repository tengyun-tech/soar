<template>
  <el-dialog
    :title="dialog.title"
    v-model="dialog.dialogFormVisible"
    @close="onClose"
    align-center
    destroy-on-close
    width="800px"
  >
    <div class="news-container">
      <el-row class="news-info">
        <el-col :spa="24">
          <div class="news-head">
            <div class="title">{{ newsModel.title }}</div>
            <div>
              <span class="read-cnt">阅读量：{{ newsModel.viewCnt || 0 }}</span>
              <span>{{ newsModel.author || "" }} 发布于 {{ newsModel.updatedAt || newsModel.createdAt }}</span>
            </div>
          </div>
        </el-col>
      </el-row>
      <el-row>
        <el-col :span="24">
          <div v-html="newsModel.content"></div>
        </el-col>
      </el-row>
    </div>
  </el-dialog>
</template>

<script setup lang="ts">
import { readNews, type NewsRecord } from "@soar/core/api/news";
import type { ApiResult } from "@soar/shared";
import { nextTick, reactive } from "vue";

const dialog = reactive<{
  dialogFormVisible: boolean;
  title: string;
}>({
  dialogFormVisible: false,
  title: "新闻阅读",
});

const newsModel = reactive<NewsRecord>({
  cover: "",
  title: "",
  description: "",
  content: "",
  viewCnt: "",
  author: "",
  createdAt: "",
  updatedAt: "",
});

function show(data?: NewsRecord) {
  if (!data?.id) {
    return;
  }
  readNews(data.id).then((ret: ApiResult<NewsRecord>) => {
    if (ret.code === 0) {
      Object.assign(newsModel, ret.data);
    }
    dialog.dialogFormVisible = true;
  });
}

function reset(): void {
  Object.assign(newsModel, {
    cover: "",
    title: "",
    description: "",
    content: "",
    viewCnt: "",
    author: "",
    createdAt: "",
    updatedAt: "",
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
.news-container {
  height: calc(100vh - 110px);
  padding: 10px 20px;
  overflow: auto;

  .news-head {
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
