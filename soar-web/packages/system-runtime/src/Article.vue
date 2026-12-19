<template>
  <div class="tableRow">
    <el-row class="select-list" v-permission="'system:article:list'">
      <el-form
        :inline="true"
        ref="selectForm"
        :model="selectFormModel"
        :label-position="'right'"
        label-width="80px"
        class="query-form"
        @submit.prevent
      >
        <el-form-item label="主题" prop="topicTitle">
          <el-input
            v-model="selectFormModel.topicTitle"
            placeholder="请输入主题文字"
            style="width: 200px"
            clearable
            @keyup.enter="onSearch"
          />
        </el-form-item>
        <el-form-item label="类型" prop="type">
          <el-select v-model="selectFormModel.type" placeholder="请选择类型" clearable>
            <el-option
              v-for="option in optionData"
              :key="option.value"
              :label="option.label"
              :value="option.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="内容" prop="title">
          <el-input
            v-model="selectFormModel.title"
            placeholder="请输入内容"
            style="width: 200px"
            clearable
            @keyup.enter="onSearch"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="onSearch">搜索</el-button>
          <el-button type="warning" :icon="Refresh" @click="onRefreshSelectForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-row>
    <Toolbar>
      <el-button type="primary" :icon="Plus" plain @click="handleAdd" v-permission="'system:article:add'" size="small">
        新增
      </el-button>
      <el-button
        type="info"
        :icon="Edit"
        :disabled="pageData.isBatchEditDisabled"
        plain
        size="small"
        @click="handleBatchEdit"
        v-permission="'system:article:edit'"
      >
        编辑
      </el-button>
      <el-button
        type="danger"
        :icon="Delete"
        :disabled="pageData.isBatchRemoveDisabled"
        plain
        size="small"
        @click="handleBatchDelete"
        v-permission="'system:article:remove'"
      >
        删除
      </el-button>
    </Toolbar>
    <tree-table
      :columns="columns"
      :data="data"
      :operates="operates"
      @handle-selection-change="handleSelectionChange"
    />
    <system-article-edit ref="editDlg" @refresh="onSearch"></system-article-edit>
  </div>
</template>

<script setup lang="ts">
import Toolbar from "@soar/component/Toolbar.vue";
import type { DataTableColumnType } from "@soar/component/dataTable/DataTableType";
import { resetForm } from "@soar/core/common/utils";
import toast from "@soar/core/common/toast";
import { getArticleTree, removeArticle, type ArticleQueryParams, type ArticleRecord } from "@soar/system-api/system/article";
import type { ApiResult } from "@soar/shared";
import { Delete, Edit, Plus, Refresh, Search } from "@element-plus/icons-vue";
import type { FormInstance } from "element-plus";
import { onMounted, reactive, ref } from "vue";
import SystemArticleEdit from "./ArticleEdit.vue";

type ArticleEditDialogRef = {
  show: (title: string, isEdit: boolean, data?: ArticleRecord) => void;
};

const selectForm = ref<FormInstance>();
const editDlg = ref<ArticleEditDialogRef | null>(null);
const data = reactive<ArticleRecord[]>([]);

const selectFormModel = reactive<ArticleQueryParams>({
  topic: "",
  topicTitle: "",
  type: undefined,
  title: "",
});

const columns: DataTableColumnType[] = [
  { label: "主题", prop: "topicTitle", align: "center", width: "150px" },
  {
    label: "类型",
    prop: "type",
    align: "center",
    width: "100px",
    formatter(item: { type?: "1" | "2" | string }) {
      const options = { "1": "目录", "2": "文章" };
      const articleType = item.type;
      if (!articleType) {
        return "";
      }
      return options[articleType as keyof typeof options] || articleType;
    },
  },
  { label: "标题", prop: "title" },
];

const optionData = [
  { value: "1", label: "目录" },
  { value: "2", label: "文章" },
];

const operates = {
  title: "操作",
  width: "auto",
  fixed: "right",
  list: [
    {
      label: "编辑",
      type: "warning",
      icon: Edit,
      plain: true,
      disabled: () => false,
      permission: "system:article:edit",
      method: (index: number, row: ArticleRecord) => {
        handleEdit(index, row);
      },
    },
    {
      label: "删除",
      type: "danger",
      icon: Delete,
      plain: true,
      disabled: () => false,
      permission: "system:article:remove",
      method: (index: number, row: ArticleRecord) => {
        handleDelete(index, row);
      },
    },
  ],
};

const pageData = reactive<{
  isBatchEditDisabled: boolean;
  isBatchRemoveDisabled: boolean;
  formData: ArticleRecord[];
}>({
  isBatchEditDisabled: true,
  isBatchRemoveDisabled: true,
  formData: [],
});

function handleAdd() {
  editDlg.value?.show("新增文章发布", false);
}

function handleEdit(index: number, row: ArticleRecord) {
  editDlg.value?.show("编辑文章发布", true, row);
}

function handleBatchEdit() {
  const currentArticle = pageData.formData[0];
  if (!currentArticle) {
    return;
  }
  editDlg.value?.show("编辑文章发布", true, currentArticle);
}

function handleDelete(index: number, row: ArticleRecord) {
  toast
    .confirm("确定要删除该文章发布？", "警告", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    })
    .then(() => {
      return removeArticle(row.id ? [row.id] : []);
    })
    .then((response: ApiResult<null>) => {
      onSearch();
      toast.success(response.msg || "删除成功");
    })
    .catch((e) => {
      if (e != "cancel") {
        console.error(e);
        if (!e.done) {
          toast.error("删除失败");
        }
      }
    });
}

function handleBatchDelete() {
  toast
    .confirm("确定要删除选定文章发布？", "警告", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    })
    .then(() => {
      const ids = pageData.formData.map((item: ArticleRecord) => item.id).filter((id): id is number => typeof id === "number");
      return removeArticle(ids);
    })
    .then((response: ApiResult<null>) => {
      onSearch();
      toast.success(response.msg || "删除成功");
    })
    .catch((e) => {
      if (e != "cancel") {
        console.error(e);
        if (!e.done) {
          toast.error("删除失败");
        }
      }
    });
}

function handleSelectionChange(val: ArticleRecord[]): void {
  if (val) {
    pageData.isBatchRemoveDisabled = val.length <= 0;
    pageData.isBatchEditDisabled = val.length !== 1;
  }
  pageData.formData = val;
}

function onSearch(): void {
  loadData();
}

function loadData(): void {
  getArticleTree(selectFormModel)
    .then((response: ApiResult<ArticleRecord[]>) => {
      data.length = 0;
      Object.assign(data, response.data);
    })
    .catch((e) => {
      console.error(e);
    });
}

function onRefreshSelectForm(): void {
  resetForm(selectForm);
  onSearch();
}

onMounted(() => {
  loadData();
});
</script>

<style scoped lang="scss"></style>
