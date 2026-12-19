<script setup lang="ts">
import DeptTreeSelect from "@soar/component/DeptTreeSelect.vue";
import OrgSelect from "@soar/component/OrgSelect.vue";
import Toolbar from "@soar/component/Toolbar.vue";
import type { DataTableColumnType } from "@soar/component/dataTable/DataTableType";
import TreeTable from "@soar/component/treeTable/index.vue";
import toast from "@soar/core/common/toast";
import { resetForm, validateForm } from "@soar/core/common/utils";
import {
  addDept,
  checkDeptCodeUnique,
  checkDeptNameUnique,
  deptTreeSelectDataByUser,
  getDeptTreeTableData,
  removeDept,
  updateDept,
  type DeptPayload,
  type DeptTreeNode,
  type DeptTreeTableQueryParams,
} from "@soar/core/api/dept";
import type { ApiResult } from "@soar/shared";
import { Delete, Edit, Plus, Refresh, Search, Switch } from "@element-plus/icons-vue";
import { ElForm, ElTag } from "element-plus";
import type { FormInstance, FormRules } from "element-plus";
import { h, nextTick, reactive, ref } from "vue";

type DeptFormModel = DeptPayload & {
  id: number | null;
  orgId: number | string | null;
  parentId: string;
  deptCode: string;
  status: number;
};

type DeptQueryModel = DeptTreeTableQueryParams & {
  orgId: string | number | null;
  deptId: string;
  status: string;
};

type RequestError = {
  data?: { msg?: string };
  done?: boolean;
};

const deptForm = ref<FormInstance | null>(null);
const data = reactive<DeptPayload[]>([]);
const selectForm = ref<FormInstance | null>(null);

const selectFormModel = reactive<DeptQueryModel>({
  orgId: "",
  deptId: "",
  deptName: "",
  status: "",
});

const columns: DataTableColumnType[] = [
  {
    label: "机构",
    prop: "orgName",
    showOverflowTooltip: true,
  },
  {
    label: "部门名称",
    width: "240px",
    align: "left",
    prop: "deptName",
    showOverflowTooltip: true,
  },
  {
    label: "部门编码",
    prop: "deptCode",
    showOverflowTooltip: true,
  },
  {
    label: "状态",
    prop: "status",
    align: "center",
    render: (createElement: typeof h, row: { row: DeptPayload }) => {
      if (row?.row?.delFlag == 1) {
        return createElement(ElTag, { type: "danger" }, ["已删除"]);
      }
      if (row?.row?.status === 0) {
        return createElement(ElTag, { type: "success" }, ["正常"]);
      }
      if (row?.row?.status === 1) {
        return createElement(ElTag, { type: "warning" }, ["停用"]);
      }
      return createElement(ElTag, { type: "danger" }, ["未知"]);
    },
  },
  {
    label: "排序",
    prop: "orderNum",
    align: "center",
  },
  {
    label: "创建时间",
    prop: "createdAt",
    align: "center",
    sortable: "custom",
    width: 160,
    show: false,
    showOverflowTooltip: true,
  },
];

const operates = {
  width: 200,
  fixed: "right",
  list: [
    {
      label: "编辑",
      type: "warning",
      icon: Edit,
      plain: true,
      show: (index: number, row: DeptPayload) => {
        return row.delFlag == "0";
      },
      disabled: () => false,
      permission: "system:menu:edit",
      method: (index: number, row: DeptPayload) => {
        handleEdit(index, row);
      },
    },
    {
      label: "删除",
      type: "danger",
      icon: Delete,
      plain: true,
      disabled: () => false,
      permission: "system:menu:remove",
      method: (index: number, row: DeptPayload) => {
        handleDelete(index, row);
      },
    },
    {
      label: "恢复",
      type: "success",
      icon: Refresh,
      plain: true,
      show: (index: number, row: DeptPayload) => {
        return row.delFlag == "1";
      },
      disabled: (index: number, row: DeptPayload) => {
        return row && row.id === 1;
      },
      permission: "system:user:edit",
      method: (index: number, row: DeptPayload) => {
        handleRestore(index, row);
      },
    },
  ],
};

const deptModel = reactive<DeptFormModel>({
  id: 0,
  orgId: null,
  parentId: "",
  deptName: "",
  orderNum: 1,
  children: [],
  deptCode: "",
  status: 0,
});

const deptFormRules: FormRules<typeof deptModel> = {
  parentId: [{ validator: validateParentNotSelf, trigger: "change" }],
  deptCode: [
    { required: true, message: "部门Code不能为空", trigger: ["blur", "change"] },
    { validator: validateDeptCodeUnique, trigger: "blur" },
  ],
  deptName: [
    { required: true, message: "部门名称不能为空", trigger: ["blur", "change"] },
    { validator: validateDeptNameUnique, trigger: "blur" },
  ],
  orderNum: [{ required: true, message: "显示排序不能为空", trigger: ["blur"] }],
};

