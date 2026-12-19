<template>
  <div class="tableRow">
    <el-row class="select-list" v-permission="'system:setting:list'">
      <el-form
        ref="selectForm"
        :inline="true"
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
        <el-form-item label="系统皮肤" prop="skin">
          <el-input
            v-model="selectFormModel.skin"
            placeholder="请输入系统皮肤"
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
        size="small"
        @click="handleAdd"
        v-permission="'system:setting:add'"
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
        v-permission="'system:setting:edit'"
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
        v-permission="'system:setting:remove'"
      >
        删除
      </el-button>
    </Toolbar>
    <data-table
      ref="dataTable"
      :options="options"
      :operates="operates"
      :api="getUserSettingList"
      :columns="columns"
      :query="selectFormModel"
      @handleSelectionChange="handleSelectionChange"
    />
    <system-user-setting-edit ref="editDlg" @refresh="onSearch" />
  </div>
</template>

<script setup lang="ts">
import Toolbar from "@soar/component/Toolbar.vue";
import DataTable from "@soar/component/dataTable/DataTable.vue";
import type {
  DataTableColumnType,
  DataTableOptionsType,
} from "@soar/component/dataTable/DataTableType";
import config from "@soar/config";
import toast from "@soar/core/common/toast";
import { resetForm } from "@soar/core/common/utils";
import {
  getUserSettingList,
  removeUserSetting,
  type UserSettingQueryParams,
  type UserSettingRecord,
} from "@soar/core/api/userSetting";
import type { ApiResult } from "@soar/shared";
import { Delete, Edit, Plus, Refresh, Search } from "@element-plus/icons-vue";
import type { FormInstance } from "element-plus";
import { reactive, ref } from "vue";
import SystemUserSettingEdit from "./UserSettingEdit.vue";

type RefreshableTableRef = {
  refresh: () => void;
};

type UserSettingEditDialogRef = {
  show: (title: string, isEdit: boolean, data?: UserSettingRecord) => void;
};

type RequestError = {
  done?: boolean;
};

const dataTable = ref<RefreshableTableRef | null>(null);
const selectForm = ref<FormInstance | null>(null);
const editDlg = ref<UserSettingEditDialogRef | null>(null);

const skinMap: Record<string, string> = {};
for (let i = 0; i < config.themes.length; i++) {
  skinMap[config.themes[i].name] = config.themes[i].label;
}

const selectFormModel = reactive<UserSettingQueryParams>({
  userId: "",
  favMenu: "",
  skin: "",
});

const columns: DataTableColumnType[] = [
  { label: "序号", type: "index", align: "center" },
  { label: "用户", prop: "uname" },
  { label: "收藏的菜单", prop: "favMenuName" },
  {
    label: "系统皮肤",
    prop: "skin",
    align: "center",
    formatter: (row: UserSettingRecord) => {
      const skin = typeof row.skin === "string" ? row.skin : "";
      return skinMap[skin] || skin;
    },
  },
  { label: "更新时间", prop: "updatedAt" },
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
      permission: "system:setting:edit",
      method: (index: number, row: UserSettingRecord) => {
        handleEdit(index, row);
      },
    },
    {
      label: "删除",
      type: "danger",
      icon: Delete,
      plain: true,
      disabled: () => false,
      permission: "system:setting:remove",
      method: (index: number, row: UserSettingRecord) => {
        handleDelete(index, row);
      },
    },
  ],
};

const pageData = reactive<{
  isBatchEditDisabled: boolean;
  isBatchRemoveDisabled: boolean;
  formData: UserSettingRecord[];
}>({
  isBatchEditDisabled: true,
  isBatchRemoveDisabled: true,
  formData: [],
});

function handleAdd() {
  editDlg.value?.show("新增用户设置", false);
}

function handleEdit(index: number, row: UserSettingRecord) {
  editDlg.value?.show("编辑用户设置", true, row);
}

function handleBatchEdit(): void {
  const currentSetting = pageData.formData[0];
  if (!currentSetting) {
    return;
  }
  editDlg.value?.show("编辑用户设置", true, currentSetting);
}

function handleDelete(index: number, row: UserSettingRecord) {
  toast
    .confirm("确定要删除该用户设置？", "警告", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    })
    .then(() => {
      if (row.id === undefined) {
        throw { done: true };
      }
      return removeUserSetting([row.id]);
    })
    .then((response: ApiResult<null>) => {
      dataTable.value?.refresh();
      toast.success(response.msg);
    })
    .catch((e: RequestError | "cancel") => {
      if (e !== "cancel") {
        console.log(e);
        if (!e.done) {
          toast.error("删除失败");
        }
      }
    });
}

function handleBatchDelete() {
  toast
    .confirm("确定要删除选定用户设置？", "警告", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    })
    .then(() => {
      const ids = pageData.formData
        .map((item: UserSettingRecord) => item.id)
        .filter((id: UserSettingRecord["id"]): id is number | string => id !== undefined);
      return removeUserSetting(ids);
    })
    .then((response: ApiResult<null>) => {
      dataTable.value?.refresh();
      toast.success(response.msg);
    })
    .catch((e: RequestError | "cancel") => {
      if (e !== "cancel") {
        console.log(e);
        if (!e.done) {
          toast.error("删除失败");
        }
      }
    });
}

function handleSelectionChange(val: UserSettingRecord[]): void {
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
