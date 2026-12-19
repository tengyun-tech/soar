<script setup lang="ts">
import Toolbar from "@soar/component/Toolbar.vue";
import DataTable from "@soar/component/dataTable/DataTable.vue";
import { cleanLogs, exportLogs, getLogsList, removeLogs, type LogsQueryParams, type LogsRecord } from "@soar/system-api/system/logs";
import { h, reactive, ref } from "vue";
import { Search, Refresh, Delete, Remove, Download } from "@element-plus/icons-vue";
import { ElTag, type FormInstance } from "element-plus";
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

const selectFormModel = reactive<LogsQueryParams>({
  title: "",
  operName: "",
  businessType: "",
  status: "",
  pageNum: null,
  pageSize: null,
  orderByColumn: "id",
  isAsc: "asc",
});

const dialog = reactive<{
  dialogVisible: boolean;
  isBatchRemoveDisabled: boolean;
  isBatchEditDisabled: boolean;
  title: string;
  formData: LogsRecord[];
  row: LogsRecord;
}>({
  dialogVisible: false,
  isBatchRemoveDisabled: true,
  isBatchEditDisabled: true,
  title: "对话框",
  formData: [],
  row: {},
});

const options: DataTableOptionsType = {
  stripe: true,
  loading: false,
  highlightCurrentRow: true,
  multipleSelect: true,
};

const operates = {
  width: "auto",
  fixed: "right",
  list: [
    {
      label: "详情",
      type: "warning",
      icon: Search,
      permission: "system:logs:list",
      disabled: (_index: number, _row: LogsRecord) => false,
      method: (_index: number, row: LogsRecord) => {
        dialog.dialogVisible = true;
        dialog.row = row;
        dialog.title = "操作日志详情";
      },
    },
  ],
};

const columns: DataTableColumnType[] = [
  { label: "ID", prop: "id" },
  { label: "系统模块", prop: "title" },
  {
    label: "业务类型",
    prop: "businessType",
    render: (createElement: typeof h, row: { row: LogsRecord }) => {
      if (Number(row.row.businessType) === 1) return createElement(ElTag, { type: "success" }, ["新增"]);
      if (Number(row.row.businessType) === 2) return createElement(ElTag, { type: "success" }, ["修改"]);
      if (Number(row.row.businessType) === 3) return createElement(ElTag, { type: "warning" }, ["删除"]);
      if (Number(row.row.businessType) === 4) return createElement(ElTag, { type: "success" }, ["授权"]);
      if (Number(row.row.businessType) === 5) return createElement(ElTag, { type: "info" }, ["导出"]);
      if (Number(row.row.businessType) === 6) return createElement(ElTag, { type: "info" }, ["导入"]);
      if (Number(row.row.businessType) === 7) return createElement(ElTag, { type: "warning" }, ["强退"]);
      if (Number(row.row.businessType) === 8) return createElement(ElTag, {}, ["生成代码"]);
      if (Number(row.row.businessType) === 9) return createElement(ElTag, { type: "warning" }, ["清空数据"]);
      return createElement(ElTag, { type: "danger" }, ["其他"]);
    },
  },
  { label: "操作人员", prop: "operName" },
  { label: "部门", prop: "deptName" },
  { label: "主机", prop: "operIp", showOverflowTooltip: true },
  { label: "操作地点", prop: "operLocation", showOverflowTooltip: true },
  {
    label: "操作状态",
    prop: "status",
    render: (createElement: typeof h, row: { row: LogsRecord }) => {
      if (Number(row.row.status) === 0) return createElement(ElTag, { type: "success" }, ["成功"]);
      if (Number(row.row.status) === 1) return createElement(ElTag, { type: "danger" }, ["失败"]);
      return createElement(ElTag, { type: "danger" }, ["未知"]);
    },
  },
  { label: "操作时间", prop: "operTime", showOverflowTooltip: true },
];

function onSearch(): void {
  dataTable.value?.refresh();
}

function onRefreshSelectForm(): void {
  resetForm(selectForm);
  onSearch();
}