const dialog = reactive<{
  dialogFormVisible: boolean;
  title: string;
  isEdit: boolean;
  isBatchEditDisabled: boolean;
  isBatchRemoveDisabled: boolean;
  formData: DeptPayload[];
  treeData: DeptTreeNode[];
}>({
  dialogFormVisible: false,
  title: "对话框",
  isEdit: false,
  isBatchEditDisabled: true,
  isBatchRemoveDisabled: true,
  formData: [],
  treeData: [],
});

function validateDeptCodeUnique(rule: unknown, value: string, callback: (error?: Error) => void) {
  checkDeptCodeUnique({
    deptCode: value,
    id: deptModel.id,
  }).then((res: ApiResult<boolean>) => {
    if (res.data) {
      callback();
    } else {
      callback(new Error("部门编码已经存在"));
    }
  }).catch((err: unknown) => {
    console.log(err);
    callback(new Error("部门编码已经存在"));
  });
}

function validateDeptNameUnique(rule: unknown, value: string, callback: (error?: Error) => void) {
  checkDeptNameUnique({
    deptName: value,
    id: deptModel.id,
  }).then((res: ApiResult<boolean>) => {
    if (res.data) {
      callback();
    } else {
      callback(new Error("部门已经存在"));
    }
  }).catch((err: unknown) => {
    console.log(err);
    callback(new Error("部门已经存在"));
  });
}

function validateParentNotSelf(rule: unknown, value: string, callback: (error?: Error) => void) {
  if (value && String(value) === String(deptModel.id)) {
    callback(new Error("上级部门不能是自己本身"));
  } else {
    callback();
  }
}

function handleAdd() {
  dialog.title = "新增部门";
  dialog.isEdit = false;
  reset();
  let deptId = "";
  let parentId = "";
  if (dialog.formData.length > 0) {
    deptId = String(dialog.formData[0].id || "");
    parentId = String(dialog.formData[0].parentId || "");
    if (dialog.formData.length > 1) {
      for (let i = 1; i < dialog.formData.length; i++) {
        if (parentId == String(dialog.formData[i].id || "")) {
          deptId = String(dialog.formData[i].id || "");
          parentId = String(dialog.formData[i].parentId || "");
        }
      }
    }
    deptModel.parentId = deptId;
  }
  deptTreeSelectDataByUser().then((response: ApiResult<DeptTreeNode[]>) => {
    if (response.data) {
      dialog.treeData = response.data;
      dialog.dialogFormVisible = true;
    }
  }).catch((e: unknown) => {
    console.error(e);
  });
}

function handleEdit(index: number, row: DeptPayload | null) {
  dialog.title = "编辑部门";
  dialog.isEdit = true;
  reset();
  deptTreeSelectDataByUser().then((response: ApiResult<DeptTreeNode[]>) => {
    const currentDept = row || dialog.formData[0];
    if (!currentDept) {
      return;
    }
    Object.assign(deptModel, currentDept);
    if (response.data) {
      dialog.treeData = response.data;
      dialog.dialogFormVisible = true;
    }
  }).catch((e: unknown) => {
    console.error(e);
  });
}

function handleBatchDelete() {
  toast.confirm("确定要删除选定部门吗？", "警告", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning",
  }).then(() => {
    const ids = dialog.formData.map((item) => item.id).filter((id): id is number => typeof id === "number");
    return removeDept({ ids });
  }).then((response: ApiResult<null>) => {
    getData();
    toast.success(response.msg);
  }).catch((e: unknown) => {
    console.error(e);
  });
}

function handleSearch() {
  getData();
}

function handleDelete(index: number, row: DeptPayload) {
  if (typeof row.id !== "number") {
    return;
  }
  const deptId = row.id;
  toast.confirm("确定要删除该部门吗？", "警告", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning",
  }).then(() => {
    return removeDept({ ids: [deptId] });
  }).then((response: ApiResult<null>) => {
    getData();
    toast.success(response.msg);
  }).catch((e) => {
    console.error(e);
  });
}

function submitForm(): void {
  deptForm.value?.validate((valid: boolean) => {
    if (!valid) {
      return;
    }
    const payload: DeptPayload = { ...deptModel };
    delete payload.children;
    if (dialog.isEdit) {
      updateDept(payload).then((response: ApiResult<null>) => {
        getData();
        dialog.dialogFormVisible = false;
        toast.success(response.msg || "更新成功");
      }).catch((e: RequestError) => {
        console.error(e);
        validateForm(e.data as any, deptForm.value as unknown as typeof ElForm, deptFormRules);
      });
      return;
    }
    addDept(payload).then((response: ApiResult<null>) => {
      getData();
      dialog.dialogFormVisible = false;
      toast.success(response.msg || "新增成功");
    }).catch((e: RequestError) => {
      console.error(e);
      validateForm(e.data as any, deptForm.value as unknown as typeof ElForm, deptFormRules);
    });
  });
}

