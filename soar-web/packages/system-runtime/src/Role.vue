<script setup lang="ts">
import Toolbar from "@soar/component/Toolbar.vue";
import DataTable from "@soar/component/dataTable/DataTable.vue";
import type { DataTableColumnType, DataTableOptionsType } from "@soar/component/dataTable/DataTableType";
import toast from "@soar/core/common/toast";
import { download, resetForm, validateForm } from "@soar/core/common/utils";
import {
  addRole,
  checkRoleKeyUnique,
  checkRoleNameUnique,
  exportRole,
  getRoleList,
  getRolePermissionTree,
  removeRole,
  updateRole,
  type RolePermissionTreeNode,
  type RolePermissionTreeResponse,
  type RoleQueryParams,
  type RoleRecord,
} from "@soar/system-api/system/role";
import type { ApiResult } from "@soar/shared";
import { Delete, Download, Edit, Plus, Refresh, Search } from "@element-plus/icons-vue";
import { ElForm, ElTag } from "element-plus";
import type { FormInstance, FormRules } from "element-plus";
import { h, nextTick, reactive, ref } from "vue";

type RefreshableTableRef = {
  refresh: () => void;
};

type PermissionTreeRef = {
  setCheckedKeys: (keys: Array<number | string>) => void;
  getNode: (key: number | string) => { isLeaf: boolean } | null;
  setChecked: (node: { isLeaf: boolean }, checked: boolean, deep: boolean) => void;
  getCheckedKeys: () => Array<number | string>;
  getHalfCheckedKeys: () => Array<number | string>;
};

const dataTable = ref<RefreshableTableRef | null>(null);
const selectForm = ref<FormInstance>();
const roleForm = ref<FormInstance | null>(null);
const tree = ref<PermissionTreeRef | null>(null);

const selectFormModel = reactive<RoleQueryParams>({
  roleName: "",
  roleKey: "",
  status: "",
  pageNum: null,
  pageSize: null,
  orderByColumn: "id",
  isAsc: "asc",
});

const columns: DataTableColumnType[] = [
  { label: "ID", prop: "id", align: "center" },
  { label: "角色名称", prop: "roleName", align: "center" },
  { label: "权限编码", prop: "roleKey", align: "center" },
  { label: "显示顺序", prop: "roleSort", align: "center" },
  {
    label: "角色状态",
    prop: "status",
    align: "center",
    render: (createElement: typeof h, row: { row: RoleRecord }) => {
      if (row?.row?.status === 0) {
        return createElement(ElTag, { type: "success" }, ["正常"]);
      }
      if (row?.row?.status === 1) {
        return createElement(ElTag, { type: "warning" }, ["停用"]);
      }
      return createElement(ElTag, { type: "info" }, [row.row.status]);
    },
  },
  { label: "创建时间", prop: "createdAt", width: 160, showOverflowTooltip: true },
  { label: "创建者", prop: "createdBy", align: "center", show: false },
  { label: "更新时间", prop: "updatedAt", width: 160, showOverflowTooltip: true },
  { label: "更新者", prop: "updatedBy", show: false },
  { label: "备注", prop: "remark", showOverflowTooltip: true },
];

