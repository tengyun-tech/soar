<script setup lang="ts">
import Toolbar from "@soar/component/Toolbar.vue";
import {
  cleanLoginLog,
  exportLoginLog,
  getLoginLogList,
  type LoginLogQueryParams,
  type LoginLogRecord,
  type RemoveLoginLogParams,
  removeLoginLog,
} from "@soar/system-api/system/loginLog";
import DataTable from "@soar/component/dataTable/DataTable.vue";
import { h, reactive, ref } from "vue";
import { ElTag, type FormInstance } from "element-plus";
import { Delete, Remove, Download, Search, Refresh } from "@element-plus/icons-vue";
import { download, resetForm } from "@soar/core/common/utils";
import toast from "@soar/core/common/toast";
import type { ApiResult } from "@soar/shared";
import type { DataTableColumnType, DataTableOptionsType } from "@soar/component/dataTable/DataTableType";

type RefreshableTableRef = {
  refresh: () => void;
};

type RequestError = {
  done?: boolean;
};

const dataTable = ref<RefreshableTableRef | null>(null);
const selectForm = ref<FormInstance | null>(null);

const selectFormModel = reactive<LoginLogQueryParams>({
  ipaddr: "",
  userName: "",
  status: "",
  pageNum: null,
  pageSize: null,
  orderByColumn: "id",
  isAsc: "asc",
});

const columns: DataTableColumnType[] = [
  { label: "ID", prop: "id", align: "center", width: "40px" },
  { label: "用户名称", prop: "userName", align: "center", width: "100px" },
  { label: "登录地址", prop: "ipaddr", align: "center", showOverflowTooltip: true },
  { label: "登录地点", prop: "loginLocation", align: "center", showOverflowTooltip: true },
  { label: "浏览器", prop: "browser", align: "center" },
  { label: "操作系统", prop: "os", align: "center" },
  {
    label: "登录状态",
    prop: "status",
    align: "center",
    width: "80px",
    render: (createElement: typeof h, row: { row: LoginLogRecord }) => {
      if (row?.row?.status === "0") {
        return createElement(ElTag, { type: "success" }, ["成功"]);
      }
      if (row?.row?.status === "1") {
        return createElement(ElTag, { type: "danger" }, ["失败"]);
      }
      return createElement(ElTag, { type: "danger" }, ["未知"]);
    },
  },
  { label: "操作信息", prop: "msg", align: "center" },
  { label: "登录日期", prop: "loginTime", align: "center", showOverflowTooltip: true },
];

const options: DataTableOptionsType = {
  stripe: true,
  loading: false,
  highlightCurrentRow: true,
  multipleSelect: true,
};

const operates = {
  title: "操作",
  width: "120px",
  fixed: "right",
  list: [
    {
      label: "删除",
      type: "danger",
      icon: Delete,
      plain: true,
      disabled: (_index: number, _row: LoginLogRecord) => false,
      permission: "system:logininfor:remove",
      method: (index: number, row: LoginLogRecord) => {
        handleDelete(index, row);
      },
    },
  ],
};

const dialog = reactive({
  isBatchEditDisabled: true,
  isBatchRemoveDisabled: true,
  formData: [] as LoginLogRecord[],
});

function handleDelete(index: number, row: LoginLogRecord) {
  toast.confirm("确定要删除该登录信息吗？", "警告", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning",
  }).then(() => {
    return removeLoginLog({ ids: [Number(row.id)] } satisfies RemoveLoginLogParams);
  }).then((response: ApiResult<null>) => {
    dataTable.value?.refresh();
    toast.success(response.msg || "删除成功");
  }).catch((e: RequestError | "cancel") => {
    if (e !== "cancel") {
      console.error(e);
      if (!e.done) {
        toast.error("删除失败");
      }
    }
  });
}

function handleSelectionChange(val: LoginLogRecord[]): void {
  if (val) {
    dialog.isBatchRemoveDisabled = val.length <= 0;
    dialog.isBatchEditDisabled = val.length !== 1;
  }
  dialog.formData = val;
}

