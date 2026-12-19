<template>
    <el-select v-model="nation" @change="handleChange" placeholder="请选择民族">
        <el-option :label="item.value" :value="item.value" :key="item.id" v-for="item in nationList"/>
    </el-select>
</template>

<script setup lang="ts">
import {computed, onMounted, reactive, ref} from "vue";

const props = defineProps<{ nation: string, nationApi: Function }>();
const emit = defineEmits(["update:modelValue"]);
const nation = computed(() => {
    return props.nation;
});
const nationList: any[] = reactive([]);

function handleChange(value: any) {
    emit("update:modelValue", value);
}

function initData() {
    nationList.length = 0;
    props.nationApi && props.nationApi({type: "nation"}).then((ret: { data: { rows: any; }; }) => {
        if (ret.data && ret.data.rows) {
            nationList.push(...ret.data.rows);
        }
    });
}

onMounted(() => {
    initData();
})

</script>

<style scoped lang="scss">

</style>
