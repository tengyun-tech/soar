<template>
  <div class="tableRow">
    <el-row class="select-list" v-permission="'system:msg:list'">
      <el-form
        :inline="true"
        ref="selectForm"
        :model="selectFormModel"
        :label-position="'right'"
        label-width="80px"
        class="query-form"
        @submit.prevent
      >
        <el-form-item label="消息类型" prop="type">
          <el-select v-model="selectFormModel.type" placeholder="请选择消息类型" clearable>
            <el-option
              v-for="option in optionDataType"
              :key="option.value"
              :label="option.label"
              :value="option.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input
            v-model="selectFormModel.content"
            placeholder="请输入内容"
            style="width: 200px"
            clearable
            @keyup.enter="onSearch"
          />
        </el-form-item>
        <el-form-item label="已读标志" prop="readed">
          <el-select v-model="selectFormModel.readed" placeholder="请选择" clearable>
            <el-option
              v-for="option in optionDataRead"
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
      <el-button
        type="primary"
        :icon="Plus"
        plain
        @click="handleAdd"
        v-permission="'system:msg:add'"
        size="small"
      >
        新增
      </el-button>
      <el-button
        type="danger"
        :icon="Delete"
        :disabled="pageData.isBatchRemoveDisabled"
        plain
        size="small"
        @click="handleBatchDelete"
        v-permission="'system:msg:remove'"
      >
        删除
      </el-button>
    </Toolbar>
    <data-table
      ref="dataTable"
      :options="options"
      :operates="operates"
      :api="getMsgList"
      :columns="columns"
      :query="selectFormModel"
      @handleSelectionChange="handleSelectionChange"
    />
    <system-msg-edit ref="editDlg" @refresh="onSearch"></system-msg-edit>
  </div>
</template>

<script setup lang="ts">
import Toolbar from "@soar/component/Toolbar.vue";
import DataTable from "@soar/component/dataTable/DataTable.vue";
import type { DataTableColumnType, DataTableOptionsType } from "@soar/component/dataTable/DataTableType";
import { resetForm } from "@soar/core/common/utils";
import toast from "@soar/core/common/toast";
import { getMsgList, removeMsg } from "@soar/system-api/system/msg";
import type { ApiResult } from "@soar/shared";
import { Delete, Plus, Refresh, Search } from "@element-plus/icons-vue";
import { ElTag, type FormInstance } from "element-plus";
import { h, reactive, ref } from "vue";
import type { MsgQueryParams, MsgRecord } from "@soar/system-api/system/msg";
import SystemMsgEdit from "./MsgEdit.vue";

type RefreshableTableRef = {
  refresh: () => void;
};

type MsgEditDialogRef = {
  show: (title: string, isEdit: boolean, data?: MsgRecord) => void;
};

type RequestError = {
  done?: boolean;
};

const dataTable = ref<RefreshableTableRef | null>(null);
const selectForm = ref<FormInstance | null>(null);
const editDlg = ref<MsgEditDialogRef | null>(null);

const selectFormModel = reactive<MsgQueryParams>({
  msgId: "",
  groupId: undefined,
  type: "",
  sender: "",
  receiver: "",
  content: "",
  readed: undefined,
});

const columns: DataTableColumnType[] = [
  { label: "ID", prop: "id", width: "50px" },
  { label: "消息分组", prop: "groupId", show: false },
  {
    label: "消息类型",
    prop: "type",
    align: "center",
    formatter: (row: MsgRecord) => {
      if (row.type == "1") {
        return "文本";
      }
      if (row.type == "2") {
        return "文件";
      }
      return row.type || "";
    },
  },
  { label: "发送人", prop: "sender", formatter: (row: MsgRecord) => row.senderName || "系统消息" },
  { label: "接收人", prop: "receiverName" },
  { label: "内容", prop: "content", useHtml: true },
  { label: "回复对象", prop: "replyTo", show: false },
  { label: "@对象", prop: "atUser", show: false },
  {
    label: "已读标志",
    prop: "readed",
    align: "center",
    render: (createElement: typeof h, data: { row: MsgRecord }) => {
      if (Number(data.row.readed) > 0) {
        return createElement(ElTag, { type: "info" }, () => "已读");
      }
      return createElement(ElTag, { type: "warning" }, () => "未读");
    },
  },
];

const optionDataType = [
  { value: "1", label: "文本" },
  { value: "2", label: "文件" },
];
const optionDataRead = [
  { value: 0, label: "未读" },
  { value: 1, label: "已读" },
];

const options: DataTableOptionsType = {
  stripe: true,
  loading: false,
  highlightCurrentRow: true,
  multipleSelect: true,
  toolbartype: "notgroup",
  defaultSort: {
    prop: "updatedAt",
    order: "desc",
  },
};

const operates = {
  title: "操作",
  width: "auto",
  fixed: "right",
  list: [
    {
      label: "删除",
      type: "danger",
      icon: Delete,
      plain: true,
      disabled: () => false,
      permission: "system:msg:remove",
      method: (index: number, row: MsgRecord) => {
        handleDelete(index, row);
      },
    },
  ],
};

const pageData = reactive<{
  isBatchEditDisabled: boolean;
  isBatchRemoveDisabled: boolean;
  formData: MsgRecord[];
}>({
  isBatchEditDisabled: true,
  isBatchRemoveDisabled: true,
  formData: [],
});

function handleAdd() {
  editDlg.value?.show("发送系统消息", false);
}

function handleDelete(index: number, row: MsgRecord) {
  toast
    .confirm("确定要删除该系统消息？", "警告", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    })
    .then(() => {
      return removeMsg([Number(row.id)]);
    })
    .then((response: ApiResult<null>) => {
      dataTable.value?.refresh();
      toast.success(response.msg);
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
    .confirm("确定要删除选定系统消息？", "警告", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    })
    .then(() => {
      const ids = pageData.formData.map((item: MsgRecord) => Number(item.id));
      return removeMsg(ids);
    })
    .then((response: ApiResult<null>) => {
      dataTable.value?.refresh();
      toast.success(response.msg);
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

function handleSelectionChange(val: MsgRecord[]): void {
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