const options: DataTableOptionsType = {
  stripe: true,
  loading: false,
  highlightCurrentRow: true,
  multipleSelect: true,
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
      permission: "system:role:edit",
      method: (index: number, row: RoleRecord) => {
        handleEdit(index, row);
      },
    },
    {
      label: "删除",
      type: "danger",
      icon: Delete,
      plain: true,
      disabled: () => false,
      permission: "system:role:remove",
      method: (index: number, row: RoleRecord) => {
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
  formData: RoleRecord[];
  permissionProps: {
    children: string;
    label: string;
  };
  treeData?: RolePermissionTreeNode[];
}>({
  dialogFormVisible: false,
  title: "对话框",
  isEdit: false,
  isBatchEditDisabled: true,
  isBatchRemoveDisabled: true,
  formData: [],
  permissionProps: {
    children: "children",
    label: "label",
  },
});

const roleModel = reactive<RoleRecord & { treeData: RolePermissionTreeNode[]; checked?: Array<number | string> }>({
  roleName: "",
  roleKey: "",
  roleSort: 1,
  status: 0,
  remark: "",
  treeData: [],
});

const roleFormRules: FormRules<typeof roleModel> = {
  roleName: [
    { required: true, message: "角色名称不能为空", trigger: ["blur", "change"] },
    { validator: validateRoleNameUnique, trigger: "blur" },
  ],
  roleKey: [
    { required: true, message: "权限字符不能为空", trigger: ["blur", "change"] },
    { validator: validateRoleKeyUnique, trigger: "blur" },
  ],
  roleSort: [{ required: true, message: "显示顺序不能为空", trigger: ["blur", "change"] }],
};

function validateRoleNameUnique(rule: unknown, value: string, callback: (error?: Error) => void) {
  checkRoleNameUnique({
    roleName: value,
    id: roleModel.id,
  }).then((res: ApiResult<boolean>) => {
    if (res.data) {
      callback();
    } else {
      callback(new Error("角色名称已经存在"));
    }
  }).catch((err: unknown) => {
    console.log(err);
    callback(new Error("角色名称已经存在"));
  });
}

function validateRoleKeyUnique(rule: unknown, value: string, callback: (error?: Error) => void) {
  checkRoleKeyUnique({
    roleKey: value,
    id: roleModel.id,
  }).then((res: ApiResult<boolean>) => {
    if (res.data) {
      callback();
    } else {
      callback(new Error("权限字符已经存在"));
    }
  }).catch((err: unknown) => {
    console.log(err);
    callback(new Error("权限字符已经存在"));
  });
}

function handleAdd() {
  dialog.title = "新增角色";
  dialog.isEdit = false;
  getRolePermissionTree().then((response: ApiResult<RolePermissionTreeResponse>) => {
    if (response.data) {
      dialog.treeData = response.data.treeData;
      dialog.dialogFormVisible = true;
      nextTick(() => {
        tree.value?.setCheckedKeys([]);
      });
    }
  }).catch((e) => {
    console.error(e);
  });
}

function handleEdit(index: number, row: RoleRecord | null) {
  dialog.title = "编辑角色";
  dialog.isEdit = true;

  const roleItem = row ?? dialog.formData[0];
  if (!roleItem?.id) {
    return;
  }
  Object.assign(roleModel, roleItem);
  getRolePermissionTree({ id: roleItem.id }).then((response: ApiResult<RolePermissionTreeResponse>) => {
    if (response.data) {
      dialog.treeData = response.data.treeData;
      dialog.dialogFormVisible = true;
      nextTick(() => {
        if (response.data.checked && response.data.checked.length > 0) {
          response.data.checked.forEach((i: number | string) => {
            const node = tree.value?.getNode(i);
            if (node?.isLeaf) {
              tree.value?.setChecked(node, true, false);
            }
          });
        }
      });
    }
  }).catch((e) => {
    console.error(e);
  });
}

function handleDelete(index: number, row: RoleRecord) {
  if (typeof row.id !== "number") {
    return;
  }
  const roleId = row.id;
  toast.confirm("确定要删除该角色？", "警告", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning",
  }).then(() => {
    return removeRole({ ids: [roleId] });
  }).then((response: ApiResult<null>) => {
    dataTable.value?.refresh();
    toast.success(response.msg);
  }).catch((e) => {
    console.error(e);
  });
}

function handleBatchDelete() {
  toast.confirm("确定要删除选定角色？", "警告", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning",
  }).then(() => {
    const ids = dialog.formData.map((item) => item.id).filter((id): id is number => typeof id === "number");
    return removeRole({ ids });
  }).then((response: ApiResult<null>) => {
    dataTable.value?.refresh();
    toast.success(response.msg);
  }).catch((e) => {
    console.error(e);
  });
}

function submitForm(): void {
  roleForm.value?.validate((valid: boolean) => {
    if (!valid) {
      return;
    }
    const checkedKeys = tree.value?.getCheckedKeys() ?? [];
    const halfCheckedKeys = tree.value?.getHalfCheckedKeys() ?? [];
    if (dialog.isEdit) {
      roleModel.menuIds = checkedKeys.concat(halfCheckedKeys).map((key) => Number(key));
      updateRole(roleModel).then((response: ApiResult<null>) => {
        dataTable.value?.refresh();
        reset();
        dialog.dialogFormVisible = false;
        toast.success(response.msg);
      }).catch((e) => {
        validateForm(e.data, roleForm.value as unknown as typeof ElForm, roleFormRules);
      });
      return;
    }
    roleModel.treeData = [];
    roleModel.menuIds = checkedKeys.concat(halfCheckedKeys).map((key) => Number(key));
    addRole(roleModel).then((response: ApiResult<null>) => {
      dataTable.value?.refresh();
      reset();
      dialog.dialogFormVisible = false;
      toast.success(response.msg);
    }).catch((e) => {
      validateForm(e.data, roleForm.value as unknown as typeof ElForm, roleFormRules);
    });
  });
}

