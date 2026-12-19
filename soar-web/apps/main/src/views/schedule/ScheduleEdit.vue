<template>
    <el-dialog :title="dialog.title" v-model="dialog.dialogFormVisible"
        @close="onClose"
        align-center
        center
        destroy-on-close
        :close-on-click-modal="false"
        width="600px">
        <template #header>
            <div class='el-dialog-header'>
                <el-icon><Edit /></el-icon>{{dialog.title}}
            </div>
        </template>
        <div class="el-dialog-container">
            <el-form :model="infoModel" ref="infoForm" label-width="80px" :rules="infoFormRules">
                <el-form-item label="标题" prop="title">
                    <el-input v-model="infoModel.title" placeholder="请输入标题"/>
                </el-form-item>
                <el-form-item label="备注" prop="content">
                    <el-input v-model="infoModel.content" type="textarea" placeholder="请输入内容" />
                </el-form-item>
                <el-form-item label="URL" prop="url">
                    <el-input v-model="infoModel.url" placeholder="请输入URL"/>
                </el-form-item>
                <el-form-item label="优先级" prop="priority">
                    <el-radio-group v-model="infoModel.priority">
                        <el-radio-button label="一般" value="0" />
                        <el-radio-button label="重要" value="1" />
                    </el-radio-group>
                </el-form-item>
                <el-form-item label="开始日期" prop="startDate">
                    <el-date-picker clearable
                        v-model="infoModel.startDate"
                        type="date"
                        format="YYYY-MM-DD"
                        value-format="YYYY-MM-DD"
                        placeholder="选择开始日期">
                    </el-date-picker>
                </el-form-item>
                <el-form-item label="截止日期" prop="endDate">
                    <el-date-picker clearable
                        v-model="infoModel.endDate"
                        type="date"
                        format="YYYY-MM-DD"
                        value-format="YYYY-MM-DD"
                        placeholder="选择截止日期">
                    </el-date-picker>
                </el-form-item>
            </el-form>
        </div>
        <template #footer>
            <div class="dialog-footer">
                <el-button type="primary" @click="submitForm">确 定</el-button>
                <el-button @click="dialog.dialogFormVisible=false">取 消</el-button>
            </div>
        </template>
    </el-dialog>
</template>
<script setup lang="ts">
import {nextTick, reactive, ref} from "vue";
import {createTaskInfo, getTaskInfoById, updateTaskInfo} from "@soar/core/api/schedule";
import { Edit } from '@element-plus/icons-vue';
import toast from "@soar/core/common/toast";

const emit = defineEmits(['refresh']);

const dialog = reactive<{
    dialogFormVisible: boolean,
    title: string,
    isEdit: boolean
}
>({
    dialogFormVisible: false,
    title: "对话框",
    isEdit: false
});
const infoForm = ref(null);
const infoModel = reactive({
    taskId: "",
    title: "",
    content: "",
    state: "",
    url: "",
    priority: "0",
    startDate: "",
    endDate: "",
    createByName: "",
    updateByName: "",
});
const infoFormRules: any = {
title: [
    {required: true, message: "标题不能为空", trigger: "blur"},],
priority: [
    {required: true, message: "优先级不能为空", trigger: "blur"},],
startDate: [
    {required: true, message: "开始日期不能为空", trigger: "blur"},],
};

function show(title:string, isEdit:boolean, data:any){
    dialog.title = title;
    dialog.isEdit = isEdit;
    Object.assign(infoModel, data);
    if(dialog.isEdit){
        getTaskInfoById(data.id).then((res) => {
            Object.assign(infoModel, res.data)
        })
    }
    dialog.dialogFormVisible = true;
}

function submitForm(): void {
    (infoForm.value as any).validate((valid: boolean) => {
        if (valid) {
            if (dialog.isEdit) {
                //编辑
                updateTaskInfo(infoModel).then((response: any) => {
                    emit('refresh', infoModel);
                    reset();
                    dialog.dialogFormVisible = false;
                    toast.success(response.msg);
                }).catch((e) => {
                    console.log(e);
                    if(!e.done) toast.error("加载数据失败");
                });
            } else {
                //新增
                createTaskInfo(infoModel).then((response: any) => {
                    emit('refresh', infoModel);
                    reset();
                    dialog.dialogFormVisible = false;
                    toast.success(response.msg);
                }).catch((e) => {
                    console.error(e);
                    if(!e.done) toast.error("加载数据失败");
                });
            }
        }
    });
}

/*重置表单*/
function reset(): void {
    Object.assign(infoModel, {
        taskId: "",
        title: "",
        content: "",
        state: "",
        url: "",
        priority: "0",
        startDate: "",
        endDate: "",
        createByName: "",
        updateByName: "",
    });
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
