<template>
  <div class="tableRow">
    <el-row class="select-list" v-permission="'system:access:list'">
      <el-form
        :inline="true"
        ref="selectForm"
        :model="selectFormModel"
        :label-position="'right'"
        label-width="80px"
        class="query-form"
        @submit.prevent
      >
        <el-form-item label="用户" prop="userId">
          <el-input
            v-model="selectFormModel.userId"
            placeholder="请输入用户"
            style="width: 200px"
            clearable
            @keyup.enter="onSearch"
          />
        </el-form-item>
        <el-form-item label="菜单ID" prop="menu">
          <el-input
            v-model="selectFormModel.menuId"
            placeholder="请输入菜单ID"
            style="width: 200px"
            clearable
            @keyup.enter="onSearch"
          />
        </el-form-item>
        <el-form-item label="访问次数" prop="quantity">
          <el-input
            v-model="selectFormModel.quantity"
            placeholder="请输入访问次数"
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
        type="info"
        :icon="Edit"
        :disabled="pageData.isBatchEditDisabled"
        plain
        size="small"
        @click="handleBatchEdit"
        v-permission="'system:access:edit'"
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
        v-permission="'system:access:remove'"
      >
        删除
      </el-button>
    </Toolbar>
    <data-table
      ref="dataTable"
      :options="options"
      :operates="operates"
      :api="getMenuAccessList"
      :columns="columns"
      :query="selectFormModel"
      @handleSelectionChange="handleSelectionChange"
    />
    <system-menu-access-edit ref="editDlg" @refresh="onSearch" />
  </div>
</template>

<script setup lang="ts">
import Toolbar from "@soar/component/Toolbar.vue";
import DataTable from "@soar/component/dataTable/DataTable.vue";
import type { DataTableColumnType, DataTableOptionsType } from "@soar/component/dataTable/DataTableType";
import { getMenuAccessList, removeMenuAccess, type MenuAccessQueryParams, type MenuAccessRecord } from "@soar/core/api/access";
import toast from "@soar/core/common/toast";
import { resetForm } from "@soar/core/common/utils";
import type { ApiResult } from "@soar/shared";
import { Delete, Edit, Refresh, Search } from "@element-plus/icons-vue";
import type { FormInstance } from "element-plus";
import { reactive, ref } from "vue";
import SystemMenuAccessEdit from "./MenuAccessEdit.vue";

type RefreshableTableRef = {
  refresh: () => void;
};

type MenuAccessEditDialogRef = {
  show: (title: string, isEdit: boolean, data?: MenuAccessRecord) => void;
};

type RequestError = {
  done?: boolean;
};

const dataTable = ref<RefreshableTableRef | null>(null);
const selectForm = ref<FormInstance | null>(null);
const editDlg = ref<MenuAccessEditDialogRef | null>(null);

const selectFormModel = reactive<MenuAccessQueryParams>({
  userId: null,
  menuId: null,
  quantity: "",
});

const columns: DataTableColumnType[] = [
  { label: "序号", type: "index", align: "center" },
  { label: "用户", prop: "uname" },
  { label: "菜单", prop: "menuName" },
  { label: "访问次数", prop: "quantity", align: "center" },
  { label: "更新时间", prop: "updatedAt", align: "center" },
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
      permission: "system:access:edit",
      method: (index: number, row: MenuAccessRecord) => {
        handleEdit(index, row);
      },
    },
    {
      label: "删除",
      type: "danger",
      icon: Delete,
      plain: true,
      disabled: () => false,
      permission: "system:access:remove",
      method: (index: number, row: MenuAccessRecord) => {
        handleDelete(index, row);
      },
    },
  ],
};

const pageData = reactive<{
  isBatchEditDisabled: boolean;
  isBatchRemoveDisabled: boolean;
  formData: MenuAccessRecord[];
}>({
  isBatchEditDisabled: true,
  isBatchRemoveDisabled: true,
  formData: [],
});

function handleEdit(index: number, row: MenuAccessRecord) {
  editDlg.value?.show("编辑菜单访问", true, row);
}

function handleBatchEdit(): void {
  const currentAccess = pageData.formData[0];
  if (!currentAccess) {
    return;
  }
  editDlg.value?.show("编辑菜单访问", true, currentAccess);
}

function handleDelete(index: number, row: MenuAccessRecord) {
  toast.confirm("确定要删除该菜单访问？", "警告", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning",
  }).then(() => {
    return removeMenuAccess([Number(row.id)]);
  }).then((response: ApiResult<null>) => {
    dataTable.value?.refresh();
    toast.success(response.msg);
  }).catch((e: RequestError | "cancel") => {
    if (e !== "cancel") {
      console.log(e);
      if (!e.done) {
        toast.error("删除失败");
      }
    }
  });
}

function handleBatchDelete() {
  toast.confirm("确定要删除选定菜单访问？", "警告", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning",
  }).then(() => {
    const ids = pageData.formData.map((item) => Number(item.id));
    return removeMenuAccess(ids);
  }).then((response: ApiResult<null>) => {
    dataTable.value?.refresh();
    toast.success(response.msg);
  }).catch((e: RequestError | "cancel") => {
    if (e !== "cancel") {
      console.log(e);
      if (!e.done) {
        toast.error("删除失败");
      }
    }
  });
}

function handleSelectionChange(val: MenuAccessRecord[]): void {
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