function handleSelectionChange(val: RoleRecord[]): void {
  if (val) {
    dialog.isBatchRemoveDisabled = val.length <= 0;
    dialog.isBatchEditDisabled = val.length !== 1;
  }
  dialog.formData = val;
}

function handleExport(): void {
  toast.confirm("确定要导出当前查询的所有角色信息吗？", "提示", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "info",
  }).then(() => {
    selectFormModel.pageNum = null;
    selectFormModel.pageSize = null;
    selectFormModel.orderByColumn = "id";
    selectFormModel.isAsc = "asc";

    return exportRole(selectFormModel);
  }).then((response: ApiResult<{ fileName?: string }>) => {
    if (response.data?.fileName) {
      download(response.data.fileName);
    }
  }).catch((e) => {
    console.error(e);
  });
}

function onSearch(): void {
  dataTable.value?.refresh();
}

function onRefreshSelectForm(): void {
  resetForm(selectForm);
  onSearch();
}

function reset(): void {
  Object.assign(roleModel, {
    roleName: "",
    roleKey: "",
    roleSort: 1,
    status: 0,
    remark: "",
    treeData: [],
    checked: [],
  });
}

function closeDialog() {
  nextTick(() => {
    reset();
  });
}
</script>

<template>
  <div class="tableRow">
    <el-row class="select-list" v-permission="'system:role:list'">
      <el-form :inline="true" ref="selectForm" :model="selectFormModel" :label-position="'right'" label-width="80px">
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="selectFormModel.roleName" placeholder="角色名称" style="width: 200px" clearable @keyup.enter="onSearch" />
        </el-form-item>
        <el-form-item label="权限字符" prop="roleKey">
          <el-input v-model="selectFormModel.roleKey" placeholder="权限字符" style="width: 200px" clearable @keyup.enter="onSearch" />
        </el-form-item>
        <el-form-item label="角色状态" prop="status">
          <el-select value="" v-model="selectFormModel.status" placeholder="角色状态" style="width: 200px">
            <el-option label="启用" value="0" />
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
      <el-button type="primary" :icon="Plus" plain @click="handleAdd" size="small" v-permission="'system:role:add'">
        新增
      </el-button>
      <el-button
        type="info"
        :icon="Edit"
        :disabled="dialog.isBatchEditDisabled"
        plain
        size="small"
        @click="() => handleEdit(0, null)"
        v-permission="'system:role:edit'"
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
        v-permission="'system:role:remove'"
      >
        删除
      </el-button>
      <el-button type="warning" :icon="Download" plain @click="handleExport" size="small" v-permission="'system:role:export'">
        导出
      </el-button>
    </Toolbar>
    <data-table
      ref="dataTable"
      :options="options"
      :operates="operates"
      :api="getRoleList"
      :columns="columns"
      :query="selectFormModel"
      @handle-selection-change="handleSelectionChange"
    />

    <el-dialog :title="dialog.title" v-model="dialog.dialogFormVisible" @close="closeDialog" align-center :destroy-on-close="false" width="600px">
      <el-form :model="roleModel" ref="roleForm" label-width="100px" :rules="roleFormRules">
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="roleModel.roleName" placeholder="角色名称" />
        </el-form-item>
        <el-form-item label="权限字符" prop="roleKey">
          <el-input v-model="roleModel.roleKey" placeholder="权限字符" />
        </el-form-item>
        <el-form-item label="显示顺序" prop="roleSort">
          <el-input-number v-model="roleModel.roleSort" value="1" :min="1" label="显示顺序" />
        </el-form-item>
        <el-form-item label="角色状态" prop="status">
          <el-switch
            v-model="roleModel.status"
            active-color="#13ce66"
            inactive-color="#ff4949"
            active-text="正常"
            inactive-text="停用"
            :active-value="0"
            :inactive-value="1"
          />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="roleModel.remark" placeholder="备注" maxlength="100" />
        </el-form-item>
        <el-form-item label="菜单权限" prop="treeData">
          <el-tree :data="dialog.treeData" show-checkbox node-key="id" ref="tree" :props="dialog.permissionProps" />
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

<style scoped lang="scss"></style>
