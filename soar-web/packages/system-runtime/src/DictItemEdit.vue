<template>
  <el-dialog
    :title="dialog.title"
    v-model="dialog.dialogFormVisible"
    @close="onClose"
    align-center
    destroy-on-close
    width="800px"
  >
    <template #header>
      <div class="el-dialog-header">
        <el-icon><Edit /></el-icon>{{ dialog.title }}
      </div>
    </template>
    <div class="el-dialog-container">
      <el-form :model="dictItemModel" ref="dictItemForm" label-width="100px" :rules="dictItemFormRules">
        <el-form-item label="字典ID" prop="dictId">
          <el-input v-model="dictItemModel.dictId" placeholder="请输入字典ID" disabled />
        </el-form-item>
        <el-form-item label="编码" prop="itemCode">
          <el-input v-model="dictItemModel.itemCode" placeholder="请输入编码" />
        </el-form-item>
        <el-form-item label="名称" prop="itemName">
          <el-input v-model="dictItemModel.itemName" placeholder="请输入名称" />
        </el-form-item>
        <el-form-item label="上级字典" prop="parentId">
          <el-tree-select
            v-model="dictItemModel.parentId"
            placeholder="请选择上级字典"
            :data="dialog.treeData"
            :filter-node-method="filterMethod"
            check-strictly
            clearable
            filterable
            highlight-current
            node-key="value"
          />
        </el-form-item>
        <el-form-item label="排序" prop="sortNo">
          <el-input v-model="dictItemModel.sortNo" type="number" step="1" placeholder="请输入排序" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="dictItemModel.status">
            <el-radio v-for="option in optionData" :key="option.value" :value="option.value">{{ option.label }}</el-radio>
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
import useDict from "@soar/core/composables/useDict";
import toast from "@soar/core/common/toast";
import { treeSelectFilter } from "@soar/core/common/utils";
import {
  addDictItem,
  getDictItemList,
  updateDictItem,
  type DictItemRecord,
} from "@soar/system-api/system/dictItem";
import { getPagedItems } from "@soar/shared/utils/page";
import type { ApiResult, FlexiblePageResult } from "@soar/shared/protocols";
import { Edit } from "@element-plus/icons-vue";
import type { FormInstance, FormRules } from "element-plus";
import { nextTick, reactive, ref } from "vue";
import { useRoute } from "vue-router";

const emit = defineEmits(["refresh"]);
const route = useRoute();

type RequestError = {
  done?: boolean;
};

function normalizeRouteParam(value: string | string[] | undefined): string | number {
  return Array.isArray(value) ? value[0] || 0 : value || 0;
}

type DictItemTreeNode = {
  id: string | number;
  value: string | number;
  label: string;
  parentId?: string | number | null;
  children?: DictItemTreeNode[];
};

const dialog = reactive<{
  dialogFormVisible: boolean;
  title: string;
  isEdit: boolean;
  treeData: DictItemTreeNode[];
}>({
  dialogFormVisible: false,
  title: "对话框",
  isEdit: false,
  treeData: [],
});

const dictItemForm = ref<FormInstance | null>(null);
const dictItemModel = reactive<DictItemRecord>({
  id: 0,
  dictId: normalizeRouteParam(route.params.id),
  itemCode: "",
  itemName: "",
  parentId: 0,
  sortNo: 0,
  status: 1,
});
const dictItemFormRules: FormRules<typeof dictItemModel> = {
  dictId: [{ required: true, message: "字典ID不能为空", trigger: "blur" }],
  sortNo: [{ required: true, message: "排序不能为空", trigger: "blur" }],
  status: [{ required: true, message: "状态不能为空", trigger: "blur" }],
};
const { dictOptions } = useDict();
const optionData = dictOptions("onOff", false, (value: string) => parseInt(value));

function show(title: string, isEdit: boolean, data?: Partial<DictItemRecord>) {
  dialog.title = title;
  dialog.isEdit = isEdit;
  reset();
  dictItemModel.dictId = normalizeRouteParam(route.params.id);
  if (data) {
    Object.assign(dictItemModel, data);
    dictItemModel.dictId = data.dictId || dictItemModel.dictId;
  }
  loadTreeData().finally(() => {
    dialog.dialogFormVisible = true;
  });
}

