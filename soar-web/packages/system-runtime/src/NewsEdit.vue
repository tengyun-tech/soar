<template>
  <el-dialog
    :title="dialog.title"
    v-model="dialog.dialogFormVisible"
    @close="onClose"
    align-center
    destroy-on-close
    width="100%"
  >
    <template #header>
      <div class="el-dialog-header">
        <el-icon>
          <Edit />
        </el-icon>
        {{ dialog.title }}
      </div>
    </template>
    <el-container style="height: 75vh; overflow: auto">
      <el-form :model="newsModel" ref="newsForm" label-width="100px" :rules="newsFormRules">
        <el-form-item label="封面" prop="cover">
          <UploadAvatar v-model="newsModel.cover" />
        </el-form-item>
        <el-form-item label="标题" prop="title">
          <el-input v-model="newsModel.title" placeholder="标题" />
        </el-form-item>
        <el-form-item label="内容简介" prop="description">
          <el-input v-model="newsModel.description" placeholder="内容简介" />
        </el-form-item>
        <el-form-item label="作者" prop="author">
          <el-input v-model="newsModel.author" placeholder="作者" />
        </el-form-item>
        <el-form-item label="内容">
          <QuillEditor ref="myEditor" v-model="newsModel.content" style="width: 100%; height: 40vh" />
        </el-form-item>
      </el-form>
    </el-container>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="dialog.dialogFormVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitForm">确 定</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import QuillEditor from "@soar/component/editor/Editor.vue";
import UploadAvatar from "@soar/component/upload/UploadAvatar.vue";
import toast from "@soar/core/common/toast";
import { addNews, getNewsById, updateNews, type NewsRecord } from "@soar/core/api/news";
import type { ApiResult } from "@soar/shared";
import { Edit } from "@element-plus/icons-vue";
import type { FormInstance, FormRules } from "element-plus";
import { nextTick, reactive, ref } from "vue";

const emit = defineEmits(["refresh"]);

type RequestError = {
  done?: boolean;
};

const dialog = reactive<{
  dialogFormVisible: boolean;
  title: string;
  isEdit: boolean;
}>({
  dialogFormVisible: false,
  title: "对话框",
  isEdit: false,
});

const newsForm = ref<FormInstance | null>(null);

type NewsFormModel = {
  id?: number;
  cover: string;
  title: string;
  description: string;
  content: string;
  viewCnt: string;
  author: string;
};

const newsModel = reactive<NewsFormModel>({
  cover: "",
  title: "",
  description: "",
  content: "",
  viewCnt: "",
  author: "",
});

const newsFormRules: FormRules<NewsFormModel> = {};

function show(title: string, isEdit: boolean, data?: NewsRecord) {
  dialog.title = title;
  dialog.isEdit = isEdit;
  if (isEdit && data?.id) {
    getNewsById(data.id).then((ret: ApiResult<NewsRecord>) => {
      if (ret.code === 0) {
        Object.assign(newsModel, ret.data);
      }
      dialog.dialogFormVisible = true;
    });
    return;
  }
  dialog.dialogFormVisible = true;
}

function submitForm(): void {
  newsForm.value?.validate((valid: boolean) => {
    if (!valid) {
      return;
    }
    if (dialog.isEdit) {
      updateNews(newsModel)
        .then((response: ApiResult<null>) => {
          emit("refresh", newsModel);
          reset();
          dialog.dialogFormVisible = false;
          toast.success(response.msg);
        })
        .catch((e: RequestError) => {
          console.error(e);
          if (!e.done) {
            toast.error("加载数据失败");
          }
        });
      return;
    }
    addNews(newsModel)
      .then((response: ApiResult<null>) => {
        emit("refresh", newsModel);
        reset();
        dialog.dialogFormVisible = false;
        toast.success(response.msg);
      })
      .catch((e: RequestError) => {
        console.error(e);
        if (!e.done) {
          toast.error("加载数据失败");
        }
      });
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
  });
}

function onClose() {
  nextTick(() => {
    reset();
  });
}

defineExpose({ show });
</script>

<style scoped></style>
