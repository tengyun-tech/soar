<template>
    <el-select v-model="eduQualification" :placeholder="props.placeholder||'请选择学历'" @change="handleChange">
        <el-option v-for="(item,index) in qualificationList" :value="item" :label="item"
                   v-bind:key="index"/>
    </el-select>
</template>

<script setup lang="ts">
import {computed} from "vue";

const props = defineProps<{ modelValue: string, placeholder: string }>();
const emit = defineEmits(["update:modelValue"]);
const qualificationList = ["小学", "初中", "高中", "中专", "大专", "本科", "研究生"];
const eduQualification = computed(() => {
    return props.modelValue;
});

function handleChange(val: any) {
    emit('update:modelValue', val);
}
</script>

<style scoped>

</style>
