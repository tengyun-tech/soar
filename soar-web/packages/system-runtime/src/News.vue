<template>
  <div class="tableRow">
    <el-row class="select-list" v-permission="'system:news:list'">
      <el-form
        :inline="true"
        ref="selectForm"
        :model="selectFormModel"
        :label-position="'right'"
        label-width="80px"
        @submit.prevent
      >
        <el-form-item label="标题" prop="title">
          <el-input
            v-model="selectFormModel.title"
            placeholder="请输入标题"
            style="width: 200px"
            clearable
            @keyup.enter="onSearch"
          />
        </el-form-item>
        <el-form-item label="内容简介" prop="description">
          <el-input
            v-model="selectFormModel.description"
            placeholder="请输入内容简介"
            style="width: 200px"
            clearable
            @keyup.enter="onSearch"
          />
        </el-form-item>
        <el-form-item label="作者" prop="author">
          <el-input
            v-model="selectFormModel.author"
            placeholder="请输入作者"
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
      <el-button
        type="primary"
        :icon="Plus"
        plain
        @click="handleAdd"
        v-permission="'system:news:add'"
        size="small"
      >
        新增
      </el-button>
      <el-button
        type="info"
        :icon="Edit"
        :disabled="pageData.isBatchEditDisabled"
        plain
        size="small"
        @click="handleBatchEdit"
        v-permission="'system:news:edit'"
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
        v-permission="'system:news:remove'"
      >
        删除
      </el-button>
    </Toolbar>
    <data-table
      ref="dataTable"
      :options="options"
      :operates="operates"
      :api="getNewsList"
      :columns="columns"
      :query="selectFormModel"
      @handleSelectionChange="handleSelectionChange"
    />
    <system-news-edit ref="editDlg" @refresh="onSearch"></system-news-edit>
    <system-news-view ref="newsView" />
  </div>
</template>

<script setup lang="ts">
import Toolbar from "@soar/component/Toolbar.vue";
import DataTable from "@soar/component/dataTable/DataTable.vue";
import type { DataTableColumnType, DataTableOptionsType } from "@soar/component/dataTable/DataTableType";
import { getFileViewUrl } from "@soar/core/api/file";
import { getNewsList, removeNews, type NewsQueryParams, type NewsRecord } from "@soar/core/api/news";
import toast from "@soar/core/common/toast";
import { resetForm } from "@soar/core/common/utils";
import type { ApiResult } from "@soar/shared";
import { Delete, Edit, Plus, Refresh, Search } from "@element-plus/icons-vue";
import type { FormInstance } from "element-plus";
import { reactive, ref } from "vue";
import SystemNewsEdit from "./NewsEdit.vue";
import SystemNewsView from "./NewsView.vue";

type RefreshableTableRef = {
  refresh: () => void;
};

type NewsEditDialogRef = {
  show: (title: string, isEdit: boolean, data?: NewsRecord) => void;
};

type NewsViewDialogRef = {
  show: (data?: NewsRecord) => void;
};

type RequestError = {
  done?: boolean;
};

const dataTable = ref<RefreshableTableRef | null>(null);
const selectForm = ref<FormInstance | null>(null);
const editDlg = ref<NewsEditDialogRef | null>(null);
const newsView = ref<NewsViewDialogRef | null>(null);

const selectFormModel = reactive<NewsQueryParams>({
  title: "",
  description: "",
  author: "",
});

const columns: DataTableColumnType[] = [
  { label: "ID", prop: "id", width: 40 },
  {
    label: "封面",
    prop: "cover",
    width: 60,
    formatter: (item: NewsRecord) => {
      if (item.cover) {
        const url = getFileViewUrl(item.cover);
        return `<img src='${url}' width='32px' height='32px' alt=""/>`;
      }
      return "";
    },
  },
  { label: "标题", prop: "title" },
  { label: "内容简介", prop: "description" },
  {
    label: "阅读量",
    prop: "viewCnt",
    sortable: "custom",
    align: "center",
    formatter: (item: NewsRecord) => {
      return String(item.viewCnt || 0);
    },
  },
  { label: "作者", prop: "author" },
  {
    label: "更新时间",
    prop: "updatedAt",
    width: 160,
    formatter: (item: NewsRecord) => {
      return item.updatedAt || item.createdAt || "";
    },
  },
  {
    label: "更新人",
    prop: "updateByName",
    width: 100,
    formatter: (item: NewsRecord) => {
      return item.updateByName || item.createByName || "";
    },
  },
];

const options: DataTableOptionsType = {
  stripe: true,
  loading: false,
  highlightCurrentRow: true,
  multipleSelect: true,
  defaultSort: {
    prop: "id",
    order: "desc",
  },
};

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
      permission: "system:news:edit",
      method: (index: number, row: NewsRecord) => {
        handleEdit(index, row);
      },
    },
    {
      label: "删除",
      type: "danger",
      icon: Delete,
      plain: true,
      disabled: () => false,
      permission: "system:news:remove",
      method: (index: number, row: NewsRecord) => {
        handleDelete(index, row);
      },
    },
    {
      label: "详情",
      type: "success",
      icon: Search,
      plain: true,
      disabled: () => false,
      permission: "system:news:list",
      method: (index: number, row: NewsRecord) => {
        viewNews(row);
      },
    },
  ],
};

const pageData = reactive<{
  isBatchEditDisabled: boolean;
  isBatchRemoveDisabled: boolean;
  formData: NewsRecord[];
}>({
  isBatchEditDisabled: true,
  isBatchRemoveDisabled: true,
  formData: [],
});

function viewNews(item: NewsRecord) {
  newsView.value?.show(item);
}

function handleAdd() {
  editDlg.value?.show("新增系统新闻", false);
}

function handleEdit(index: number, row: NewsRecord) {
  editDlg.value?.show("编辑系统新闻", true, row);
}

function handleBatchEdit(): void {
  const currentNews = pageData.formData[0];
  if (!currentNews) {
    return;
  }
  editDlg.value?.show("编辑系统新闻", true, currentNews);
}

function handleDelete(index: number, row: NewsRecord) {
  toast
    .confirm("确定要删除该系统新闻？", "警告", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    })
    .then(() => {
      return removeNews({ ids: [row.id || 0] });
    })
    .then((response: ApiResult<null>) => {
      dataTable.value?.refresh();
      toast.success(response.msg);
    })
    .catch((e: RequestError | "cancel") => {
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
    .confirm("确定要删除选定系统新闻？", "警告", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    })
    .then(() => {
      const ids = pageData.formData.map((item: NewsRecord) => item.id || 0);
      return removeNews({ ids });
    })
    .then((response: ApiResult<null>) => {
      dataTable.value?.refresh();
      toast.success(response.msg);
    })
    .catch((e: RequestError | "cancel") => {
      if (e != "cancel") {
        console.error(e);
        if (!e.done) {
          toast.error("删除失败");
        }
      }
    });
}

function handleSelectionChange(val: NewsRecord[]): void {
  if (val) {
    pageData.isBatchRemoveDisabled = val.length <= 0;
    pageData.isBatchEditDisabled = val.length !== 1;
  }
  pageData.formData = val;
}

function onSearch(): void {
  dataTable.value?.refresh();
}

function onRefreshSelectForm(): void {
  resetForm(selectForm);
  onSearch();
}
</script>

<style scoped lang="scss"></style>
