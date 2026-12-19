<script setup lang="ts">
import Toolbar from "@soar/component/Toolbar.vue";
import DataTable from "@soar/component/dataTable/DataTable.vue";
import type { DataTableColumnType, DataTableOptionsType } from "@soar/component/dataTable/DataTableType";
import toast from "@soar/core/common/toast";
import { resetForm } from "@soar/core/common/utils";
import {
  addSysApp,
  getSysAppList,
  removeSysApp,
  updateSysApp,
  type SysAppQueryParams,
  type SysAppRecord,
} from "@soar/system-api/system/app";
import type { ApiResult } from "@soar/shared";
import { Delete, Edit, Plus, Refresh, Search } from "@element-plus/icons-vue";
import type { FormInstance, FormRules } from "element-plus";
import { nextTick, reactive, ref } from "vue";

type RefreshableTableRef = {
  refresh: () => void;
};

type RequestError = {
  done?: boolean;
};

type SysAppDialogState = {
  dialogFormVisible: boolean;
  title: string;
  isEdit: boolean;
  isView: boolean;
  isBatchEditDisabled: boolean;
  isBatchRemoveDisabled: boolean;
  formData: SysAppRecord[];
};

const dataTable = ref<RefreshableTableRef | null>(null);
const selectForm = ref<FormInstance | null>(null);
const sysAppForm = ref<FormInstance | null>(null);

const selectFormModel = reactive<SysAppQueryParams>({
  name: "",
  appid: "",
  appkey: "",
  prikey: "",
  pubkey: "",
  platprikey: "",
  platpubkey: "",
  type: "",
  contactUser: "",
  contactPhone: "",
  desp: "",
});

const columns: DataTableColumnType[] = [
  { label: "No.", type: "index", width: "60" },
  { label: "名称", prop: "name" },
  {
    label: "应用ID",
    prop: "appid",
    width: "160px",
    align: "center",
    render: (createElement, context: { index: number; row: SysAppRecord }) => {
      return createElement(
        "a",
        {
          onclick: () => {
            handleView(context.index, context.row);
          },
        },
        context.row.appid,
      );
    },
  },
  { label: "类型", prop: "type", align: "center" },
  {
    label: "验证码",
    prop: "validCode",
    align: "center",
    formatter: (row: SysAppRecord) => {
      if (row.validCode == -1) {
        return "关闭";
      }
      if (row.validCode == 0) {
        return "开启";
      }
      return "失败" + row.validCode + "次开启";
    },
  },
  { label: "联系人", prop: "contactUser", align: "center" },
  { label: "联系电话", prop: "contactPhone", align: "center" },
  { label: "应用描述", prop: "desp" },
  { label: "创建时间", prop: "createdAt", align: "center", width: "160px" },
];

const optionData = [
  { value: "android", label: "android" },
  { value: "ios", label: "ios" },
  { value: "web", label: "web" },
  { value: "microapp", label: "microapp" },
  { value: "uniapp", label: "uniapp" },
  { value: "test", label: "test" },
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
      permission: "system:app:edit",
      method: (index: number, row: SysAppRecord) => {
        handleEdit(index, row);
      },
    },
    {
      label: "删除",
      type: "danger",
      icon: Delete,
      plain: true,
      disabled: () => false,
      permission: "system:app:remove",
      method: (index: number, row: SysAppRecord) => {
        handleDelete(index, row);
      },
    },
  ],
};

const dialog = reactive<SysAppDialogState>({
  dialogFormVisible: false,
  title: "对话框",
  isEdit: false,
  isView: false,
  isBatchEditDisabled: true,
  isBatchRemoveDisabled: true,
  formData: [],
});

const sysAppModel = reactive<SysAppRecord>({
  id: undefined,
  name: "",
  appid: "",
  appkey: "",
  prikey: "",
  pubkey: "",
  platprikey: "",
  platpubkey: "",
  type: "",
  validCode: 0,
  contactUser: "",
  contactPhone: "",
  desp: "",
});

const sysAppFormRules: FormRules<typeof sysAppModel> = {};

