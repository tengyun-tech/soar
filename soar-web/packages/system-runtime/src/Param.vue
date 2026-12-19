<script setup lang="ts">
import Toolbar from "@soar/component/Toolbar.vue";
import DataTable from "@soar/component/dataTable/DataTable.vue";
import {
  addConfig,
  checkConfigKeyUnique,
  type ConfigQueryParams,
  type ConfigRecord,
  exportConfig,
  getConfigList,
  removeConfig,
  updateConfig,
} from "@soar/core/api/config";
import { h, nextTick, reactive, ref } from "vue";
import {
  Delete,
  Download,
  Edit,
  Plus,
  Refresh,
  Search,
} from "@element-plus/icons-vue";
import { download, resetForm, validateClear } from "@soar/core/common/utils";
import toast from "@soar/core/common/toast";
import type { ApiResult } from "@soar/shared";
import type {
  DataTableColumnType,
  DataTableOptionsType,
} from "@soar/component/dataTable/DataTableType";
import { ElForm } from "element-plus";
import type { FormInstance, FormRules } from "element-plus";

type RefreshableTableRef = {
  refresh: () => void;
};

type RequestError = {
  done?: boolean;
};

type ValidationCallback = (error?: Error) => void;

const dataTable = ref<RefreshableTableRef | null>(null);
const selectForm = ref<FormInstance | null>(null);
const configForm = ref<FormInstance | null>(null);
/*搜索框*/
const selectFormModel = reactive<ConfigQueryParams>({
  configName: "",
  configKey: "",
  configType: "",
  pageNum: null,
  pageSize: null,
  orderByColumn: "id",
  isAsc: "asc",
});
/*列信息*/
const columns: DataTableColumnType[] = [
  { label: "No.", type: "index", width: "50px" },
  { label: "参数名称", prop: "name", showOverflowTooltip: true },
  { label: "参数键名", prop: "code", showOverflowTooltip: true },
  { label: "参数键值", prop: "value", showOverflowTooltip: true },
  {
    label: "内置",
    prop: "isBuiltin",
    width: "80px",
    align: "center",
    render: function (createElement: typeof h, row: { row: ConfigRecord }) {
      if (row && row.row && row.row.isBuiltin) {
        return createElement("span", ["是"]);
      } else {
        return createElement("span", ["否"]);
      }
    },
  },
  { label: "备注", prop: "remark", showOverflowTooltip: true },
  { label: "创建者", prop: "createdBy", show: false },
  {
    label: "更新时间",
    prop: "updateAt",
    width: 160,
    showOverflowTooltip: true,
  },
];

// table 的参数
const options: DataTableOptionsType = {
  stripe: true, // 是否为斑马纹 table
  loading: false, // 是否添加表格loading加载动画
  highlightCurrentRow: true, // 是否支持当前行高亮显示
  multipleSelect: true, // 是否支持列表项选中功能
  defaultSort: {
    prop: "id",
    order: "desc",
  },
};
/*操作栏*/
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
      disabled: (index: number, row: ConfigRecord) => {
        return false;
      },
      permission: "system:param:edit",
      method: (index: number, row: ConfigRecord) => {
        handleEdit(index, row);
      },
    },
    {
      label: "删除",
      type: "danger",
      icon: Delete,
      plain: true,
      disabled: (index: number, row: ConfigRecord) => {
        return false;
      },
      permission: "system:param:remove",
      method: (index: number, row: ConfigRecord) => {
        handleDelete(index, row);
      },
    },
  ],
};
const dialog = reactive<{
  dialogFormVisible: boolean;
  title: string;
  isEdit: boolean;
  isBatchEditDisabled: boolean;
  isBatchRemoveDisabled: boolean;
  formData: ConfigRecord[];
}>({
  dialogFormVisible: false,
  title: "对话框",
  isEdit: false,
  isBatchEditDisabled: true,
  isBatchRemoveDisabled: true,
  formData: [],
});

const paramModel = reactive<ConfigRecord>({
  id: undefined,
  configName: "",
  configKey: "",
  configValue: "",
  configType: false,
  remark: "",
});