function handleSelectionChange(val: DeptPayload[]) {
  if (val) {
    dialog.isBatchRemoveDisabled = val.length <= 0;
    dialog.isBatchEditDisabled = val.length !== 1;
  }
  dialog.formData = val;
}

function reset(): void {
  Object.assign(deptModel, {
    id: 0,
    orgId: null,
    parentId: "",
    deptId: "",
    deptName: "",
    orderNum: 1,
    leader: "",
    phone: "",
    email: "",
    status: 0,
  });
}

function closeDialog() {
  nextTick(() => {
    reset();
  });
}

function getData() {
  getDeptTreeTableData(selectFormModel).then((response: ApiResult<DeptPayload[]>) => {
    data.length = 0;
    Object.assign(data, response.data || []);
  }).catch((e: unknown) => {
    console.error(e);
  });
}

function handleRecycle() {
  getData();
}

function handleRestore(index: number, row: DeptPayload) {
  if (typeof row.id !== "number" && typeof row.id !== "string") {
    return;
  }
  updateDept({
    id: row.id,
    phone: row.phone,
    leader: row.leader,
    deptName: row.deptName,
    status: row.status,
  }).then((ret: ApiResult<null>) => {
    toast.success("恢复成功");
    handleRecycle();
  }).catch((e: RequestError) => {
    console.error(e);
    if (!e.done) {
      toast.error(e.data?.msg || "恢复失败");
    }
  });
}

function handleResetSelectForm(): void {
  selectFormModel.deptName = "";
  resetForm(selectForm);
  handleSearch();
}

getData();
</script>

<template>
  <div class="tableRow">
    <el-row class="select-list" v-permission="'system:dept:list'">
      <el-form
        ref="selectForm"
        :model="selectFormModel"
        label-position="left"
        class="query-form"
        @submit.prevent
      >
        <el-row :gutter="10" type="flex" class="grid-one-contentheight" justify="start">
          <el-col :span="7">
            <el-form-item label="机构" prop="orgId">
              <org-select v-model="selectFormModel.orgId" placeholder="请选择机构" clearable />
            </el-form-item>
          </el-col>
          <el-col :span="7">
            <el-form-item label="单位名称" prop="deptName">
              <el-input v-model="selectFormModel.deptName" placeholder="请输入单位名称" clearable />
            </el-form-item>
          </el-col>
          <el-col :span="6" class="query-actions">
            <el-form-item>
              <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
              <el-button type="warning" :icon="Refresh" @click="handleResetSelectForm()">重置</el-button>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
    </el-row>
    <Toolbar>
      <el-button type="primary" :icon="Plus" plain @click="handleAdd" size="small" v-permission="'system:dept:add'">
        新增
      </el-button>
      <el-button
        type="info"
        :icon="Edit"
        :disabled="dialog.isBatchEditDisabled"
        plain
        size="small"
        @click="() => { handleEdit(0, null); }"
        v-permission="'system:dept:edit'"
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
        v-permission="'system:dept:remove'"
      >
        删除
      </el-button>
      <el-button type="info" :icon="Switch" plain @click="handleRecycle" size="small" v-permission="'system:dept:list'">
        回收站
      </el-button>
    </Toolbar>
    <tree-table :columns="columns" :data="data" :operates="operates" @handle-selection-change="handleSelectionChange" />
    <el-dialog
      :title="dialog.title"
      v-model="dialog.dialogFormVisible"
      :destroy-on-close="false"
      @close="closeDialog"
      align-center
      width="600px"
    >
      <el-form :model="deptModel" ref="deptForm" label-width="140px" :rules="deptFormRules">
        <el-form-item label="机构" prop="orgId">
          <org-select v-model="deptModel.orgId" placeholder="请选择机构" />
        </el-form-item>
        <el-form-item label="上级部门" prop="parentId">
          <dept-tree-select
            v-model="deptModel.parentId"
            placeholder="请选择部门"
            :org-id="deptModel.orgId"
            :disabled="!deptModel.orgId"
            :superAdmin="true"
          />
        </el-form-item>
        <el-form-item label="部门名称" prop="deptName">
          <el-input v-model="deptModel.deptName" placeholder="部门名称" />
        </el-form-item>
        <el-form-item label="部门编码" prop="deptCode">
          <el-input v-model="deptModel.deptCode" placeholder="部门编码" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-switch
            v-model="deptModel.status"
            active-color="#ff4949"
            inactive-color="#13ce66"
            active-text="停用"
            inactive-text="正常"
            :active-value="1"
            :inactive-value="0"
          />
        </el-form-item>
        <el-form-item label="显示排序" prop="orderNum">
          <el-input-number v-model="deptModel.orderNum" :value="1" :min="1" label="显示顺序" />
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

<style scoped lang="scss">
.query-actions :deep(.el-form-item__content) {
  display: flex;
  flex-wrap: nowrap;
  gap: 8px;
}

.query-actions :deep(.el-button + .el-button) {
  margin-left: 0;
}
</style>
