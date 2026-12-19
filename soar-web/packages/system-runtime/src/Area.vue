<template>
  <div class="tableRow">
    <el-row class="select-list" v-permission="'system:area:list'">
      <el-form
        :inline="true"
        ref="selectForm"
        :model="selectFormModel"
        :label-position="'right'"
        label-width="80px"
        class="query-form"
        @submit.prevent
      >
        <el-form-item label="地区编码" prop="code">
          <el-input
            v-model="selectFormModel.code"
            placeholder="请输入地区编码"
            style="width: 200px"
            clearable
            @keyup.enter="onSearch"
          />
        </el-form-item>
        <el-form-item label="地区名称" prop="name">
          <el-input
            v-model="selectFormModel.name"
            placeholder="请输入地区名称"
            style="width: 200px"
            clearable
            @keyup.enter="onSearch"
          />
        </el-form-item>
        <el-form-item label="地区等级 分省市区" prop="level">
          <el-input
            v-model="selectFormModel.level"
            placeholder="请输入地区等级 分省市区"
            style="width: 200px"
            clearable
            @keyup.enter="onSearch"
          />
        </el-form-item>
        <el-form-item label="父id" prop="parentId">
          <el-input
            v-model="selectFormModel.parentId"
            placeholder="请输入父id"
            style="width: 200px"
            clearable
            @keyup.enter="onSearch"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" plain round @click="onSearch">搜索</el-button>
          <el-button type="warning" :icon="Refresh" plain round @click="onRefreshSelectForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-row>
    <Toolbar>
      <el-button type="primary" :icon="Plus" plain @click="handleAdd" v-permission="'system:area:add'" size="small">
        新增
      </el-button>
      <el-button
        type="info"
        :icon="Edit"
        :disabled="pageData.isBatchEditDisabled"
        plain
        size="small"
        @click="handleBatchEdit"
        v-permission="'system:area:edit'"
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
        v-permission="'system:area:remove'"
      >
        删除
      </el-button>
    </Toolbar>
    <data-table
      ref="dataTable"
      :options="options"
      :operates="operates"
      :api="getAreaList"
      :columns="columns"
      :query="selectFormModel"
      @handleSelectionChange="handleSelectionChange"
    />
    <system-area-edit ref="editDlg" @refresh="onSearch"></system-area-edit>
  </div>
</template>

<script setup lang="ts">
import Toolbar from "@soar/component/Toolbar.vue";
import DataTable from "@soar/component/dataTable/DataTable.vue";
import type { DataTableColumnType, DataTableOptionsType } from "@soar/component/dataTable/DataTableType";
import { resetForm } from "@soar/core/common/utils";
import toast from "@soar/core/common/toast";
import { getAreaList, removeArea } from "@soar/system-api/system/area";
import type { ApiResult } from "@soar/shared";
import { Delete, Edit, Plus, Refresh, Search } from "@element-plus/icons-vue";
import type { FormInstance } from "element-plus";
import { reactive, ref } from "vue";
import type { AreaQueryParams, AreaRecord } from "@soar/system-api/system/area";
import SystemAreaEdit from "./AreaEdit.vue";

type RefreshableTableRef = {
  refresh: () => void;
};

type AreaEditDialogRef = {
  show: (title: string, isEdit: boolean, data?: AreaRecord) => void;
};

type RequestError = {
  done?: boolean;
};

const dataTable = ref<RefreshableTableRef | null>(null);
const selectForm = ref<FormInstance | null>(null);
const editDlg = ref<AreaEditDialogRef | null>(null);

const selectFormModel = reactive<AreaQueryParams>({
  code: "",
  name: "",
  level: "",
  ancestors: "",
  ancestorsName: "",
  parentId: "",
});

const columns: DataTableColumnType[] = [
  { label: "地区编码", prop: "code" },
  { label: "地区名称", prop: "name" },
  { label: "地区等级 分省市区", prop: "level" },
  { label: "祖籍ID列表", prop: "ancestors" },
  { label: "祖籍名列表", prop: "ancestorsName" },
  { label: "父id", prop: "parentId" },
];

const options: DataTableOptionsType = {
  stripe: true,
  loading: false,
  highlightCurrentRow: true,
  multipleSelect: true,
  defaultSort: {
    prop: "id",
    order: "ascending",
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
      permission: "system:area:edit",
      method: (index: number, row: AreaRecord) => {
        handleEdit(index, row);
      },
    },
    {
      label: "删除",
      type: "danger",
      icon: Delete,
      plain: true,
      disabled: () => false,
      permission: "system:area:remove",
      method: (index: number, row: AreaRecord) => {
        handleDelete(index, row);
      },
    },
  ],
};

const pageData = reactive<{
  isBatchEditDisabled: boolean;
  isBatchRemoveDisabled: boolean;
  formData: AreaRecord[];
}>({
  isBatchEditDisabled: true,
  isBatchRemoveDisabled: true,
  formData: [],
});

function handleAdd() {
  editDlg.value?.show("新增地区", false);
}

function handleEdit(index: number, row: AreaRecord) {
  editDlg.value?.show("编辑地区", true, row);
}

function handleBatchEdit(): void {
  const currentArea = pageData.formData[0];
  if (!currentArea) {
    return;
  }
  editDlg.value?.show("编辑地区", true, currentArea);
}

function handleDelete(index: number, row: AreaRecord) {
  toast
    .confirm("确定要删除该地区？", "警告", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    })
    .then(() => {
      return removeArea([Number(row.id)]);
    })
    .then((response: ApiResult<null>) => {
      dataTable.value?.refresh();
      toast.success(response.msg || "删除成功");
    })
    .catch((e: RequestError | "cancel") => {
      if (e != "cancel") {
        console.log(e);
        if (!e.done) {
          toast.error("删除失败");
        }
      }
    });
}

function handleBatchDelete() {
  toast
    .confirm("确定要删除选定地区？", "警告", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    })
    .then(() => {
      const ids = pageData.formData.map((item: AreaRecord) => Number(item.id));
      return removeArea(ids);
    })
    .then((response: ApiResult<null>) => {
      dataTable.value?.refresh();
      toast.success(response.msg || "删除成功");
    })
    .catch((e: RequestError | "cancel") => {
      if (e != "cancel") {
        console.log(e);
        if (!e.done) {
          toast.error("删除失败");
        }
      }
    });
}

function handleSelectionChange(val: AreaRecord[]): void {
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
