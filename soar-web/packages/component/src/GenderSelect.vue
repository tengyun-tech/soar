<template>
    <el-radio-group
        v-if="props.type == 'radio'"
        v-model="gender"
        @change="handleChange"
        placeholder="请选择性别"
    >
        <el-radio
            v-for="(item, index) in options"
            :value="item.value"
            v-bind:key="index"
            >{{ item.label }}</el-radio
        >
    </el-radio-group>
    <el-select
        v-else
        v-model="gender"
        @change="handleChange"
        placeholder="请选择性别"
    >
        <el-option
            v-for="(item, index) in options"
            :value="item.value"
            :label="item.label"
            v-bind:key="index"
        />
    </el-select>
</template>

<script setup lang="ts">
import { computed, reactive } from "vue";

const emit = defineEmits(["update:modelValue"]);
const props = defineProps<{
    modelValue: number;
    type: "dropdown" | "radio";
    readonly?: boolean;
}>();
const options = reactive([
    { label: "女", value: 0 },
    { label: "男", value: 1 },
]);
const gender = computed(() => {
    return props.modelValue;
});
function handleChange(val: any) {
    emit("update:modelValue", val);
}
</script>

<style scoped lang="scss"></style>