function submitForm(): void {
  if (dialog.isEdit && dictItemModel.id && String(dictItemModel.parentId) === String(dictItemModel.id)) {
    toast.error("上级字典不能选择自己");
    return;
  }
  dictItemForm.value?.validate((valid: boolean) => {
    if (!valid) {
      return;
    }
    if (dialog.isEdit) {
      updateDictItem(dictItemModel)
        .then((response: ApiResult<null>) => {
          emit("refresh", dictItemModel);
          reset();
          dialog.dialogFormVisible = false;
          toast.success(response.msg || "保存成功");
        })
        .catch((e: RequestError) => {
          console.log(e);
          if (!e.done) {
            toast.error("保存数据失败");
          }
        });
      return;
    }
    addDictItem(dictItemModel)
      .then((response: ApiResult<null>) => {
        emit("refresh", dictItemModel);
        reset();
        dialog.dialogFormVisible = false;
        toast.success(response.msg || "新增成功");
      })
      .catch((e: RequestError) => {
        console.error(e);
        if (!e.done) {
          toast.error("保存数据失败");
        }
      });
  });
}

function loadTreeData(): Promise<void> {
  return getDictItemList({
    dictId: dictItemModel.dictId,
    pageNum: 1,
    pageSize: 10000,
  })
    .then((response: ApiResult<FlexiblePageResult<DictItemRecord>>) => {
      const rows = getDictItemRows(response).filter((item) => String(item.dictId) === String(dictItemModel.dictId));
      const tree = buildDictItemTree(rows);
      dialog.treeData = [{ id: "", value: "", label: "顶级字典", children: tree }];
    })
    .catch((e: RequestError) => {
      console.error(e);
      dialog.treeData = [{ id: "", value: "", label: "顶级字典", children: [] }];
      if (!e.done) {
        toast.error("加载字典树失败");
      }
    });
}

function getDictItemRows(response: ApiResult<FlexiblePageResult<DictItemRecord>>): DictItemRecord[] {
  return getPagedItems(response?.data);
}

function buildDictItemTree(rows: DictItemRecord[]): DictItemTreeNode[] {
  const mapped: DictItemTreeNode[] = rows.map((item) => ({
    ...item,
    id: item.id ?? "",
    value: item.id ?? "",
    label: item.itemName || String(item.label || ""),
    parentId: item.parentId,
    children: Array.isArray(item.children) ? buildDictItemTree(item.children) : [],
  }));

  if (mapped.some((item) => Array.isArray(item.children) && item.children.length > 0)) {
    const tree = normalizeTreeNodes(mapped);
    return dialog.isEdit && dictItemModel.id ? removeTreeNode(tree, dictItemModel.id) : tree;
  }

  const nodeMap = new Map<string, DictItemTreeNode>();
  const tree: DictItemTreeNode[] = [];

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
    if (!node) return;
    const parentKey = item.parentId === null || item.parentId === undefined ? "" : String(item.parentId);
    if (!parentKey || !nodeMap.has(parentKey)) {
      tree.push(node);
      return;
    }
    nodeMap.get(parentKey)?.children?.push(node);
  });

  return dialog.isEdit && dictItemModel.id ? removeTreeNode(tree, dictItemModel.id) : tree;
}

function normalizeTreeNodes(nodes: DictItemTreeNode[]): DictItemTreeNode[] {
  return nodes.map((item) => ({
    id: item.id ?? "",
    value: item.id ?? "",
    label: typeof item.label === "string" ? item.label : "",
    parentId: item.parentId,
    children: Array.isArray(item.children) ? normalizeTreeNodes(item.children) : [],
  }));
}

function removeTreeNode(nodes: DictItemTreeNode[], currentId: string | number): DictItemTreeNode[] {
  return nodes
    .filter((item) => String(item.id) !== String(currentId))
    .map((item) => ({
      ...item,
      children: item.children ? removeTreeNode(item.children, currentId) : [],
    }));
}

function filterMethod(txt: string, data: DictItemTreeNode) {
  return treeSelectFilter(txt, data);
}

function reset(): void {
  Object.assign(dictItemModel, {
    id: 0,
    dictId: normalizeRouteParam(route.params.id),
    itemCode: "",
    itemName: "",
    parentId: 0,
    sortNo: 0,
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