function handleBatchDelete(): void {
  toast.confirm("确定要删除选定的操作日志吗？", "警告", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning",
  }).then(() => {
    const ids = dialog.formData.map((item) => Number(item.id));
    return removeLogs(ids);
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

function handleClean(): void {
  toast.confirm("确定要清空所有操作日志吗？【此操作不可逆】", "警告", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "error",
  }).then(() => {
    return cleanLogs();
  }).then((response: ApiResult<null>) => {
    dataTable.value?.refresh();
    toast.success(response.msg);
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
  toast.confirm("确定要导出当前查询的所有操作日志吗？", "提示", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "info",
  }).then(() => {
    selectFormModel.pageNum = null;
    selectFormModel.pageSize = null;
    selectFormModel.orderByColumn = "id";
    selectFormModel.isAsc = "asc";
    return exportLogs(selectFormModel);
  }).then((response: ApiResult<{ fileName?: string }>) => {
    if (response?.data && "fileName" in response.data && response.data.fileName) {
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

function handleSelectionChange(val: LogsRecord[]): void {
  if (val) {
    dialog.isBatchRemoveDisabled = val.length <= 0;
    dialog.isBatchEditDisabled = val.length !== 1;
  }
  dialog.formData = val;
}

function businessType(row: LogsRecord) {
  if (Number(row.businessType) === 1) return "新增";
  if (Number(row.businessType) === 2) return "修改";
  if (Number(row.businessType) === 3) return "删除";
  if (Number(row.businessType) === 4) return "授权";
  if (Number(row.businessType) === 5) return "导出";
  if (Number(row.businessType) === 6) return "导入";
  if (Number(row.businessType) === 7) return "强退";
  if (Number(row.businessType) === 8) return "生成代码";
  if (Number(row.businessType) === 9) return "清空数据";
  return "其他";
}

function processingTimeValue(row: LogsRecord) {
  return row.processingTime ?? 0;
}
</script>

<template>
  <div class="tableRow">
    <el-row class="select-list" v-permission="'system:logs:list'">
      <el-form ref="selectForm" :inline="true" :model="selectFormModel" :label-position="'right'">
        <el-form-item label="模块" prop="title">
          <el-input
            v-model="selectFormModel.title"
            placeholder="操作模块"
            style="width: 150px"
            clearable
            @keyup.enter="onSearch"
          />
        </el-form-item>
        <el-form-item label="操作员" prop="operName">
          <el-input
            v-model="selectFormModel.operName"
            placeholder="操作员"
            style="width: 120px"
            clearable
            @keyup.enter="onSearch"
          />
        </el-form-item>
        <el-form-item label="操作类型" prop="businessType">
          <el-select v-model="selectFormModel.businessType" value="" placeholder="操作类型" style="width: 100px">
            <el-option label="新增" value="1" />
            <el-option label="修改" value="2" />
            <el-option label="删除" value="3" />
            <el-option label="授权" value="4" />
            <el-option label="导出" value="5" />
            <el-option label="导入" value="6" />
            <el-option label="强退" value="7" />
            <el-option label="生成代码" value="8" />
            <el-option label="清空数据" value="9" />
          </el-select>
        </el-form-item>
        <el-form-item label="操作状态" prop="status">
          <el-select v-model="selectFormModel.status" value="" placeholder="操作状态" style="width: 100px">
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
        v-permission="'system:logs:remove'"
      >
        删除
      </el-button>
      <el-button type="danger" :icon="Remove" size="small" @click="handleClean" v-permission="'system:logs:clean'">
        清空
      </el-button>
      <el-button
        type="warning"
        :icon="Download"
        plain
        size="small"
        @click="handleExport"
        v-permission="'system:logs:export'"
      >
        导出
      </el-button>
    </Toolbar>
    <data-table
      ref="dataTable"
      :api="getLogsList"
      :options="options"
      :columns="columns"
      :operates="operates"
      :query="selectFormModel"
      @handle-selection-change="handleSelectionChange"
    />
    <el-dialog
      v-model="dialog.dialogVisible"
      :title="dialog.title"
      :destroy-on-close="false"
      align-center
      width="80%"
    >
      <el-row class="text item">
        <el-col :span="2">操作模块：</el-col>
        <el-col :span="22">
          <span>{{ dialog.row.title + " / " + businessType(dialog.row) }}</span>
        </el-col>
      </el-row>
      <el-row class="text item">
        <el-col :span="2">登录信息：</el-col>
        <el-col :span="22">
          <span>{{ dialog.row.operName + " / " + dialog.row.operIp + " / " + dialog.row.operLocation }}</span>
        </el-col>
      </el-row>
      <el-row class="text item">
        <el-col :span="2">请求地址：</el-col>
        <el-col :span="22">
          <span>{{ dialog.row.requestMethod }} {{ dialog.row.operUrl }}</span>
        </el-col>
      </el-row>
      <el-row class="text item">
        <el-col :span="2">操作方法：</el-col>
        <el-col :span="22">
          <span>{{ dialog.row.method }}</span>
        </el-col>
      </el-row>
      <el-row class="text item">
        <el-col :span="2">请求参数：</el-col>
        <el-col :span="22">
          <el-alert :title="dialog.row.operParam" :closable="false" type="info" />
        </el-col>
      </el-row>
      <el-row v-if="dialog.row.status === 0" class="text item">
        <el-col :span="2">返回结果：</el-col>
        <el-col :span="22">
          <el-alert :title="dialog.row.jsonResult" :closable="false" type="info" />
        </el-col>
      </el-row>
      <el-row v-else class="text item">
        <el-col :span="2">错误信息：</el-col>
        <el-col :span="22">
          <el-alert :title="dialog.row.errorMsg" :closable="false" type="info" />
        </el-col>
      </el-row>
      <el-row class="text item">
        <el-col :span="2">状态：</el-col>
        <el-col :span="10">
          <el-tag v-if="dialog.row.status === 0" type="success">成功</el-tag>
          <el-tag v-else type="danger">失败</el-tag>
        </el-col>
        <el-col :span="2">耗时：</el-col>
        <el-col :span="10">
          <el-tag v-if="processingTimeValue(dialog.row) <= 100" type="success">{{ processingTimeValue(dialog.row) }} ms</el-tag>
          <el-tag v-else-if="processingTimeValue(dialog.row) <= 500" type="warning">
            {{ processingTimeValue(dialog.row) }} ms
          </el-tag>
          <el-tag v-else type="danger">{{ processingTimeValue(dialog.row) }} ms</el-tag>
        </el-col>
      </el-row>
    </el-dialog>
  </div>
</template>

<style scoped lang="scss">
.tableRow {
  .el-dialog__body {
    .text {
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 14px;
    }

    .item {
      margin-bottom: 18px;
    }
  }
}
</style>
