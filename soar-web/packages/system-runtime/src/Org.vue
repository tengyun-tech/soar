<template>
  <div class="tableRow">
    <el-row class="select-list" v-permission="'system:org:list'">
      <el-form
        :inline="true"
        ref="selectForm"
        :model="selectFormModel"
        :label-position="'right'"
        label-width="80px"
        class="query-form"
        @submit.prevent
      >
        <el-form-item label="机构名称" prop="orgName">
          <el-input
            v-model="selectFormModel.orgName"
            placeholder="请输入机构编码或机构名称"
            style="width: 200px"
            clearable
            @keyup.enter="onSearch"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="selectFormModel.status" placeholder="请选择启用/禁用" clearable style="width: 80px">
            <el-option
              v-for="option in optionData"
              :key="option.value"
              :label="option.label"
              :value="option.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" plain round @click="onSearch">搜索</el-button>
          <el-button type="warning" :icon="Refresh" plain round @click="onRefreshSelectForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-row>
    <Toolbar>
      <el-button type="primary" :icon="Plus" plain @click="handleAdd" v-permission="'system:org:add'" size="small">
        新增
      </el-button>
      <el-button
        type="info"
        :icon="Edit"
        :disabled="pageData.isBatchEditDisabled"
        plain
        size="small"
        @click="handleBatchEdit"
        v-permission="'system:org:edit'"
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
        v-permission="'system:org:remove'"
      >
        删除
      </el-button>
    </Toolbar>
    <data-table
      ref="dataTable"
      :options="options"
      :operates="operates"
      :api="getOrgList"
      :columns="columns"
      :query="selectFormModel"
      @handleSelectionChange="handleSelectionChange"
    />
    <system-org-edit ref="editDlg" @refresh="onSearch" />
  </div>
</template>

<script setup lang="ts">
import Toolbar from "@soar/component/Toolbar.vue";
import DataTable from "@soar/component/dataTable/DataTable.vue";
import type { DataTableColumnType, DataTableOptionsType } from "@soar/component/dataTable/DataTableType";
import toast from "@soar/core/common/toast";
import { resetForm } from "@soar/core/common/utils";
import { getOrgList, removeOrg, type OrgQueryParams, type OrgRecord } from "@soar/core/api/org";
import type { ApiResult } from "@soar/shared";
import { Delete, Edit, Plus, Refresh, Search } from "@element-plus/icons-vue";
import type { FormInstance } from "element-plus";
import { reactive, ref } from "vue";
import SystemOrgEdit from "./OrgEdit.vue";

type RefreshableTableRef = {
  refresh: () => void;
};

type OrgEditDialogRef = {
  show: (title: string, isEdit: boolean, data?: OrgRecord) => void;
};

const dataTable = ref<RefreshableTableRef | null>(null);
const selectForm = ref<FormInstance | null>(null);
const editDlg = ref<OrgEditDialogRef | null>(null);

const selectFormModel = reactive<OrgQueryParams>({
  orgCode: "",
  orgName: "",
  parentId: "",
  level: "",
  status: "",
});

const columns: DataTableColumnType[] = [
  { label: "机构编码", prop: "orgCode" },
  { label: "机构名称", prop: "orgName" },
  { label: "上级机构", prop: "parentName" },
  { label: "层级", prop: "level" },
  { label: "状态", prop: "status", dictType: "onOff" },
];

const optionData = [
  { value: 0, label: "禁用" },
  { value: 1, label: "启用" },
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
      permission: "system:org:edit",
      method: (index: number, row: OrgRecord) => {
        handleEdit(index, row);
      },
    },
    {
      label: "删除",
      type: "danger",
      icon: Delete,
      plain: true,
      disabled: () => false,
      permission: "system:org:remove",
      method: (index: number, row: OrgRecord) => {
        handleDelete(index, row);
      },
    },
  ],
};

const pageData = reactive<{
  isBatchEditDisabled: boolean;
  isBatchRemoveDisabled: boolean;
  formData: OrgRecord[];
}>({
  isBatchEditDisabled: true,
  isBatchRemoveDisabled: true,
  formData: [],
});

function handleAdd() {
  editDlg.value?.show("新增系统机构", false);
}

function handleEdit(index: number, row: OrgRecord) {
  editDlg.value?.show("编辑系统机构", true, row);
}

function handleBatchEdit() {
  const currentOrg = pageData.formData[0];
  if (!currentOrg) {
    return;
  }
  editDlg.value?.show("编辑系统机构", true, currentOrg);
}

function handleDelete(index: number, row: OrgRecord) {
  toast.confirm("确定要删除该系统机构？", "警告", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning",
  }).then(() => {
    return removeOrg([Number(row.id)]);
  }).then((response: ApiResult<null>) => {
    dataTable.value?.refresh();
    toast.success(response.msg || "删除成功");
  }).catch((e) => {
    if (e !== "cancel") {
      console.log(e);
      toast.error("删除失败");
    }
  });
}

function handleBatchDelete() {
  toast.confirm("确定要删除选定系统机构？", "警告", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning",
  }).then(() => {
    const ids = pageData.formData.map((item) => Number(item.id));
    return removeOrg(ids);
  }).then((response: ApiResult<null>) => {
    dataTable.value?.refresh();
    toast.success(response.msg || "删除成功");
  }).catch((e) => {
    if (e !== "cancel") {
      console.log(e);
      toast.error("删除失败");
    }
  });
}

function handleSelectionChange(val: OrgRecord[]): void {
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
