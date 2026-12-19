<template>
    <el-select v-model="eduDegree" :placeholder="props.placeholder||'请选择学位'" @change="handleChange">
        <el-option v-for="(item,index) in degreeList" :value="item" :label="item"
                   v-bind:key="index"/>
    </el-select>
</template>

<script setup lang="ts">
import {computed} from "vue";

const props = defineProps<{ modelValue: string, placeholder: string }>();
const emit = defineEmits(["update:modelValue"]);
const degreeList = ["学士", "硕士", "博士"];
const eduDegree = computed(() => {
    return props.modelValue;
});

function handleChange(val: any) {
    emit('update:modelValue', val);
}
</script>

<style scoped>

</style>
