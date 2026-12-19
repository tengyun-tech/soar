<script setup lang="ts">
import { computed, onMounted, ref, useAttrs, watch } from "vue";

import { getOrgList, type OrgRecord } from "@soar/core/api/org";
import { getPagedItems } from "@soar/shared/utils/page";
import type { ApiResult, FlexiblePageResult } from "@soar/shared/protocols";

type OrgOption = {
  label: string;
  value: number | string;
};

const props = withDefaults(
  defineProps<{
    modelValue?: number | string | null;
    placeholder?: string;
    clearable?: boolean;
    filterable?: boolean;
    disabled?: boolean;
  }>(),
  {
    modelValue: null,
    placeholder: "请选择机构",
    clearable: true,
    filterable: true,
    disabled: false,
  },
);

const emit = defineEmits<{
  (e: "update:modelValue", value: number | string | null): void;
}>();

const attrs = useAttrs();
const options = ref<OrgOption[]>([]);
const loaded = ref(false);

const model = computed({
  get: () => props.modelValue,
  set: (value) => emit("update:modelValue", value ?? null),
});

function buildOrgOptions(rows: OrgRecord[]): OrgOption[] {
  const topLevel = rows.filter((item) => item?.id !== undefined && item?.id !== null);
  return topLevel.map((item) => ({
    label: item.orgName || "",
    value: item.id as number | string,
  }));
}

function loadOptions() {
  getOrgList()
    .then((response: ApiResult<FlexiblePageResult<OrgRecord>>) => {
      const rows = getPagedItems(response.data);
      options.value = buildOrgOptions(rows);
      loaded.value = true;
    })
    .catch((error: unknown) => {
      console.error(error);
      options.value = [];
      loaded.value = true;
    });
}

onMounted(() => {
  loadOptions();
});

watch(loaded, (value) => {
  if (!value || model.value === null || model.value === undefined || model.value === "") {
    return;
  }
  const exists = options.value.some((item) => String(item.value) === String(model.value));
  if (!exists) {
    emit("update:modelValue", null);
  }
});
</script>

<template>
  <el-select
    v-model="model"
    :placeholder="placeholder"
    :clearable="clearable"
    :filterable="filterable"
    :disabled="disabled"
    v-bind="attrs"
  >
    <el-option
      v-for="item in options"
      :key="item.value"
      :label="item.label"
      :value="item.value"
    />
  </el-select>
</template>
