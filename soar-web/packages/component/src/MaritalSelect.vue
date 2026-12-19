<template>
    <el-radio-group v-if="props.type=='radio'" v-model="marital" placeholder="请选择婚姻状态" @change="handleChange">
        <el-radio v-for="(item,index) in maritalList" :value="item[0]" :label="item[1]" v-bind:key="index"/>
    </el-radio-group>
    <el-select v-else v-model="marital" placeholder="请选择婚姻状态" @change="handleChange">
        <el-option v-for="(item,index) in maritalList" :value="item[0]" :label="item[1]" v-bind:key="index"/>
    </el-select>
</template>

<script setup lang="ts">
import {computed} from "vue";

const props = defineProps<{ modelValue: number, type: 'dropdown' | 'radio' }>();
const emit = defineEmits(['update:modelValue']);
const maritalList = [[0, "未婚"], [1, "已婚"], [2, "离异"], [3, "丧偶"]];
const marital = computed(() => {
    return props.modelValue;
});

function handleChange(val: any) {
    emit('update:modelValue', val);
}
</script>

<style scoped>

</style>
