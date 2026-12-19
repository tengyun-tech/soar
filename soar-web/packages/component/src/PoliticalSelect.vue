<template>
    <el-select v-model="political" placeholder="请选择政治面貌" @change="handleChange">
        <el-option :value="item" :label="item" v-for="(item, index) in politicalList"
                   v-bind:key="index"/>
    </el-select>
</template>

<script setup lang="ts">
import {computed} from "vue";

const props = defineProps<{ modelValue: string }>();
const emit = defineEmits(['update:modelValue']);
const politicalList = ["中共党员", "中共预备党员", "共青团员", "民革党员", "民盟盟员", "民建会员", "民进会员",
    "农工党党员", "致公党党员", "九三学社社员", "台盟盟员", "无党派", "群众"];
const political = computed(() => {
    return props.modelValue;
});

function handleChange(val: any) {
    emit('update:modelValue', val);
}
</script>

<style scoped>

</style>
