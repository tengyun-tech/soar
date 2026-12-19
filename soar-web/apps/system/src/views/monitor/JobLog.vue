<script setup lang="ts">
import Toolbar from "@soar/component/Toolbar.vue";
import DataTable from "@soar/component/dataTable/DataTable.vue";
import {
  cleanJobLogs,
  exportJobLog,
  getJobLogList,
  removeJobLog,
  type JobLogRecord,
  type JobLogQueryParams,
  type RemoveJobLogParams,
} from "@soar/system-api/monitor/joblog";
import { h, reactive, ref } from "vue";
import {download, resetForm} from "@soar/core/common/utils";
import { Download, Remove, Delete, Refresh, Search, Reading } from "@element-plus/icons-vue";
import { ElTag, type FormInstance } from "element-plus";
import toast from "@soar/core/common/toast";
import type {ApiResult} from "@soar/shared";
import type {DataTableColumnType, DataTableOptionsType} from "@soar/component/dataTable/DataTableType";

type RefreshableTableRef = {
  refresh: () => void;
};

type RequestError = {
  done?: boolean;
};

const dataTable = ref<RefreshableTableRef | null>(null);
const selectForm = ref<FormInstance | null>(null);

const selectFormModel = reactive<JobLogQueryParams>({
  jobName: "",
  jobGroup: "",
  status: "",
  pageNum: null,
  pageSize: null,
  orderByColumn: "id",
  isAsc: "asc"
});
const dialog = reactive<{
  dialogVisible: boolean,
  title: string,
  isBatchEditDisabled: boolean,
  isBatchRemoveDisabled: boolean,
  formData: JobLogRecord[],
  row: JobLogRecord | Record<string, never>
}>({
  dialogVisible: false,
  title: "对话框",
  isBatchEditDisabled: true,
  isBatchRemoveDisabled: true,
  formData: [],
  row: {}
});
/*table 的参数*/
const options: DataTableOptionsType = {
  stripe: true, // 是否为斑马纹 table
  loading: false, // 是否添加表格loading加载动画
  highlightCurrentRow: true, // 是否支持当前行高亮显示
  multipleSelect: true // 是否支持列表项选中功能
};
const columns: DataTableColumnType[] = [
  { label: "编号", prop: "id" },
  { label: "名称", prop: "jobName", width: 150 },
  {
    label: "分组", prop: "jobGroup", width: 100, render: function(createElement: typeof h, row: { row: JobLogRecord }) {
      if (row && row.row && row.row.jobGroup === "DEFAULT") {
        return createElement(ElTag, { type: "success" }, "默认");
      } else if (row && row.row && row.row.jobGroup === "SYSTEM") {
        return createElement(ElTag, { type: "warning" }, "系统");
      } else {
        return createElement(ElTag, { type: "danger" }, "未知");
      }
    }
  },
  { label: "调用目标字符串", prop: "invokeTarget", width: 400, showOverflowTooltip: true },
  { label: "日志信息", prop: "jobMessage", width: 250, showOverflowTooltip: true },
  {
    label: "执行状态", prop: "status", render: function(createElement: typeof h, row: { row: JobLogRecord }) {
      if (row && row.row && row.row.status === "0") {
        return createElement(ElTag, { type: "success" }, "成功");
      } else if (row && row.row && row.row.status === "1") {
        return createElement(ElTag, { type: "danger" }, "失败");
      } else {
        return createElement(ElTag, { type: "warning" }, "未知");
      }
    }
  },
  { label: "执行时间", prop: "createdAt", width: 160, showOverflowTooltip: true }
];

/*操作栏*/
const operates = {
  width: "auto",
  fixed: "right",
  list: [
    {
      label: "删除",
      type: "danger",
      icon: Delete,
      plain: true,
      disabled: (index: number, row: JobLogRecord) => {
        return false;
      },
      permission: "monitor:job:remove",
      method: (index: number, row: JobLogRecord) => {
        handleDelete(index, row);
      }
    },
    {
      label: "详细",
      type: "info",
      icon: Reading,
      plain: true,
      disabled: (index: number, row: JobLogRecord) => {
        return false;
      },
      permission: "monitor:job:detail",
      method: (index: number, row: JobLogRecord) => {
        handleLogInfo(index, row);
      }
    }
  ]
};

