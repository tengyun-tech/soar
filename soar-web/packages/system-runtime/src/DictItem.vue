<template>
  <div class="tableRow">
    <el-row class="select-list" v-permission="'system:dictitem:list'">
      <el-form
        :inline="true"
        ref="selectForm"
        :model="selectFormModel"
        :label-position="'right'"
        label-width="80px"
        class="query-form"
        @submit.prevent
      >
        <el-form-item label="名称" prop="itemName">
          <el-input
            v-model="selectFormModel.itemName"
            placeholder="请输入编码或名称"
            style="width: 200px"
            clearable
            @keyup.enter="onSearch"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="selectFormModel.status" placeholder="请选择状态" clearable>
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
      <el-button type="primary" :icon="Plus" plain @click="handleAdd" v-permission="'system:dictitem:add'" size="small">
        新增
      </el-button>
      <el-button
        type="info"
        :icon="Edit"
        :disabled="pageData.isBatchEditDisabled"
        plain
        size="small"
        @click="handleBatchEdit"
        v-permission="'system:dictitem:edit'"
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
        v-permission="'system:dictitem:remove'"
      >
        删除
      </el-button>
    </Toolbar>
    <data-table
      ref="dataTable"
      :options="options"
      :operates="operates"
      :api="getDictItemList"
      :columns="columns"
      :query="selectFormModel"
      @handleSelectionChange="handleSelectionChange"
    />
    <system-dict-item-edit ref="editDlg" @refresh="onSearch"></system-dict-item-edit>
  </div>
</template>

<script setup lang="ts">
import Toolbar from "@soar/component/Toolbar.vue";
import DataTable from "@soar/component/dataTable/DataTable.vue";
import type { DataTableColumnType, DataTableOptionsType } from "@soar/component/dataTable/DataTableType";
import useDict from "@soar/core/composables/useDict";
import toast from "@soar/core/common/toast";
import { resetForm } from "@soar/core/common/utils";
import { getDictItemList, removeDictItem, type DictItemListQuery, type DictItemRecord } from "@soar/system-api/system/dictItem";
import type { ApiResult } from "@soar/shared";
import { Delete, Edit, Plus, Refresh, Search } from "@element-plus/icons-vue";
import type { FormInstance } from "element-plus";
import { reactive, ref } from "vue";
import { useRoute } from "vue-router";
import SystemDictItemEdit from "./DictItemEdit.vue";

const route = useRoute();

type RefreshableTableRef = {
  refresh: () => void;
};

type DictItemEditDialogRef = {
  show: (title: string, isEdit: boolean, data?: Partial<DictItemRecord>) => void;
};

type RequestError = {
  done?: boolean;
};

function normalizeRouteParam(value: string | string[] | undefined): string | number {
  return Array.isArray(value) ? value[0] || 0 : value || 0;
}

const dataTable = ref<RefreshableTableRef | null>(null);
const selectForm = ref<FormInstance | null>(null);
const editDlg = ref<DictItemEditDialogRef | null>(null);
const dictId = normalizeRouteParam(route.params.id);

const selectFormModel = reactive<DictItemListQuery>({ dictId, itemCode: "", itemName: "", status: "" });

const columns: DataTableColumnType[] = [
  { label: "编码", prop: "itemCode" },
  { label: "名称", prop: "itemName" },
  { label: "上级", prop: "parentName" },
  { label: "排序", prop: "sortNo" },
  { label: "状态", prop: "status", dictType: "onOff" },
  { label: "备注", prop: "remark" },
];
const { dictOptions } = useDict();
const optionData = dictOptions("onOff", false, (value: string) => parseInt(value));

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
      permission: "system:dictitem:edit",
      method: (index: number, row: DictItemRecord) => {
        handleEdit(index, row);
      },
    },
    {
      label: "删除",
      type: "danger",
      icon: Delete,
      plain: true,
      disabled: () => false,
      permission: "system:dictitem:remove",
      method: (index: number, row: DictItemRecord) => {
        handleDelete(index, row);
      },
    },
  ],
};

const pageData = reactive<{
  isBatchEditDisabled: boolean;
  isBatchRemoveDisabled: boolean;
  formData: DictItemRecord[];
}>({
  isBatchEditDisabled: true,
  isBatchRemoveDisabled: true,
  formData: [],
});

function handleAdd() {
  editDlg.value?.show("新增字典明细", false);
}

function handleEdit(index: number, row: DictItemRecord) {
  editDlg.value?.show("编辑字典明细", true, row);
}

function handleBatchEdit(): void {
  const currentDictItem = pageData.formData[0];
  if (!currentDictItem) {
    return;
  }
  editDlg.value?.show("编辑字典明细", true, currentDictItem);
}

function handleDelete(index: number, row: DictItemRecord) {
  toast
    .confirm("确定要删除该字典明细？", "警告", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    })
    .then(() => {
      if (row.id === undefined) {
        throw { done: true };
      }
      return removeDictItem([row.id]);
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
    .confirm("确定要删除选定字典明细？", "警告", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    })
    .then(() => {
      const ids = pageData.formData
        .map((item: DictItemRecord) => item.id)
        .filter((id: DictItemRecord["id"]): id is number | string => id !== undefined);
      return removeDictItem(ids);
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

function handleSelectionChange(val: DictItemRecord[]): void {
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
