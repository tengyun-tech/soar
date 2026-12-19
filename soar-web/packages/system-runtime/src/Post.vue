<script setup lang="ts">
import Toolbar from "@soar/component/Toolbar.vue";
import DataTable from "@soar/component/dataTable/DataTable.vue";
import type { DataTableColumnType, DataTableOptionsType } from "@soar/component/dataTable/DataTableType";
import toast from "@soar/core/common/toast";
import { download, resetForm, validateForm } from "@soar/core/common/utils";
import {
  addPost,
  checkPostCodeUnique,
  checkPostNameUnique,
  exportPost,
  getPostList,
  removePost,
  updatePost,
  type PostQueryParams,
  type PostRecord,
} from "@soar/system-api/system/post";
import type { ApiResult } from "@soar/shared";
import { Delete, Download, Edit, Plus, Refresh, Search } from "@element-plus/icons-vue";
import { ElForm, ElTag } from "element-plus";
import type { FormInstance, FormRules } from "element-plus";
import { h, nextTick, reactive, ref } from "vue";

type RefreshableTableRef = {
  refresh: () => void;
};

type RequestError = {
  done?: boolean;
  data?: unknown;
};

const dataTable = ref<RefreshableTableRef | null>(null);
const selectForm = ref<FormInstance>();
const postForm = ref<FormInstance | null>(null);

const selectFormModel = reactive<PostQueryParams>({
  postName: "",
  postCode: "",
  status: "",
  pageNum: null,
  pageSize: null,
  orderByColumn: "id",
  isAsc: "asc",
});

const columns: DataTableColumnType[] = [
  { label: "岗位编号", prop: "id", align: "center" },
  { label: "岗位编码", prop: "postCode", align: "center" },
  { label: "岗位名称", prop: "postName", align: "center" },
  { label: "显示顺序", prop: "postSort", align: "center" },
  {
    label: "状态",
    prop: "status",
    align: "center",
    render: (createElement: typeof h, row: { row: PostRecord }) => {
      if (row?.row?.status === "0") {
        return createElement(ElTag, { type: "success" }, ["正常"]);
      }
      if (row?.row?.status === "1") {
        return createElement(ElTag, { type: "warning" }, ["停用"]);
      }
      return createElement(ElTag, { type: "danger" }, ["未知"]);
    },
  },
  { label: "创建时间", prop: "createdAt", width: 160, align: "center", showOverflowTooltip: true },
  { label: "备注", prop: "remark", showOverflowTooltip: true },
];

const dialog = reactive<{
  dialogFormVisible: boolean;
  title: string;
  isEdit: boolean;
  isBatchEditDisabled: boolean;
  isBatchRemoveDisabled: boolean;
  formData: PostRecord[];
}>({
  dialogFormVisible: false,
  title: "对话框",
  isEdit: false,
  isBatchEditDisabled: true,
  isBatchRemoveDisabled: true,
  formData: [],
});

const postModel = reactive<PostRecord>({
  postCode: "",
  postName: "",
  postSort: "",
  id: undefined,
  status: "0",
  remark: "",
});

const postFormRules: FormRules<typeof postModel> = {
  postName: [
    { required: true, message: "岗位名称不能为空", trigger: ["blur", "change"] },
    { validator: validatePostNameUnique, trigger: "blur" },
  ],
  postCode: [
    { required: true, message: "岗位编码不能为空", trigger: ["blur", "change"] },
    { validator: validatePostCodeUnique, trigger: "blur" },
  ],
};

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
      label: "编辑",
      type: "warning",
      icon: Edit,
      plain: true,
      disabled: () => false,
      permission: "system:post:edit",
      method: (index: number, row: PostRecord) => {
        handleEdit(index, row);
      },
    },
    {
      label: "删除",
      type: "danger",
      icon: Delete,
      plain: true,
      disabled: () => false,
      permission: "system:post:remove",
      method: (index: number, row: PostRecord) => {
        handleDelete(index, row);
      },
    },
  ],
};

function validatePostNameUnique(rule: unknown, value: string, callback: (error?: Error) => void) {
  checkPostNameUnique({
    postName: value,
    id: postModel.id,
  }).then((res: ApiResult<boolean>) => {
    if (res.data === true) {
      callback();
    } else {
      callback(new Error("岗位名称已经存在"));
    }
  }).catch((err: unknown) => {
    console.log(err);
    callback(new Error("岗位名称已经存在"));
  });
}

function validatePostCodeUnique(rule: unknown, value: string, callback: (error?: Error) => void) {
  checkPostCodeUnique({
    postCode: value,
    id: postModel.id,
  }).then((res: ApiResult<boolean>) => {
    if (res.data === true) {
      callback();
    } else {
      callback(new Error("岗位编码已经存在"));
    }
  }).catch((err: unknown) => {
    console.log(err);
    callback(new Error("岗位编码已经存在"));
  });
}

function handleAdd(): void {
  dialog.title = "新增岗位";
  dialog.isEdit = false;
  dialog.dialogFormVisible = true;
}

function handleEdit(index: number, row: PostRecord | null): void {
  const postItem = row ?? dialog.formData[0];
  if (!postItem) {
    return;
  }
  Object.assign(postModel, postItem);
  dialog.title = "编辑岗位";
  dialog.isEdit = true;
  dialog.dialogFormVisible = true;
}

