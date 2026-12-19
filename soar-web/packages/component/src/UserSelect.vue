<template>
    <el-select
        v-model='value'
        multiple
        clearable
        filterable
        collapse-tags
        popper-class='custom-header'
        :max-collapse-tags='20'
        style='width: 100%'
        :placeholder='props.placeholder'
    >
        <template #header>
            <el-checkbox
                v-model='checkAll'
                :indeterminate='indeterminate'
                @change='handleCheckAll'
            >
                全选
            </el-checkbox>
        </template>
        <el-option
            v-for='item in userList'
            :key='item.id'
            :label='item.name'
            :value='item.id'
        />
    </el-select>
</template>

<script lang='ts' setup>
import {onMounted, ref, watch} from 'vue'
import type {CheckboxValueType} from 'element-plus'

const props = defineProps({
    modelValue: String,
    placeholder: String,
    userApi: Function
})
const emit = defineEmits(['update:modelValue'])
const value = ref<CheckboxValueType[]>([])
const userList = ref<any[]>([])
const checkAll = ref(false)
const indeterminate = ref(false)
const initData = () => {
    userList.value.length = 0
    props.userApi && props.userApi().then((ret: any) => {
        if (ret.code == 0) {
            userList.value.push(...ret.data.rows)
        }
    })
}

const handleCheckAll = (val: CheckboxValueType) => {
    indeterminate.value = false
    if (val) {
        value.value = userList.value.map((_) => _.id)
    } else {
        value.value = []
    }
}
watch(value, (val) => {
    if (val.length === 0) {
        checkAll.value = false
        indeterminate.value = false
    } else if (val.length === userList.value.length) {
        checkAll.value = true
        indeterminate.value = false
    } else {
        indeterminate.value = true
    }
    emit('update:modelValue', val);
})
onMounted(() => {
    initData();
})
</script>

<style scoped>

</style>