/*验证参数key是否唯一*/
function validateConfigKeyUnique(
  rule: unknown,
  value: string,
  callback: ValidationCallback,
): void {
  checkConfigKeyUnique({
    configKey: value,
    id: paramModel.id,
  })
    .then((res: ApiResult<string>) => {
      if (res.data && res.data === "0") {
        callback();
      } else {
        callback(new Error("参数键名已经存在"));
      }
    })
    .catch((err: RequestError) => {
      console.log(err);
      callback(new Error("参数键名已经存在"));
    });
}

const paramFormRules: FormRules<typeof paramModel> = {
  configName: [
    {
      required: true,
      message: "参数名称不能为空",
      trigger: ["blur", "change"],
    },
  ],
  configKey: [
    {
      required: true,
      message: "参数键名不能为空",
      trigger: ["blur", "change"],
    },
    // { validator: validateConfigKeyUnique, trigger: "blur" }
  ],
  configValue: [
    {
      required: true,
      message: "参数键值不能为空",
      trigger: ["blur", "change"],
    },
  ],
};

/*新增*/
function handleAdd() {
  dialog.title = "新增参数配置";
  dialog.isEdit = false;
  dialog.dialogFormVisible = true;
  validateClear(configForm.value as unknown as typeof ElForm);
}

/*编辑*/
function handleEdit(index: number, row: ConfigRecord | null) {
  dialog.title = "编辑参数配置";
  dialog.isEdit = true;

  Object.assign(paramModel, row || dialog.formData[0]);
  dialog.dialogFormVisible = true;
}

/*删除*/
function handleDelete(index: number, row: ConfigRecord) {
  toast
    .confirm("确定要删除该参数配置？", "警告", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    })
    .then(() => {
      return removeConfig({ ids: [Number(row.id)] });
    })
    .then((response: ApiResult<null>) => {
      dataTable.value?.refresh();
      toast.success(response.msg);
    })
    .catch((e: RequestError | "cancel") => {
      if (e !== "cancel") {
        console.error(e);
        if (!e.done) toast.error("删除失败");
      }
    });
}

/*批量删除*/
function handleBatchDelete() {
  //删除
  toast
    .confirm("确定要删除选定参数配置？", "警告", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning",
    })
    .then(() => {
      const ids = dialog.formData.map((item: ConfigRecord) => Number(item.id));
      return removeConfig({ ids });
    })
    .then((response: ApiResult<null>) => {
      dataTable.value?.refresh();
      toast.success(response.msg);
    })
    .catch((e: RequestError | "cancel") => {
      if (e !== "cancel") {
        console.error(e);
        if (!e.done) toast.error("删除失败");
      }
    });
}

function submitForm(): void {
  configForm.value?.validate((valid: boolean) => {
    if (valid) {
      if (dialog.isEdit) {
        //编辑
        updateConfig(paramModel)
          .then((response: ApiResult<null>) => {
            dataTable.value?.refresh();
            reset();
            dialog.dialogFormVisible = false;
            toast.success(response.msg);
          })
          .catch((e: RequestError) => {
            console.error(e);
            if (!e.done) toast.error("保存数据失败");
          });
      } else {
        //新增
        addConfig(paramModel)
          .then((response: ApiResult<null>) => {
            dataTable.value?.refresh();
            reset();
            dialog.dialogFormVisible = false;
            toast.success(response.msg);
          })
          .catch((e: RequestError) => {
            console.error(e);
            if (!e.done) toast.error("保存数据失败");
          });
      }
    }
  });
}

