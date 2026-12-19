<template>
  <el-dialog
    :title="dialog.title"
    v-model="dialog.dialogFormVisible"
    @close="onClose"
    align-center
    destroy-on-close
    width="800px"
  >
    <el-form :model="articleModel" ref="articleForm" label-width="100px" :rules="articleFormRules">
      <el-form-item label="主题" prop="topicTitle">
        <el-select v-model="articleModel.topicTitle" filterable allow-create placeholder="请选择主题">
          <el-option
            v-for="option in topicData"
            :key="option.value"
            :label="option.label"
            :value="option.label"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="上级目录" prop="pid">
        <el-tree-select
          v-model="articleModel.pid"
          placeholder="请选择上级目录"
          :data="dialog.treeData"
          :filter-node-method="filterMethod"
          check-strictly
          filterable
          ref="treeSelect"
        />
      </el-form-item>
      <el-form-item label="类型" prop="type">
        <el-select v-model="articleModel.type" placeholder="请选择类型">
          <el-option
            v-for="option in optionData"
            :key="option.value"
            :label="option.label"
            :value="parseInt(option.value)"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="标题" prop="title">
        <el-input v-model="articleModel.title" placeholder="请输入标题" />
      </el-form-item>
      <el-form-item label="内容" prop="content" v-if="articleModel.type == 2">
        <QuillEditor
          ref="myEditor"
          v-model="articleModel.content"
          style="width: 100%; height: 300px"
          :options="editorOption"
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button type="primary" @click="submitForm" :disabled="!dialog.canSave">确 定</el-button>
        <el-button @click="dialog.dialogFormVisible = false">取 消</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import QuillEditor from "@soar/component/editor/Editor.vue";
import toast from "@soar/core/common/toast";
import {
  addArticle,
  byidArticle,
  getCatalog,
  getTopics,
  updateArticle,
  type ArticleRecord,
  type ArticleTopicOption,
} from "@soar/system-api/system/article";
import type { ApiResult } from "@soar/shared";
import type { FormInstance, FormRules } from "element-plus";
import { nextTick, reactive, ref } from "vue";

const emit = defineEmits(["refresh"]);

type ArticleTreeNode = {
  value: number;
  label: string;
  topicTitle?: string;
  children?: ArticleTreeNode[];
};

const dialog = reactive<{
  dialogFormVisible: boolean;
  title: string;
  isEdit: boolean;
  treeData: ArticleTreeNode[];
  canSave: boolean;
}>({
  dialogFormVisible: false,
  title: "对话框",
  isEdit: false,
  treeData: [],
  canSave: false,
});

const editorOption = {
  placeholder: "请输入内容",
};

const articleForm = ref<FormInstance | null>(null);
const articleModel = reactive<
  ArticleRecord & {
    topic: string;
    topicTitle: string;
    type: string | number;
    title: string;
    content: string;
  }
>({
  id: 0,
  pid: 0,
  topic: "",
  topicTitle: "",
  type: "",
  title: "",
  content: "",
});
const articleFormRules: FormRules<typeof articleModel> = {};
const optionData = [
  { value: "1", label: "目录" },
  { value: "2", label: "文章" },
];
const topicData = ref<ArticleTopicOption[]>([]);

function show(title: string, isEdit: boolean, data?: ArticleRecord) {
  dialog.title = title;
  dialog.isEdit = isEdit;
  reset();
  if (!isEdit) {
    dialog.canSave = true;
  }
  if (data) {
    byidArticle(data.id || 0)
      .then((ret: ApiResult<ArticleRecord>) => {
        if (ret.data) {
          Object.assign(articleModel, ret.data);
          dialog.canSave = true;
        } else {
          toast.error("加载数据失败, " + ret.msg);
        }
      })
      .catch((e: unknown & { done?: boolean; message?: string }) => {
        console.error(e);
        if (!e.done) {
          toast.error("加载数据失败, " + e.message);
        }
      });
  }
  getCatalog()
    .then((response: ApiResult<ArticleRecord[]>) => {
      if (response.data) {
        dialog.treeData = buildTree(response.data);
      }
      dialog.dialogFormVisible = true;
    })
    .catch((e) => {
      console.error(e);
    });
  getTopics().then((response: ApiResult<ArticleTopicOption[]>) => {
    if (response.data) {
      topicData.value = response.data;
    }
  });
}

function buildTree(nodes: ArticleRecord[]): ArticleTreeNode[] {
  const buildNode = function (items: ArticleRecord[]): ArticleTreeNode[] {
    return items.map((node) => ({
      value: Number(node.id || 0),
      label: node.title || "",
      topicTitle: node.topicTitle,
      children: node.children && node.children.length > 0 ? buildNode(node.children) : undefined,
    }));
  };
  return [{ value: 0, label: "根目录", children: buildNode(nodes) }];
}

function submitForm(): void {
  if (articleModel.id && articleModel.id == articleModel.pid) {
    toast.error("上级目录不能是自己");
    return;
  }
  articleForm.value?.validate((valid: boolean) => {
    if (!valid) {
      return;
    }
    if (dialog.isEdit) {
      updateArticle(articleModel)
        .then((response: ApiResult<null>) => {
          emit("refresh", articleModel);
          reset();
          dialog.dialogFormVisible = false;
          toast.success(response.msg || "保存成功");
        })
        .catch((e) => {
          console.error(e);
          if (!e.done) {
            toast.error("加载数据失败");
          }
        });
      return;
    }
    addArticle(articleModel)
      .then((response: ApiResult<null>) => {
        emit("refresh", articleModel);
        reset();
        dialog.dialogFormVisible = false;
        toast.success(response.msg || "新增成功");
      })
      .catch((e) => {
        console.error(e);
        if (!e.done) {
          toast.error("加载数据失败");
        }
      });
  });
}

function reset(): void {
  dialog.canSave = false;
  Object.assign(articleModel, {
    pid: 0,
    topic: "",
    topicTitle: "",
    type: "",
    title: "",
    content: "",
  });
}

function onClose() {
  nextTick(() => {
    reset();
  });
}

function filterMethod(txt: string, data: { label: string; topicTitle?: string }) {
  if (articleModel.topicTitle && data.topicTitle != articleModel.topicTitle) {
    return false;
  }
  if (!txt || data.label.indexOf(txt) > -1) {
    return true;
  }
  return false;
}

defineExpose({ show });
</script>

<style scoped></style>
