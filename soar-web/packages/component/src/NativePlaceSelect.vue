<template>
    <el-select @change="handleChange" v-model="place" placeholder="请选择籍贯">
        <el-option v-for="(item,index) in nativePlaceList" :label="item.name" :value="item.name" v-bind:key="index"/>
    </el-select>
</template>

<script setup lang="ts">
import {onMounted, reactive, computed} from "vue";

const props = defineProps<{ modelValue: string, nativePlaceApi: Function }>();
const emit = defineEmits(["update:modelValue"]);
const nativePlaceList: any[] = reactive([]);
const place = computed(() => {
    return props.modelValue;
});

function handleChange(value: string) {
    emit('update:modelValue', value);
}

onMounted(() => {
    props.nativePlaceApi && props.nativePlaceApi().then((ret: { data: { rows: any; }; }) => {
        nativePlaceList.length = 0;
        if (ret.data && ret.data.rows) {
            nativePlaceList.push(...ret.data.rows);
        }
    });
})
</script>

<style scoped lang="scss">

</style>
