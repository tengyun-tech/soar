<template>
  <div class="tableRow">
    <el-row class="select-list" v-permission="'system:dict:list'">
      <el-form
        :inline="true"
        ref="selectForm"
        :model="selectFormModel"
        :label-position="'right'"
        label-width="80px"
        class="query-form"
        @submit.prevent
      >
        <el-form-item label="字典名称" prop="dictName">
          <el-input
            v-model="selectFormModel.dictName"
            placeholder="请输入字典编码或字典名称"
            style="width: 200px"
            clearable
            @keyup.enter="onSearch"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="selectFormModel.status" placeholder="请选择状态" clearable style="width: 80px">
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
      <el-button type="primary" :icon="Plus" plain @click="handleAdd" v-permission="'system:dict:add'" size="small">
        新增
      </el-button>
      <el-button
        type="info"
        :icon="Edit"
        :disabled="pageData.isBatchEditDisabled"
        plain
        size="small"
        @click="handleBatchEdit"
        v-permission="'system:dict:edit'"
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
        v-permission="'system:dict:remove'"
      >
        删除
      </el-button>
    </Toolbar>
    <data-table
      ref="dataTable"
      :options="options"
      :operates="operates"
      :api="getDictList"
      :columns="columns"
      :query="selectFormModel"
      @handleSelectionChange="handleSelectionChange"
    />
    <system-dict-edit ref="editDlg" @refresh="onSearch"></system-dict-edit>
  </div>
</template>

<script setup lang="ts">
import Toolbar from "@soar/component/Toolbar.vue";
import DataTable from "@soar/component/dataTable/DataTable.vue";
import type { DataTableColumnType, DataTableOptionsType } from "@soar/component/dataTable/DataTableType";
import useDict from "@soar/core/composables/useDict";
import toast from "@soar/core/common/toast";
import { resetForm } from "@soar/core/common/utils";
import { getDictList, removeDict, type DictItem, type DictListQuery } from "@soar/system-api/system/dict";
import type { ApiResult } from "@soar/shared";
import { Delete, Edit, Plus, Refresh, Search } from "@element-plus/icons-vue";
import type { FormInstance } from "element-plus";
import { h, reactive, ref } from "vue";
import { useRouter } from "vue-router";
import SystemDictEdit from "./DictEdit.vue";

type RefreshableTableRef = {
  refresh: () => void;
};

type DictEditDialogRef = {
  show: (title: string, isEdit: boolean, data?: Partial<DictItem>) => void;
};

type RequestError = {
  done?: boolean;
};

const dataTable = ref<RefreshableTableRef | null>(null);
const selectForm = ref<FormInstance | null>(null);
const editDlg = ref<DictEditDialogRef | null>(null);
const router = useRouter();

const selectFormModel = reactive<DictListQuery>({ dictCode: "", dictName: "", status: "" });

const columns: DataTableColumnType[] = [
  { label: "字典编码", prop: "dictCode" },
  {
    label: "字典名称",
    prop: "dictName",
    render: (createElement: typeof h, context: { index: number; row: DictItem }) => {
      return createElement(
        "a",
        {
          onclick: () => {
            handleView(context.index, context.row);
          },
        },
        context.row.dictName
      );
    },
  },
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
      permission: "system:dict:edit",
      method: (index: number, row: DictItem) => {
        handleEdit(index, row);
      },
    },
    {
      label: "删除",
      type: "danger",
      icon: Delete,
      plain: true,
      disabled: () => false,
      permission: "system:dict:remove",
      method: (index: number, row: DictItem) => {
        handleDelete(index, row);
      },
    },
  ],
};

const pageData = reactive<{
  isBatchEditDisabled: boolean;
  isBatchRemoveDisabled: boolean;
  formData: DictItem[];
}>({
  isBatchEditDisabled: true,
  isBatchRemoveDisabled: true,
  formData: [],
});

function handleAdd() {
  editDlg.value?.show("新增字典分类", false);
}

function handleEdit(index: number, row: DictItem) {
  editDlg.value?.show("编辑字典分类", true, row);
}

function handleBatchEdit(): void {
  const currentDict = pageData.formData[0];
  if (!currentDict) {
    return;
  }
  editDlg.value?.show("编辑字典分类", true, currentDict);
}

function handleDelete(index: number, row: DictItem) {
  toast
    .confirm("确定要删除该字典分类？", "警告", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    })
    .then(() => {
      if (row.id === undefined) {
        throw { done: true };
      }
      return removeDict([row.id]);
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
    .confirm("确定要删除选定字典分类？", "警告", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    })
    .then(() => {
      const ids = pageData.formData
        .map((item: DictItem) => item.id)
        .filter((id: DictItem["id"]): id is number => id !== undefined);
      return removeDict(ids);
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

function handleSelectionChange(val: DictItem[]): void {
  if (val) {
    pageData.isBatchRemoveDisabled = val.length <= 0;
    pageData.isBatchEditDisabled = val.length !== 1;
  }
  pageData.formData = val;
}

function handleView(index: number, row: DictItem): void {
  router.push("/dict/items/" + row.id);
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
