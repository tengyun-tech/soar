<template>
  <div class="tableRow">
    <el-row class="select-list" v-permission="'monitor:job:list'">
      <el-form
        ref="selectForm"
        :inline="true"
        :model="selectFormModel"
        :label-position="'right'"
        label-width="80px"
      >
        <el-form-item label="缓存名称" prop="name">
          <el-input
            v-model="selectFormModel.name"
            placeholder="缓存名称"
            style="width: 200px"
            clearable
            @keyup.enter="onSearch"
          />
        </el-form-item>
        <el-form-item label="类型" prop="type">
          <el-select v-model="selectFormModel.type" value="" placeholder="类型" @keyup.enter="onSearch">
            <el-option label="默认" value="0" />
            <el-option label="业务数据" value="1" />
            <el-option label="其它数据" value="2" />
            <el-option label="自动更新" value="3" />
            <el-option label="账号信息" value="4" />
            <el-option label="登录鉴权" value="5" />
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
        type="success"
        :icon="Refresh"
        :disabled="pageData.isBatchRefreshDisabled"
        plain
        size="small"
        @click="() => { handleRefresh(0, null); }"
        v-permission="'system:cache:refresh'"
      >
        刷新
      </el-button>
      <el-button
        type="danger"
        :icon="Delete"
        :disabled="pageData.isBatchRemoveDisabled"
        plain
        size="small"
        @click="handleBatchDelete"
        v-permission="'system:cache:remove'"
      >
        删除
      </el-button>
    </Toolbar>
    <data-table
      ref="dataTable"
      :api="getCacheList"
      :options="options"
      :columns="columns"
      :operates="operates"
      :query="selectFormModel"
      @handle-selection-change="handleSelectionChange"
    />
    <system-cache-edit ref="editDlg" />
  </div>
</template>

<script setup lang="ts">
import Toolbar from "@soar/component/Toolbar.vue";
import DataTable from "@soar/component/dataTable/DataTable.vue";
import type {
  DataTableColumnType,
  DataTableOptionsType,
} from "@soar/component/dataTable/DataTableType";
import toast from "@soar/core/common/toast";
import { getCacheList, refreshCache, removeCache, type CacheListQueryParams, type CacheRecord } from "@soar/system-api/system/cache";
import type { ApiResult } from "@soar/shared";
import { Delete, Refresh, Search } from "@element-plus/icons-vue";
import { ElTag, type FormInstance } from "element-plus";
import { h, reactive, ref } from "vue";
import SystemCacheEdit from "./CacheEdit.vue";

type RefreshableTableRef = {
  refresh: () => void;
};

type CacheEditDialogRef = {
  show: (data?: CacheRecord) => void;
};

type ResettableFormRef = FormInstance & {
  resetFields: () => void;
};

type RequestError = {
  done?: boolean;
};

const dataTable = ref<RefreshableTableRef | null>(null);
const selectForm = ref<ResettableFormRef | null>(null);
const editDlg = ref<CacheEditDialogRef | null>(null);

const selectFormModel = reactive<CacheListQueryParams>({
  type: "0",
  name: "",
  pageNum: null,
  pageSize: null,
  orderByColumn: "",
  isAsc: "",
});

const pageData = reactive<{
  isBatchRefreshDisabled: boolean;
  isBatchRemoveDisabled: boolean;
  formData: CacheRecord[];
}>({
  isBatchRefreshDisabled: true,
  isBatchRemoveDisabled: true,
  formData: [],
});

const columns: DataTableColumnType[] = [
  { label: "序号", type: "index", sortable: false, width: 80, align: "center" },
  { label: "名称", prop: "name", sortable: false, width: 200 },
  {
    label: "KEY",
    prop: "key",
    sortable: false,
    render: (createElement: typeof h, context: { index: number; row: CacheRecord }) => {
      return createElement(
        "a",
        {
          onclick: () => {
            handleDetail(context.index, context.row);
          },
        },
        context.row.key
      );
    },
  },
  {
    label: "类型",
    prop: "type",
    sortable: false,
    align: "center",
    render(createElement: typeof h, row: { row: CacheRecord }) {
      if (row?.row?.type === "0") {
        return createElement(ElTag, { type: "info" }, () => "默认");
      }
      if (row?.row?.type === "1") {
        return createElement(ElTag, { type: "primary" }, () => "业务数据");
      }
      if (row?.row?.type === "2") {
        return createElement(ElTag, { type: "info" }, () => "其它数据");
      }
      if (row?.row?.type === "3") {
        return createElement(ElTag, { type: "warning" }, () => "自动更新");
      }
      if (row?.row?.type === "4") {
        return createElement(ElTag, { type: "success" }, () => "账号信息");
      }
      if (row?.row?.type === "5") {
        return createElement(ElTag, { type: "danger" }, () => "登录鉴权");
      }
      return createElement(ElTag, { type: "info" }, () => row.row.type);
    },
  },
  { label: "过期时间", prop: "expire", sortable: false, width: 180 },
];

