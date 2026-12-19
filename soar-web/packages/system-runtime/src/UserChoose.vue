<script setup lang="ts">
import DataTable from "@soar/component/dataTable/DataTable.vue";
import type {
  DataTableColumnType,
  DataTableOptionsType,
} from "@soar/component/dataTable/DataTableType";
import { Search } from "@element-plus/icons-vue";
import {
  getUserList,
  type UserListQueryParams,
  type UserPayload,
} from "@soar/core/api/user";
import { maskEmailAddress, maskPhoneNumber } from "@soar/shared/utils/mask";
import { ElTag } from "element-plus";
import type { FormInstance } from "element-plus";
import { h, reactive, ref } from "vue";

type RefreshableTableRef = {
  refresh: () => void;
};

type PaginationState = {
  pageNum: number;
  pageSize: number;
  pageArray: number[];
  total: number;
};

const emit = defineEmits<{
  choose: [users: UserPayload[]];
}>();

const selectForm = ref<FormInstance | null>(null);
const dataTable = ref<RefreshableTableRef | null>(null);

const columns: DataTableColumnType[] = [
  { label: "ID", prop: "id" },
  { label: "用户名", prop: "userName" },
  { label: "姓名", prop: "name" },
  {
    label: "部门",
    prop: "dept",
    formatter(row: UserPayload) {
      if (row?.dept?.deptName) {
        return typeof row.dept.deptName === "string" ? row.dept.deptName : "无";
      }
      return "无";
    },
  },
  {
    label: "邮箱",
    prop: "email",
    sortable: "custom",
    showOverflowTooltip: true,
    formatter(row: UserPayload) {
      return maskEmailAddress(row?.email || "");
    },
  },
  {
    label: "手机",
    prop: "phoneNumber",
    sortable: "custom",
    showOverflowTooltip: true,
    formatter(row: UserPayload) {
      return maskPhoneNumber(row?.phoneNumber || "");
    },
  },
  {
    label: "性别",
    prop: "sex",
    sortable: "custom",
    formatter(row: UserPayload) {
      if (row?.sex === "0") {
        return "男";
      }
      if (row?.sex === "1") {
        return "女";
      }
      return "保密";
    },
  },
  {
    label: "状态",
    prop: "status",
    sortable: "custom",
    render(createElement: typeof h, row: { row: UserPayload }) {
      const status = Number(row?.row?.status);
      if (status === 0) {
        return createElement(
          ElTag,
          {
            type: "success",
          },
          () => "正常"
        );
      }
      if (status === 1) {
        return createElement(
          ElTag,
          {
            type: "warning",
          },
          () => "停用"
        );
      }
      return createElement(
        ElTag,
        {
          type: "danger",
        },
        () => "未知"
      );
    },
  },
  {
    label: "备注",
    prop: "remark",
    sortable: "custom",
    showOverflowTooltip: true,
  },
];

const options: DataTableOptionsType = {
  stripe: true,
  loading: false,
  highlightCurrentRow: true,
  multipleSelect: true,
  canFetch: true,
};

const page = reactive<PaginationState>({
  pageNum: 1,
  pageSize: 10,
  pageArray: [10, 20, 50, 100],
  total: 0,
});

const selectUser = ref<UserPayload[]>([]);

const selectFormModel = reactive<Pick<UserListQueryParams, "userName">>({
  userName: "",
});

function handleSelectionTable(val: UserPayload[]): void {
  selectUser.value = val;
}

function onSearch(): void {
  dataTable.value?.refresh();
}

function onChoose(): void {
  emit("choose", selectUser.value);
}
</script>

<template>
  <div class="tableRow">
    <el-row class="select-list" v-permission="'system:user:list'">
      <el-form
        ref="selectForm"
        :inline="true"
        :label-position="'right'"
        :model="selectFormModel"
      >
        <el-form-item label="用户名" prop="userName">
          <el-input
            v-model="selectFormModel.userName"
            placeholder="用户名"
            style="width: 120px"
            clearable
            @keyup.enter="onSearch"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="onSearch">搜索</el-button>
          <el-button type="primary" :icon="Search" @click="onChoose">选择选中用户</el-button>
        </el-form-item>
      </el-form>
    </el-row>
    <data-table
      ref="dataTable"
      v-model:pagination="page"
      :api="getUserList"
      :options="options"
      :columns="columns"
      :query="selectFormModel"
      @handle-selection-change="handleSelectionTable"
    />
  </div>
</template>

<style scoped lang="scss">
a {
  color: #8c939d;

  &:hover {
    color: #b4bccc;
    text-decoration: underline;
  }
}
</style>