function handleAdd() {
  dialog.title = "新增应用程序";
  dialog.isEdit = false;
  dialog.isView = false;
  reset();
  dialog.dialogFormVisible = true;
}

function handleEdit(index: number, row: SysAppRecord | null) {
  dialog.title = "编辑应用程序";
  dialog.isEdit = true;
  dialog.isView = false;

  Object.assign(sysAppModel, row || dialog.formData[0]);
  dialog.dialogFormVisible = true;
}

function handleView(index: number, data: SysAppRecord | null) {
  dialog.title = "查看应用程序";
  dialog.isEdit = false;
  dialog.isView = true;

  Object.assign(sysAppModel, data || dialog.formData[0]);
  dialog.dialogFormVisible = true;
}

function handleDelete(index: number, row: SysAppRecord) {
  toast.confirm("确定要删除该应用程序？", "警告", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning",
  }).then(() => {
    if (row.id === undefined) {
      throw { done: true };
    }
    return removeSysApp({ ids: [row.id] });
  }).then((response: ApiResult<null>) => {
    dataTable.value?.refresh();
    toast.success(response.msg);
  }).catch((e: RequestError | "cancel") => {
    if (e !== "cancel") {
      console.error(e);
      if (!e.done) {
        toast.error("删除失败");
      }
    }
  });
}

function handleBatchDelete() {
  toast.confirm("确定要删除选定应用程序？", "警告", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning",
  }).then(() => {
    const ids: number[] = [];
    dialog.formData.forEach((item: SysAppRecord, index) => {
      ids[index] = Number(item.id);
    });
    return removeSysApp({ ids });
  }).then((response: ApiResult<null>) => {
    dataTable.value?.refresh();
    toast.success(response.msg);
  }).catch((e: RequestError | "cancel") => {
    if (e !== "cancel") {
      console.error(e);
      if (!e.done) {
        toast.error("删除失败");
      }
    }
  });
}

function submitForm() {
  sysAppForm.value?.validate((valid: boolean) => {
    if (!valid) {
      return;
    }
    if (dialog.isEdit) {
      updateSysApp(sysAppModel).then((response: ApiResult<null>) => {
        dataTable.value?.refresh();
        reset();
        dialog.dialogFormVisible = false;
        toast.success(response.msg);
      }).catch((e: RequestError) => {
        console.error(e);
        if (!e.done) {
          toast.error("保存失败");
        }
      });
      return;
    }
    addSysApp(sysAppModel).then((response: ApiResult<null>) => {
      dataTable.value?.refresh();
      reset();
      dialog.dialogFormVisible = false;
      toast.success(response.msg);
    }).catch((e: RequestError) => {
      console.error(e);
      if (!e.done) {
        toast.error("保存失败");
      }
    });
  });
}

function handleSelectionChange(val: SysAppRecord[]) {
  if (val) {
    dialog.isBatchRemoveDisabled = val.length <= 0;
    dialog.isBatchEditDisabled = val.length !== 1;
  }
  dialog.formData = val;
}

function onSearch() {
  dataTable.value?.refresh();
}

function onRefreshSelectForm() {
  resetForm(selectForm);
  onSearch();
}

function reset() {
  Object.assign(sysAppModel, {
    id: undefined,
    name: "",
    appid: "",
    appkey: "",
    prikey: "",
    pubkey: "",
    platprikey: "",
    platpubkey: "",
    type: "",
    contactUser: "",
    contactPhone: "",
    desp: "",
  });
  resetForm(sysAppForm);
  dialog.isView = false;
}

function closeDialog() {
  nextTick(() => {
    reset();
  });
}
</script>