const options = reactive<DataTableOptionsType>({
  stripe: true,
  loading: false,
  highlightCurrentRow: true,
  multipleSelect: true,
});

const operates = {
  width: "auto",
  fixed: "right",
  list: [
    {
      label: "删除",
      type: "danger",
      icon: Delete,
      plain: true,
      disabled: () => false,
      permission: "system:cache:remove",
      method: (index: number, row: CacheRecord) => {
        handleDelete(index, row);
      },
    },
    {
      label: "刷新",
      type: "success",
      icon: Refresh,
      plain: true,
      disabled: (index: number, row: CacheRecord) => {
        return row.type !== "1";
      },
      permission: "system:cache:refresh",
      method: (index: number, row: CacheRecord) => {
        handleRefresh(index, row);
      },
    },
  ],
};

function handleRefresh(index: number, row: CacheRecord | null) {
  toast
    .confirm("确定要删除选定缓存吗？", "警告", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    })
    .then(() => {
      if (row) {
        return row.type === "1" ? refreshCache(row.key) : Promise.resolve({ msg: "无需刷新" } as ApiResult<CacheRecord>);
      }
      return Promise.all(pageData.formData.filter((item: CacheRecord) => item.type === "1").map((item: CacheRecord) => refreshCache(item.key))).then(
        (responses) => responses[0] || ({ msg: "刷新成功" } as ApiResult<CacheRecord>)
      );
    })
    .then((response: ApiResult<CacheRecord>) => {
      setTimeout(() => {
        dataTable.value?.refresh();
      }, 1000);
      toast.success(response.msg || "刷新成功");
    })
    .catch((e: RequestError | "cancel") => {
      if (e !== "cancel") {
        console.error(e);
        if (!e.done) {
          toast.error("刷新操作出现异常");
        }
      }
    });
}

function handleBatchDelete() {
  toast
    .confirm("确定要删除选定缓存吗？", "警告", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    })
    .then(() => {
      return Promise.all(pageData.formData.map((item: CacheRecord) => removeCache(item.key)));
    })
    .then((responses: Array<ApiResult<null>>) => {
      dataTable.value?.refresh();
      toast.success(responses[0]?.msg || "删除成功");
    })
    .catch((e: RequestError | "cancel") => {
      if (e !== "cancel") {
        console.error(e);
        if (!e.done) {
          toast.error("删除操作出现异常");
        }
      }
    });
}

function handleDelete(index: number, row: CacheRecord) {
  toast
    .confirm("确定要删除该缓存吗？", "警告", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    })
    .then(() => {
      return removeCache(row.key);
    })
    .then((response: ApiResult<null>) => {
      dataTable.value?.refresh();
      toast.success(response.msg || "删除成功");
    })
    .catch((e: RequestError | "cancel") => {
      if (e !== "cancel") {
        console.error(e);
        if (!e.done) {
          toast.error("删除操作出现异常");
        }
      }
    });
}

function handleDetail(index: number, row: CacheRecord) {
  editDlg.value?.show(row);
}

function onSearch(): void {
  dataTable.value?.refresh();
}

function onRefreshSelectForm(): void {
  selectForm.value?.resetFields();
  onSearch();
}

function handleSelectionChange(val: CacheRecord[]): void {
  if (val) {
    pageData.isBatchRemoveDisabled = val.length <= 0;
    pageData.isBatchRefreshDisabled = true;
    for (let i = 0; i < val.length; i++) {
      if (val[i].type === "1") {
        pageData.isBatchRefreshDisabled = false;
        break;
      }
    }
  }
  pageData.formData = val;
}
</script>

<style scoped lang="scss">
.tableRow {
  .el-dialog__body {
    .item {
      margin-bottom: 18px;
    }
  }
}
</style>