/*删除*/
function handleDelete(index: number, row: JobLogRecord): void {
  toast.confirm("确定要删除该任务日志吗？", "警告", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning"
  }).then(() => {
    if (row.id === undefined) {
      throw { done: true };
    }
    return removeJobLog({ ids: [row.id] } satisfies RemoveJobLogParams);
  }).then((response: ApiResult<null>) => {
    dataTable.value?.refresh();
    toast.success(response.msg);
  }).catch((e: RequestError | "cancel") => {
    if (e !== "cancel") {
      console.error(e);
      if (!e.done) toast.error("删除失败");
    }
  });
}

/*批量删除*/
function handleBatchDelete(): void {
  //删除
  toast.confirm("确定要删除选定任务日志吗？", "警告", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning"
  }).then(() => {
    const ids = dialog.formData
      .map((item: JobLogRecord) => item.id)
      .filter((id: JobLogRecord["id"]): id is number => typeof id === "number");
    return removeJobLog({ ids } satisfies RemoveJobLogParams);
  }).then((response: ApiResult<null>) => {
    dataTable.value?.refresh();
    toast.success(response.msg);
  }).catch((e: RequestError | "cancel") => {
    if (e !== "cancel") {
      console.error(e);
      if (!e.done) toast.error("删除失败");
    }
  });
}

/*清空*/
function handleClean(): void {
  toast.confirm("确定要清空所有调度日志吗？【此操作不可逆】", "警告", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "error"
  }).then(() => {
    return cleanJobLogs();
  }).then((response: ApiResult<null>) => {
    dataTable.value?.refresh();
    toast.success(response.msg);
  }).catch((e: RequestError | "cancel") => {
    if (e !== "cancel") {
      console.error(e);
      if (!e.done) toast.error("清空失败");
    }
  });
}

/*导出excel*/
function handleExport(): void {
  toast.confirm("确定要当前查询的所有任务调度操作日志吗？", "提示", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "info"
  }).then(() => {
    selectFormModel.pageNum = null;
    selectFormModel.pageSize = null;
    selectFormModel.orderByColumn = "id";
    selectFormModel.isAsc = "asc";

    return exportJobLog(selectFormModel);
  }).then((response: ApiResult<{fileName?: string}>) => {
    if (response?.data?.fileName) {
      download(response.data.fileName);
    }
  }).catch((e: RequestError | "cancel") => {
    if (e !== "cancel") {
      console.error(e);
      if (!e.done) toast.error("导出失败");
    }
  });
}

/*选中事件*/
function handleSelectionChange(val: JobLogRecord[]): void {
  if (val) {
    dialog.isBatchRemoveDisabled = val.length <= 0;
    dialog.isBatchEditDisabled = val.length !== 1;
  }
  dialog.formData = val;
}

/*日志详情*/
function handleLogInfo(index: number, row: JobLogRecord): void {
  dialog.dialogVisible = true;
  dialog.row = row;
  dialog.title = "任务日志详细";
}

/*搜索*/
function onSearch(): void {
  dataTable.value?.refresh();
}