<template>
  <div class="tableRow">
    <el-row class="select-list" v-permission="'system:app:list'">
      <el-form
        :inline="true"
        ref="selectForm"
        :model="selectFormModel"
        :label-position="'right'"
        label-width="80px"
        @submit.prevent
      >
        <el-form-item label="名称" prop="name">
          <el-input v-model="selectFormModel.name" placeholder="请输入名称" style="width: 200px" clearable @keyup.enter="onSearch" />
        </el-form-item>
        <el-form-item label="应用ID" prop="appid">
          <el-input v-model="selectFormModel.appid" placeholder="请输入应用ID" style="width: 200px" clearable @keyup.enter="onSearch" />
        </el-form-item>
        <el-form-item label="类型" prop="type">
          <el-select v-model="selectFormModel.type" placeholder="请选择类型" clearable>
            <el-option v-for="option in optionData" :key="option.value" :label="option.label" :value="option.value" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="onSearch">搜索</el-button>
          <el-button type="warning" :icon="Refresh" @click="onRefreshSelectForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-row>
    <Toolbar>
      <el-button type="primary" :icon="Plus" plain @click="handleAdd" size="small" v-permission="'system:app:add'">
        新增
      </el-button>
      <el-button
        type="info"
        :icon="Edit"
        :disabled="dialog.isBatchEditDisabled"
        plain
        size="small"
        @click="() => handleEdit(0, null)"
        v-permission="'system:app:edit'"
      >
        编辑
      </el-button>
      <el-button
        type="danger"
        :icon="Delete"
        :disabled="dialog.isBatchRemoveDisabled"
        plain
        size="small"
        @click="handleBatchDelete"
        v-permission="'system:app:remove'"
      >
        删除
      </el-button>
    </Toolbar>
    <data-table
      ref="dataTable"
      :options="options"
      :operates="operates"
      :api="getSysAppList"
      :columns="columns"
      :query="selectFormModel"
      @handleSelectionChange="handleSelectionChange"
    />

    <el-dialog
      :title="dialog.title"
      v-model="dialog.dialogFormVisible"
      @close="closeDialog"
      :destroy-on-close="false"
      width="800px"
      align-center
      top="5px"
    >
      <el-form :model="sysAppModel" ref="sysAppForm" label-width="100px" :rules="sysAppFormRules">
        <el-form-item label="名称" prop="name">
          <el-input v-model="sysAppModel.name" placeholder="名称" />
        </el-form-item>
        <el-form-item label="应用ID" prop="appid">
          <el-input v-model="sysAppModel.appid" placeholder="应用ID" />
        </el-form-item>
        <el-form-item label="应用密钥" prop="appkey">
          <el-input v-model="sysAppModel.appkey" placeholder="应用密钥" />
        </el-form-item>
        <el-form-item label="应用私钥" prop="prikey">
          <el-input v-model="sysAppModel.prikey" placeholder="应用私钥" />
        </el-form-item>
        <el-form-item label="应用公钥" prop="pubkey">
          <el-input v-model="sysAppModel.pubkey" placeholder="应用公钥" />
        </el-form-item>
        <el-form-item label="平台私钥" prop="platprikey">
          <el-input v-model="sysAppModel.platprikey" placeholder="平台私钥" />
        </el-form-item>
        <el-form-item label="平台公钥" prop="platpubkey">
          <el-input v-model="sysAppModel.platpubkey" placeholder="平台公钥" />
        </el-form-item>
        <el-form-item label="类型" prop="type">
          <el-select v-model="sysAppModel.type">
            <el-option v-for="option in optionData" :key="option.value" :label="option.label" :value="option.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="图形验证码" prop="validCode">
          <el-input-number v-model="sysAppModel.validCode" placeholder="验证码" />
          <label class="item-tip">提示：[-1]表示一直关闭,[0]表示一直开启,[1]表示失败一次后开启</label>
        </el-form-item>
        <el-form-item label="联系人" prop="contactUser">
          <el-input v-model="sysAppModel.contactUser" placeholder="联系人" />
        </el-form-item>
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="sysAppModel.contactPhone" placeholder="联系电话" />
        </el-form-item>
        <el-form-item label="应用描述" prop="desp">
          <el-input v-model="sysAppModel.desp" placeholder="应用描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" v-if="!dialog.isView" @click="submitForm">确 定</el-button>
          <el-button @click="dialog.dialogFormVisible = false">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped lang="scss">
.item-tip {
  font-size: 12px;
  color: gray;
  margin-left: 10px;
}
</style>
