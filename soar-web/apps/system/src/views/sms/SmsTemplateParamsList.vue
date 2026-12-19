<template>
    <el-dialog :title="dialog.title" v-model="dialog.dialogFormVisible"
        @close="onClose"
        align-center
        destroy-on-close
        width="800px">
        <template #header>
            <div class='el-dialog-header'>
                <el-icon><Edit /></el-icon>{{dialog.title}}
            </div>
        </template>
        <div class="el-dialog-container">
            <el-table :data="templateParamsList" style="width: 100%">
                <el-table-column prop="paramName" label="参数名称" width="180" />
                <el-table-column prop="paramType" label="参数类型" width="180">
                    <template #default="scope">
                        <el-input v-model="scope.row.paramType"  placeholder="请输入参数类型" />
                    </template>
                </el-table-column>
                <el-table-column prop="description" label="参数描述">
                    <template #default="scope">
                        <el-input v-model="scope.row.description"  placeholder="请输入参数描述" />
                    </template>
                </el-table-column>
                <el-table-column label="操作" width="140" align="center">
                    <template #default="scope">
                        <el-button type="danger" size="small" @click="updateTemplateParams(scope.row)">更新</el-button>
                    </template>
                </el-table-column>
            </el-table>
        </div>
    </el-dialog>
</template>
<script setup lang="ts">
import {getCurrentInstance, nextTick, reactive, ref} from "vue";
import { getSmsTemplateParamsList, updateSmsTemplateParams } from '@soar/system-api/system/sms';
import { Edit } from '@element-plus/icons-vue';
import toast from "@soar/core/common/toast";
import {getPagedItems} from "@soar/shared/utils/page";
import type {ApiResult, FlexiblePageResult} from "@soar/shared/protocols";
import type {SmsTemplateParamsRecord} from "@soar/system-api/system/sms";

const instance = getCurrentInstance();
const templateParamsList = ref<SmsTemplateParamsRecord[]>([]);


const dialog = reactive<{
    dialogFormVisible: boolean,
    title: string
}
>({
    dialogFormVisible: false,
    title: "模板参数"
});

function loadTemplateParams(templateId: string): void {
    getSmsTemplateParamsList({templateId}).then((res: ApiResult<FlexiblePageResult<SmsTemplateParamsRecord>>) => {
        templateParamsList.value = getPagedItems(res.data);
    });
}

function updateTemplateParams(params: SmsTemplateParamsRecord): void {
    updateSmsTemplateParams(params).then((response: ApiResult<null>) => {
        toast.success(response.msg);
    }).catch((e:any) => {
        console.log(e);
        if(!e.done) toast.error("加载数据失败");
    });
}

function show(templateId:string){
    dialog.dialogFormVisible = true;
    loadTemplateParams(templateId);
}

/*重置表单*/
function reset(): void {
   templateParamsList.value.length = 0;
}

/*关闭对话框*/
function onClose() {
    nextTick(()=>{
        reset();
    });
}

defineExpose({show});
</script>
<style scoped lang='scss'>
</style>
