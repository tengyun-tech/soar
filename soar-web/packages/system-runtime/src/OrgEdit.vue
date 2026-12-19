<template>
  <el-dialog
    :title="dialog.title"
    v-model="dialog.dialogFormVisible"
    @close="onClose"
    align-center
    destroy-on-close
    width="600px"
  >
    <template #header>
      <div class="el-dialog-header">
        <el-icon><Edit /></el-icon>{{ dialog.title }}
      </div>
    </template>
    <div class="el-dialog-container">
      <el-form :model="orgModel" ref="orgForm" label-width="100px" :rules="orgFormRules">
        <el-form-item label="机构编码" prop="orgCode">
          <el-input v-model="orgModel.orgCode" placeholder="请输入机构编码" />
        </el-form-item>
        <el-form-item label="机构名称" prop="orgName">
          <el-input v-model="orgModel.orgName" placeholder="请输入机构名称" />
        </el-form-item>
        <el-form-item label="上级机构" prop="parentId">
          <el-tree-select
            v-model="orgModel.parentId"
            placeholder="请选择上级机构"
            :data="dialog.treeData"
            :filter-node-method="filterMethod"
            check-strictly
            clearable
            filterable
            highlight-current
            node-key="value"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="orgModel.status">
            <el-radio v-for="option in optionData" :key="option.value" :value="option.value">
              {{ option.label }}
            </el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
    </div>
    <template #footer>
      <div class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="dialog.dialogFormVisible = false">取 消</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import toast from "@soar/core/common/toast";
import { treeSelectFilter } from "@soar/core/common/utils";
import { addOrg, getOrgList, updateOrg, type OrgQueryParams, type OrgRecord } from "@soar/core/api/org";
import type { ApiResult, FlexiblePageResult } from "@soar/shared/protocols";
import { getPagedItems } from "@soar/shared/utils/page";
import { Edit } from "@element-plus/icons-vue";
import type { FormInstance, FormRules } from "element-plus";
import { nextTick, reactive, ref } from "vue";

const emit = defineEmits(["refresh"]);

type RequestError = {
  done?: boolean;
};

type OrgTreeNode = {
  id: string | number;
  value: string | number;
  label: string;
  parentId?: string | number | null;
  children?: OrgTreeNode[];
};

type OrgTreeSource = OrgRecord & {
  id: string | number;
  value: string | number;
  label: string;
  children: Array<OrgRecord | OrgTreeNode>;
};

const dialog = reactive<{
  dialogFormVisible: boolean;
  title: string;
  isEdit: boolean;
  treeData: OrgTreeNode[];
}>({
  dialogFormVisible: false,
  title: "机构编辑",
  isEdit: false,
  treeData: [],
});

const orgForm = ref<FormInstance | null>(null);
const orgModel = reactive<OrgRecord>({
  id: "",
  orgCode: "",
  orgName: "",
  parentId: "",
  level: "",
  status: 1,
});

const orgFormRules: FormRules<typeof orgModel> = {
  orgCode: [{ required: true, message: "机构编码不能为空", trigger: "blur" }],
  orgName: [{ required: true, message: "机构名称不能为空", trigger: "blur" }],
};

const optionData = [
  { value: 0, label: "禁用" },
  { value: 1, label: "启用" },
];

function show(title: string, isEdit: boolean, data?: OrgRecord) {
  dialog.title = title;
  dialog.isEdit = isEdit;
  reset();
  if (data) {
    Object.assign(orgModel, data);
  }
  loadOrgTree().finally(() => {
    dialog.dialogFormVisible = true;
  });
}

function submitForm(): void {
  if (dialog.isEdit && orgModel.id && String(orgModel.parentId) === String(orgModel.id)) {
    toast.error("上级机构不能选择自己");
    return;
  }
  orgForm.value?.validate((valid: boolean) => {
    if (!valid) {
      return;
    }
    if (dialog.isEdit) {
      updateOrg(orgModel).then((response: ApiResult<null>) => {
        emit("refresh", orgModel);
        reset();
        dialog.dialogFormVisible = false;
        toast.success(response.msg || "保存成功");
      }).catch((e: RequestError) => {
        console.log(e);
        if (!e.done) {
          toast.error("保存数据失败");
        }
      });
      return;
    }
    addOrg(orgModel).then((response: ApiResult<null>) => {
      emit("refresh", orgModel);
      reset();
      dialog.dialogFormVisible = false;
      toast.success(response.msg || "新增成功");
    }).catch((e: RequestError) => {
      console.error(e);
      if (!e.done) {
        toast.error("保存数据失败");
      }
    });
  });
}

