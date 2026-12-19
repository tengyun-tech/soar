<script setup lang="ts">
import { computed, onMounted, ref, useAttrs, watch } from "vue";

import { deptTreeSelectDataByUser, getDeptTreeTableData } from "@soar/core/api/dept";
import { treeSelectFilter } from "@soar/core/common/utils";

const props = withDefaults(
  defineProps<{
    modelValue?: number | string | null;
    orgId?: number | string | null;
    superAdmin?: boolean;
    placeholder?: string;
    clearable?: boolean;
    filterable?: boolean;
    disabled?: boolean;
    checkStrictly?: boolean;
    nodeKey?: string;
  }>(),
  {
    modelValue: null,
    orgId: null,
    superAdmin: false,
    placeholder: "请选择部门",
    clearable: true,
    filterable: true,
    disabled: false,
    checkStrictly: true,
    nodeKey: "id",
  },
);

const emit = defineEmits<{
  (e: "update:modelValue", value: number | string | null): void;
}>();

const attrs = useAttrs();
const treeData = ref<any[]>([]);

const model = computed({
  get: () => props.modelValue,
  set: (value) => emit("update:modelValue", value ?? null),
});

function filterMethod(txt: string, data: any) {
  return treeSelectFilter(txt, data);
}

function cloneTree(nodes: any[]): any[] {
  return nodes.map((item: any) => ({
    ...item,
    children: Array.isArray(item?.children) ? cloneTree(item.children) : [],
  }));
}

function buildTreeNodes(nodes: any[]): any[] {
  return nodes.map((item: any) => ({
    ...item,
    label: item?.deptName || item?.label,
    value: item?.id ?? item?.value,
    id: item?.id ?? item?.value,
    children: Array.isArray(item?.children) ? buildTreeNodes(item.children) : [],
  }));
}

function loadTreeData() {
  if (props.superAdmin) {
    getDeptTreeTableData({ orgId: props.orgId })
      .then((response: any) => {
        treeData.value = buildTreeNodes(cloneTree(response?.data || []));
      })
      .catch(() => {
        treeData.value = [];
      });
    return;
  }

  deptTreeSelectDataByUser()
    .then((response: any) => {
      treeData.value = buildTreeNodes(cloneTree(response?.data || []));
    })
    .catch(() => {
      treeData.value = [];
    });
}

onMounted(() => {
  loadTreeData();
});

watch(
  () => [props.orgId, props.superAdmin],
  () => {
    loadTreeData();
  },
);
</script>

<template>
  <el-tree-select
    v-model="model"
    :data="treeData"
    :placeholder="placeholder"
    :clearable="clearable"
    :filterable="filterable"
    :disabled="disabled"
    :check-strictly="checkStrictly"
    :node-key="nodeKey"
    :filter-node-method="filterMethod"
    v-bind="attrs"
  />
</template>