/*重置*/
function onRefreshSelectForm(): void {
  //恢复搜索默认信息
  resetForm(selectForm);
  onSearch();
}
</script>
<template>
  <div class="tableRow">
    <el-row class="select-list" v-permission="'monitor:job:list'">
      <el-form :inline="true" ref="selectForm" :model="selectFormModel" :label-position="'right'"
               label-width="80px">
        <el-form-item label="任务名称" prop="jobName">
          <el-input v-model="selectFormModel.jobName" placeholder="任务名称" style="width: 200px" clearable
                    @keyup.enter="onSearch" />
        </el-form-item>
        <el-form-item label="任务分组" prop="jobGroup">
          <el-select value="" v-model="selectFormModel.jobGroup" placeholder="任务分组"
                     @keyup.enter="onSearch">
            <el-option label="全部" value="" />
            <el-option label="默认" value="DEFAULT" />
            <el-option label="系统" value="SYSTEM" />
          </el-select>
        </el-form-item>
        <el-form-item label="任务状态" prop="status">
          <el-select value="" v-model="selectFormModel.status" placeholder="任务状态" style="width: 200px">
            <el-option label="全部" value="" />
            <el-option label="正常" value="0" />
            <el-option label="失败" value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="onSearch">搜索
          </el-button>
          <el-button type="warning" :icon="Refresh" @click="onRefreshSelectForm">重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-row>
    <Toolbar>
      <el-button type="danger" :icon="Delete" :disabled="dialog.isBatchRemoveDisabled" size="small" plain
                 @click="handleBatchDelete" v-permission="'monitor:job:remove'"> 删除
      </el-button>
      <el-button type="danger" :icon="Remove" size="small" @click="handleClean"
                 v-permission="'monitor:job:remove'"> 清空
      </el-button>
      <el-button type="warning" :icon="Download" size="small" plain @click="handleExport"
                 v-permission="'monitor:job:export'"> 导出
      </el-button>
    </Toolbar>
    <data-table ref="dataTable"
                :api="getJobLogList"
                :options="options"
                :columns="columns"
                :operates="operates"
                :query="selectFormModel"
                @handle-selection-change="handleSelectionChange"
    />
    <el-dialog :title="dialog.title"
               v-model="dialog.dialogVisible"
               :destroy-on-close="false"
               align-center
               width="800px">
      <el-row class="item">
        <el-col :span="12">
          <el-row>
            <el-col :span="8">
              日志序号：
            </el-col>
            <el-col :span="16">
              <span> {{ dialog.row.id }}</span>
            </el-col>
          </el-row>
        </el-col>
        <el-col :span="12">
          <el-row>
            <el-col :span="8">
              任务分组：
            </el-col>
            <el-col :span="16">
              <span v-if="dialog.row.jobGroup==='DEFAULT'"> 默认 </span>
              <span v-else-if="dialog.row.jobGroup==='SYSTEM'"> 系统 </span>
            </el-col>
          </el-row>
        </el-col>
      </el-row>
      <el-row class="item">
        <el-col :span="12">
          <el-row>
            <el-col :span="8">
              任务名称：
            </el-col>
            <el-col :span="16">
              <span> {{ dialog.row.jobName }}</span>
            </el-col>
          </el-row>
        </el-col>
        <el-col :span="12">
          <el-row>
            <el-col :span="8">
              执行时间：
            </el-col>
            <el-col :span="16">
              <span> {{ dialog.row.createdAt }}</span>
            </el-col>
          </el-row>
        </el-col>
      </el-row>
      <el-row class="item">
        <el-col :span="4">
          调用方法：
        </el-col>
        <el-col :span="20">
          <span> {{ dialog.row.invokeTarget }}</span>
        </el-col>
      </el-row>
      <el-row class="item">
        <el-col :span="4">
          日志信息：
        </el-col>
        <el-col :span="20">
          <span> {{ dialog.row.jobMessage }}</span>
        </el-col>
      </el-row>
      <el-row class="item">
        <el-col :span="4">
          执行状态：
        </el-col>
        <el-col :span="20">
          <span v-if="dialog.row.status==='0'"> 成功 </span>
          <span v-else-if="dialog.row.status==='1'"> 失败 </span>
        </el-col>
      </el-row>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialog.dialogVisible  = false" >取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>
<style scoped lang="scss">
.tableRow {
  .el-dialog__body {
    .item {
      margin-bottom: 18px;
    }
  }
}
</style>