function loadOrgTree(): Promise<void> {
  const params: OrgQueryParams = { pageNum: 1, pageSize: 10000 };
  return getOrgList(params).then((response: ApiResult<FlexiblePageResult<OrgRecord>>) => {
    const rows = getOrgRows(response);
    const tree = buildOrgTree(rows);
    dialog.treeData = [{ id: "", value: "", label: "顶级机构", children: tree }];
  }).catch((e: RequestError) => {
    console.error(e);
    dialog.treeData = [{ id: "", value: "", label: "顶级机构", children: [] }];
    if (!e.done) {
      toast.error("加载机构树失败");
    }
  });
}

function getOrgRows(response: ApiResult<FlexiblePageResult<OrgRecord>>): OrgRecord[] {
  return getPagedItems(response?.data);
}

function buildOrgTree(rows: OrgRecord[]): OrgTreeNode[] {
  const mapped: OrgTreeSource[] = rows
    .filter((item): item is OrgRecord & { id: string | number } => item.id !== undefined && item.id !== null)
    .map((item) => ({
      ...item,
      id: item.id,
      value: item.id,
      label: item.orgName || String(item.label || ""),
      parentId: item.parentId,
      children: Array.isArray(item.children) ? item.children : [],
    }));

  if (mapped.some((item) => Array.isArray(item.children) && item.children.length > 0)) {
    const tree = normalizeTreeNodes(mapped);
    return dialog.isEdit && orgModel.id ? removeTreeNode(tree, orgModel.id) : tree;
  }

  const nodeMap = new Map<string, OrgTreeNode>();
  const tree: OrgTreeNode[] = [];

  mapped.forEach((item) => {
    nodeMap.set(String(item.id), {
      id: item.id,
      value: item.value,
      label: item.label,
      parentId: item.parentId,
      children: [],
    });
  });

  mapped.forEach((item) => {
    const node = nodeMap.get(String(item.id));
    if (!node) {
      return;
    }
    const parentKey = item.parentId === null || item.parentId === undefined ? "" : String(item.parentId);
    if (!parentKey || !nodeMap.has(parentKey)) {
      tree.push(node);
      return;
    }
    nodeMap.get(parentKey)?.children?.push(node);
  });

  return dialog.isEdit && orgModel.id ? removeTreeNode(tree, orgModel.id) : tree;
}

function normalizeTreeNodes(nodes: Array<OrgRecord | OrgTreeNode>): OrgTreeNode[] {
  return nodes.reduce<OrgTreeNode[]>((result, item) => {
    if (item.id === undefined || item.id === null) {
      return result;
    }
    result.push({
      id: item.id,
      value: item.id,
      label: String(("orgName" in item ? item.orgName : item.label) || ""),
      parentId: item.parentId,
      children: Array.isArray(item.children) ? normalizeTreeNodes(item.children) : [],
    });
    return result;
  }, []);
}

function removeTreeNode(nodes: OrgTreeNode[], currentId: string | number): OrgTreeNode[] {
  return nodes.filter((item) => String(item.id) !== String(currentId)).map((item) => ({
    ...item,
    children: item.children ? removeTreeNode(item.children, currentId) : [],
  }));
}

function filterMethod(txt: string, data: OrgTreeNode) {
  return treeSelectFilter(txt, data);
}

function reset(): void {
  Object.assign(orgModel, {
    id: "",
    orgCode: "",
    orgName: "",
    parentId: "",
    level: "",
    status: 1,
  });
  dialog.treeData = [];
}

function onClose() {
  nextTick(() => {
    reset();
  });
}

defineExpose({ show });
</script>

<style scoped lang="scss"></style>
