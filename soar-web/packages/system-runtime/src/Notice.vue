<template>
  <div class="tableRow">
    <el-row class="select-list" v-permission="'system:notice:list'">
      <el-form
        :inline="true"
        ref="selectForm"
        :model="selectFormModel"
        :label-position="'right'"
        label-width="80px"
        @submit.prevent
      >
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
        <el-form-item label="标题" prop="title">
          <el-input
            v-model="selectFormModel.title"
            placeholder="请输入标题"
            style="width: 200px"
            clearable
            @keyup.enter="onSearch"
          />
        </el-form-item>
        <el-form-item label="简介" prop="description">
          <el-input
            v-model="selectFormModel.description"
            placeholder="请输入简介"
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
        v-permission="'system:notice:add'"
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
        v-permission="'system:notice:edit'"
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
        v-permission="'system:notice:remove'"
      >
        删除
      </el-button>
    </Toolbar>
    <data-table
      ref="dataTable"
      :options="options"
      :operates="operates"
      :api="getNoticeList"
      :columns="columns"
      :query="selectFormModel"
      @handleSelectionChange="handleSelectionChange"
    />
    <system-notice-edit ref="editDlg" @refresh="onSearch"></system-notice-edit>
    <system-notice-view ref="noticeView" />
  </div>
</template>

<script setup lang="ts">
import Toolbar from "@soar/component/Toolbar.vue";
import DataTable from "@soar/component/dataTable/DataTable.vue";
import type { DataTableColumnType, DataTableOptionsType } from "@soar/component/dataTable/DataTableType";
import { getFileViewUrl } from "@soar/core/api/file";
import { getNoticeList, removeNotice, type NoticeQueryParams, type NoticeRecord } from "@soar/core/api/notice";
import toast from "@soar/core/common/toast";
import { resetForm } from "@soar/core/common/utils";
import type { ApiResult } from "@soar/shared";
import { Delete, Edit, Plus, Refresh, Search } from "@element-plus/icons-vue";
import type { FormInstance } from "element-plus";
import { reactive, ref } from "vue";
import SystemNoticeEdit from "./NoticeEdit.vue";
import SystemNoticeView from "./NoticeView.vue";

type RefreshableTableRef = {
  refresh: () => void;
};

type NoticeEditDialogRef = {
  show: (title: string, isEdit: boolean, data?: NoticeRecord) => void;
};

type NoticeViewDialogRef = {
  show: (data?: NoticeRecord) => void;
};

type RequestError = {
  done?: boolean;
};

const dataTable = ref<RefreshableTableRef | null>(null);
const selectForm = ref<FormInstance | null>(null);
const editDlg = ref<NoticeEditDialogRef | null>(null);
const noticeView = ref<NoticeViewDialogRef | null>(null);

const typeFilter = { "1": "公告", "2": "提醒", "3": "私信" };

const selectFormModel = reactive<NoticeQueryParams>({
  type: "",
  title: "",
  description: "",
});

const columns: DataTableColumnType[] = [
  { label: "ID", prop: "id", width: "60px" },
  {
    label: "封面",
    prop: "cover",
    width: "60px",
    show: true,
    formatter: (item: NoticeRecord) => {
      if (item.cover) {
        const url = getFileViewUrl(item.cover);
        return `<img src='${url}' width='32px' height='32px' alt=""/>`;
      }
      return "";
    },
  },
  {
    label: "类型",
    prop: "type",
    width: "80px",
    sortable: "custom",
    formatter: (item: NoticeRecord) => (item.type ? typeFilter[item.type as "1" | "2" | "3"] : ""),
  },
  { label: "标题", prop: "title" },
  { label: "简介", prop: "description", show: false, showOverflowTooltip: true },
  { label: "内容", prop: "content", show: false, showOverflowTooltip: true },
  { label: "附件数量", prop: "files", show: false },
  { label: "阅读量", prop: "readCnt", width: "80px", sortable: "custom" },
  {
    label: "更新时间",
    prop: "updatedAt",
    width: "160px",
    formatter: (item: NoticeRecord) => {
      return item.updatedAt || item.createdAt || "";
    },
  },
  {
    label: "更新人",
    prop: "updatedBy",
    width: "100px",
    show: true,
    formatter: (item: NoticeRecord) => {
      return item.updateByName || item.createByName || "";
    },
  },
];

const optionData: { value: string; label: string }[] = [
  { value: "1", label: "公告" },
  { value: "2", label: "提醒" },
  { value: "3", label: "私信" },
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
      permission: "system:notice:edit",
      method: (index: number, row: NoticeRecord) => {
        handleEdit(index, row);
      },
    },
    {
      label: "删除",
      type: "danger",
      icon: Delete,
      plain: true,
      disabled: () => false,
      permission: "system:notice:remove",
      method: (index: number, row: NoticeRecord) => {
        handleDelete(index, row);
      },
    },
    {
      label: "详情",
      type: "success",
      icon: Search,
      plain: true,
      disabled: () => false,
      permission: "system:notice:list",
      method: (index: number, row: NoticeRecord) => {
        viewNotice(row);
      },
    },
  ],
};

const pageData = reactive<{
  isBatchEditDisabled: boolean;
  isBatchRemoveDisabled: boolean;
  formData: NoticeRecord[];
}>({
  isBatchEditDisabled: true,
  isBatchRemoveDisabled: true,
  formData: [],
});

function viewNotice(item: NoticeRecord) {
  noticeView.value?.show(item);
}

function handleAdd() {
  editDlg.value?.show("新增通知公告", false);
}

function handleEdit(index: number, row: NoticeRecord) {
  editDlg.value?.show("编辑通知公告", true, row);
}

function handleBatchEdit(): void {
  const currentNotice = pageData.formData[0];
  if (!currentNotice) {
    return;
  }
  editDlg.value?.show("编辑通知公告", true, currentNotice);
}

function handleDelete(index: number, row: NoticeRecord) {
  toast
    .confirm("确定要删除该通知公告？", "警告", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    })
    .then(() => {
      return removeNotice({ ids: [row.id || 0] });
    })
    .then((response: ApiResult<null>) => {
      dataTable.value?.refresh();
      toast.success(response.msg);
    })
    .catch((e: RequestError | "cancel") => {
      if (e !== "cancel") {
        console.error(e);
        if (!e.done) {
          toast.error("删除失败");
        }
      }
    });
}

function handleBatchDelete() {
  toast
    .confirm("确定要删除选定通知公告？", "警告", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    })
    .then(() => {
      const ids = pageData.formData.map((item: NoticeRecord) => item.id || 0);
      return removeNotice({ ids });
    })
    .then((response: ApiResult<null>) => {
      dataTable.value?.refresh();
      toast.success(response.msg);
    })
    .catch((e: RequestError | "cancel") => {
      if (e !== "cancel") {
        console.error(e);
        if (!e.done) {
          toast.error("删除失败");
        }
      }
    });
}

function handleSelectionChange(val: NoticeRecord[]): void {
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
