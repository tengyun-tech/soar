<template>
    <el-date-picker v-model="chooseDate" type="date" format="YYYY-MM-DD" value-format="YYYY-MM-DD" :clearable="false" placeholder="请选择结束日期" @change="handleChange"/>
</template>

<script setup lang="ts">
    import { computed } from "vue";
    const props = defineProps<{modelValue:string}>();
    const emit = defineEmits(["update:modelValue"]);
    const chooseDate = computed(()=>{
        return props.modelValue;
    });
    function handleChange(val:any){
        emit('update:modelValue',val);
    }
</script>

<style scoped lang="scss">

</style>