function handleBatchDelete() {
  toast.confirm("确定要删除选定登录信息吗？", "警告", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning",
  }).then(() => {
    const ids = dialog.formData.map((item) => Number(item.id));
    return removeLoginLog({ ids } satisfies RemoveLoginLogParams);
  }).then((response: ApiResult<null>) => {
    dataTable.value?.refresh();
    toast.success(response.msg || "删除成功");
  }).catch((e: RequestError | "cancel") => {
    if (e !== "cancel") {
      console.error(e);
      if (!e.done) {
        toast.error("删除失败");
      }
    }
  });
}

function handleClean(): void {
  toast.confirm("确定要清空所有登录日志吗？【此操作不可逆】", "警告", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "error",
  }).then(() => {
    return cleanLoginLog();
  }).then((response: ApiResult<null>) => {
    dataTable.value?.refresh();
    toast.success(response.msg || "清空成功");
  }).catch((e: RequestError | "cancel") => {
    if (e !== "cancel") {
      console.error(e);
      if (!e.done) {
        toast.error("清空失败");
      }
    }
  });
}

function handleExport(): void {
  toast.confirm("确定要导出当前查询的所有登录日志吗？", "提示", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "info",
  }).then(() => {
    selectFormModel.pageNum = null;
    selectFormModel.pageSize = null;
    selectFormModel.orderByColumn = "id";
    selectFormModel.isAsc = "asc";
    return exportLoginLog(selectFormModel);
  }).then((response: ApiResult<{ fileName?: string }>) => {
    if (response?.data?.fileName) {
      download(response.data.fileName);
    }
  }).catch((e: RequestError | "cancel") => {
    if (e !== "cancel") {
      console.error(e);
      if (!e.done) {
        toast.error("导出失败");
      }
    }
  });
}

function onSearch(): void {
  dataTable.value?.refresh();
}

function onRefreshSelectForm(): void {
  resetForm(selectForm);
  onSearch();
}
</script>

<template>
  <div class="tableRow">
    <el-row class="select-list" v-permission="'system:logininfor:list'">
      <el-form ref="selectForm" :inline="true" :model="selectFormModel" :label-position="'right'">
        <el-form-item label="登录地址" prop="ipaddr">
          <el-input
            v-model="selectFormModel.ipaddr"
            placeholder="登录地址"
            style="width: 120px"
            clearable
            @keyup.enter="onSearch"
          />
        </el-form-item>
        <el-form-item label="用户名称" prop="userName">
          <el-input
            v-model="selectFormModel.userName"
            placeholder="用户名称"
            style="width: 150px"
            clearable
            @keyup.enter="onSearch"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="selectFormModel.status" value="" placeholder="状态" style="width: 80px">
            <el-option label="成功" value="0" />
            <el-option label="失败" value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="onSearch">搜索</el-button>
          <el-button type="warning" :icon="Refresh" @click="onRefreshSelectForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-row>
    <Toolbar>
      <el-button
        type="danger"
        :icon="Delete"
        :disabled="dialog.isBatchRemoveDisabled"
        plain
        size="small"
        @click="handleBatchDelete"
        v-permission="'system:logininfor:remove'"
      >
        删除
      </el-button>
      <el-button type="danger" :icon="Remove" size="small" @click="handleClean" v-permission="'system:logininfor:clean'">
        清空
      </el-button>
      <el-button
        type="warning"
        :icon="Download"
        plain
        size="small"
        @click="handleExport"
        v-permission="'system:logininfor:export'"
      >
        导出
      </el-button>
    </Toolbar>
    <data-table
      ref="dataTable"
      :options="options"
      :operates="operates"
      :api="getLoginLogList"
      :columns="columns"
      :query="selectFormModel"
      @handle-selection-change="handleSelectionChange"
    />
  </div>
</template>

<style scoped lang="scss"></style>