/*选中事件*/
function handleSelectionChange(val: ConfigRecord[]): void {
  if (val) {
    dialog.isBatchRemoveDisabled = val.length <= 0;
    dialog.isBatchEditDisabled = val.length !== 1;
  }
  dialog.formData = val;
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

/*重置表单*/
function reset(): void {
  Object.assign(paramModel, {
    id: undefined,
    configName: "",
    configKey: "",
    configValue: "",
    configType: false,
    remark: "",
  });
}

/*关闭对话框*/
function closeDialog() {
  nextTick(() => {
    reset();
  });
}

/*导出excel*/
function handleExport(): void {
  toast
    .confirm("确定要导出当前查询的所有参数信息吗？", "提示", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "info",
    })
    .then(() => {
      selectFormModel.pageNum = null;
      selectFormModel.pageSize = null;
      selectFormModel.orderByColumn = "id";
      selectFormModel.isAsc = "asc";

      return exportConfig(selectFormModel);
    })
    .then((response: ApiResult<{ fileName?: string }>) => {
      if (response?.data?.fileName) {
        download(response.data.fileName);
      }
    })
    .catch((e: RequestError | "cancel") => {
      if (e !== "cancel") {
        console.error(e);
        if (!e.done) toast.error("导出失败");
      }
    });
}
</script>
<template>
  <div class="tableRow">
    <el-row class="select-list" v-permission="'system:param:list'">
      <el-form
        :inline="true"
        ref="selectForm"
        :model="selectFormModel"
        :label-position="'right'"
        label-width="80px"
        @submit.prevent
      >
        <el-form-item label="参数名称" prop="configName">
          <el-input
            v-model="selectFormModel.configName"
            placeholder="参数名称"
            style="width: 150px"
            clearable
            @keyup.enter="onSearch"
          />
        </el-form-item>
        <el-form-item label="参数键名" prop="configKey">
          <el-input
            v-model="selectFormModel.configKey"
            placeholder="参数键名"
            style="width: 150px"
            clearable
            @keyup.enter="onSearch"
          />
        </el-form-item>
        <el-form-item label="系统内置" prop="configType">
          <el-select
            value=""
            v-model="selectFormModel.configType"
            style="width: 80px"
          >
            <el-option label="否" value="false" />
            <el-option label="是" value="true" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="onSearch"
            >搜索
          </el-button>
          <el-button type="warning" :icon="Refresh" @click="onRefreshSelectForm"
            >重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-row>
    <Toolbar>
      <el-button
        type="primary"
        :icon="Plus"
        plain
        @click="handleAdd"
        size="small"
        v-permission="'system:param:add'"
      >
        新增
      </el-button>
      <el-button
        type="info"
        :icon="Edit"
        :disabled="dialog.isBatchEditDisabled"
        plain
        size="small"
        @click="
          () => {
            handleEdit(0, null);
          }
        "
        v-permission="'system:param:edit'"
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
        v-permission="'system:param:remove'"
      >
        删除
      </el-button>
      <el-button
        type="warning"
        :icon="Download"
        plain
        @click="handleExport"
        size="small"
        v-permission="'system:param:export'"
      >
        导出
      </el-button>
    </Toolbar>
    <data-table
      ref="dataTable"
      :options="options"
      :operates="operates"
      :api="getConfigList"
      :columns="columns"
      :query="selectFormModel"
      @handle-selection-change="handleSelectionChange"
    />

    <el-dialog
      :title="dialog.title"
      v-model="dialog.dialogFormVisible"
      @close="closeDialog"
      :destroy-on-close="false"
      width="600px"
      align-center
    >
      <el-form
        :model="paramModel"
        ref="configForm"
        label-width="100px"
        :rules="paramFormRules"
      >
        <el-form-item label="参数名称" prop="name">
          <el-input
            v-model="paramModel.name"
            :disabled="paramModel.type"
            placeholder="参数名称"
          />
        </el-form-item>
        <el-form-item label="参数键名" prop="code">
          <el-input
            v-model="paramModel.code"
            :disabled="paramModel.type"
            placeholder="参数键名"
          />
        </el-form-item>
        <el-form-item label="参数键值" prop="value">
          <el-input v-model="paramModel.value" placeholder="参数键值" />
        </el-form-item>
        <el-form-item label="系统内置" prop="type">
          <el-switch
            v-model="paramModel.type"
            :disabled="paramModel.type"
            active-color="#13ce66"
            inactive-color="#ff4949"
            active-text="是"
            inactive-text="否"
          />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input
            v-model="paramModel.remark"
            placeholder="备注"
            type="textarea"
            :autosize="{ minRows: 2 }"
            maxlength="500"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">确 定</el-button
          ><el-button @click="dialog.dialogFormVisible = false"
            >取 消</el-button
          >
        </div>
      </template>
    </el-dialog>
  </div>
</template>
<style scoped lang="scss"></style>