function handleBatchDelete() {
  toast.confirm("确定要删除选定岗位吗？", "警告", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning",
  }).then(() => {
    const ids = dialog.formData.map((item) => item.id).filter((id): id is number => typeof id === "number");
    return removePost({ ids });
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

function handleDelete(index: number, row: PostRecord) {
  if (typeof row.id !== "number") {
    return;
  }
  toast.confirm("确定要删除该岗位吗？", "警告", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning",
  }).then(() => {
    return removePost({ ids: [row.id as number] });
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

function handleExport(): void {
  toast.confirm("确定要导出当前查询的所有岗位信息吗？", "提示", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "info",
  }).then(() => {
    selectFormModel.pageNum = null;
    selectFormModel.pageSize = null;
    selectFormModel.orderByColumn = "id";
    selectFormModel.isAsc = "asc";

    return exportPost(selectFormModel);
  }).then((response: ApiResult<{ fileName?: string }>) => {
    if (response.data?.fileName) {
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

function submitForm(): void {
  postForm.value?.validate((valid: boolean) => {
    if (!valid) {
      return;
    }
    if (dialog.isEdit) {
      updatePost(postModel).then((response: ApiResult<null>) => {
        dataTable.value?.refresh();
        reset();
        dialog.dialogFormVisible = false;
        toast.success(response.msg);
      }).catch((e: RequestError) => {
        console.error(e);
        validateForm(e.data as any, postForm.value as unknown as typeof ElForm, postFormRules);
      });
      return;
    }
    addPost(postModel).then((response: ApiResult<null>) => {
      dataTable.value?.refresh();
      reset();
      dialog.dialogFormVisible = false;
      toast.success(response.msg);
    }).catch((e: RequestError) => {
      console.error(e);
      validateForm(e.data as any, postForm.value as unknown as typeof ElForm, postFormRules);
    });
  });
}

function onSearch(): void {
  dataTable.value?.refresh();
}

function onRefreshSelectForm(): void {
  resetForm(selectForm);
  onSearch();
}

function handleSelectionChange(val: PostRecord[]): void {
  if (val) {
    dialog.isBatchRemoveDisabled = val.length <= 0;
    dialog.isBatchEditDisabled = val.length !== 1;
  }
  dialog.formData = val;
}

function reset(): void {
  Object.assign(postModel, {
    postCode: "",
    postName: "",
    postSort: "",
    id: undefined,
    status: "0",
    remark: "",
  });
}

function closeDialog(): void {
  nextTick(() => {
    reset();
  });
}
</script>

<template>
  <div class="tableRow">
    <el-row class="select-list" v-permission="'system:post:list'">
      <el-form :inline="true" ref="selectForm" :model="selectFormModel" :label-position="'right'" label-width="80px">
        <el-form-item label="岗位名称" prop="postName">
          <el-input
            v-model="selectFormModel.postName"
            placeholder="岗位名称"
            style="width: 200px"
            clearable
            @keyup.enter="onSearch"
          />
        </el-form-item>
        <el-form-item label="岗位编码" prop="postCode">
          <el-input
            v-model="selectFormModel.postCode"
            placeholder="岗位编码"
            style="width: 200px"
            clearable
            @keyup.enter="onSearch"
          />
        </el-form-item>
        <el-form-item label="岗位状态" prop="status">
          <el-select value="" v-model="selectFormModel.status" placeholder="岗位状态" style="width: 200px">
            <el-option label="正常" value="0" />
            <el-option label="停用" value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="onSearch">搜索</el-button>
          <el-button type="warning" :icon="Refresh" @click="onRefreshSelectForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-row>
    <Toolbar>
      <el-button type="primary" :icon="Plus" plain @click="handleAdd" size="small" v-permission="'system:post:add'">
        新增
      </el-button>
      <el-button
        type="info"
        :icon="Edit"
        :disabled="dialog.isBatchEditDisabled"
        plain
        size="small"
        @click="() => handleEdit(0, null)"
        v-permission="'system:post:edit'"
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
        v-permission="'system:post:remove'"
      >
        删除
      </el-button>
      <el-button type="warning" :icon="Download" plain @click="handleExport" size="small" v-permission="'system:post:export'">
        导出
      </el-button>
    </Toolbar>
    <data-table
      ref="dataTable"
      :api="getPostList"
      :options="options"
      :columns="columns"
      :operates="operates"
      :query="selectFormModel"
      @handle-selection-change="handleSelectionChange"
    />

    <el-dialog
      :title="dialog.title"
      v-model="dialog.dialogFormVisible"
      :destroy-on-close="false"
      @close="closeDialog"
      align-center
      width="600px"
    >
      <el-form :model="postModel" ref="postForm" label-width="100px" :rules="postFormRules">
        <el-form-item label="岗位名称" prop="postName">
          <el-input v-model="postModel.postName" placeholder="岗位名称" />
        </el-form-item>
        <el-form-item label="岗位编码" prop="postCode">
          <el-input v-model="postModel.postCode" placeholder="岗位编码" />
        </el-form-item>
        <el-form-item label="显示排序" prop="orderNum">
          <el-input-number v-model="postModel.postSort" value="1" :min="1" label="显示顺序" />
        </el-form-item>
        <el-form-item label="岗位状态">
          <el-switch
            v-model="postModel.status"
            active-color="#13ce66"
            inactive-color="#ff4949"
            active-text="正常"
            inactive-text="停用"
            active-value="0"
            inactive-value="1"
          />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="postModel.remark" placeholder="备注" maxlength="100" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="dialog.dialogFormVisible = false">取 消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>
