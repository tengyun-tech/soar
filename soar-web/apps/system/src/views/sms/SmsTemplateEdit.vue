<template>
    <el-dialog :title="dialog.title" v-model="dialog.dialogFormVisible"
               @close="onClose"
               align-center
               destroy-on-close
               width="600px">
        <template #header>
            <div class="el-dialog-header">
                <el-icon>
                    <Edit />
                </el-icon>
                {{ dialog.title }}
            </div>
        </template>
        <div class="el-dialog-container">
            <div class="warning custom-block">
                <span>添加模板前，请先在短信云平台上申请短信模板并等待通过审核</span>
            </div>
            <el-form :model="smsTemplateModel" ref="smsTemplateForm" label-width="100px" :rules="smsTemplateFormRules">
                <el-form-item label="模板名称" prop="templateName">
                    <el-input v-model="smsTemplateModel.templateName" placeholder="请输入模板名称" />
                </el-form-item>
                <el-form-item label="模板编号" prop="templateSn">
                    <el-input v-model="smsTemplateModel.templateSn" placeholder="请输入模板编号" />
                </el-form-item>
                <el-form-item label="模板内容" prop="content">
                    <el-input v-model="smsTemplateModel.content" type="textarea" :autosize="{minRows: 4}"
                              placeholder="请输入模板内容" />
                </el-form-item>
                <el-form-item label="模板描述" prop="description">
                    <el-input v-model="smsTemplateModel.description" placeholder="请输入模板描述" />
                </el-form-item>
                <el-form-item label="模板状态" prop="status">
                    <el-radio-group v-model="smsTemplateModel.status">
                        <el-radio
                            v-for="option in statusOption"
                            :key="option.value"
                            :value="option.value"
                        >
                            {{ option.label }}
                        </el-radio>
                    </el-radio-group>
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
import { getCurrentInstance, nextTick, reactive, ref } from "vue";
import { addSmsTemplate, updateSmsTemplate } from "@soar/system-api/system/sms";
import { Edit } from "@element-plus/icons-vue";
import toast from "@soar/core/common/toast";
import type { ApiResult } from "@soar/shared";
import type { SmsTemplateRecord } from "@soar/system-api/system/sms";

const instance = getCurrentInstance();
const emit = defineEmits(["refresh"]);
const props = defineProps<{ statusOption: Array<{ value: string; label: string }> }>();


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
const smsTemplateForm = ref(null);
const smsTemplateModel = reactive<SmsTemplateRecord>({
    templateName: "",
    templateSn: "",
    content: "",
    description: "",
    status: "1"
});
const smsTemplateFormRules: any = {
    templateName: [
        { required: true, message: "模板名称不能为空", trigger: "blur" }],
    templateSn: [
        { required: true, message: "模板编号不能为空", trigger: "blur" }],
    content: [
        { required: true, message: "模板内容不能为空", trigger: "blur" }],
    status: [
        { required: true, message: "模板状态不能为空", trigger: "blur" }]
};

function show(title: string, isEdit: boolean, data?: SmsTemplateRecord) {
    dialog.title = title;
    dialog.isEdit = isEdit;
    if (data) {
        Object.assign(smsTemplateModel, data);
    }
    dialog.dialogFormVisible = true;
}

function submitForm(): void {
    (smsTemplateForm.value as any).validate((valid: boolean) => {
        if (valid) {
            if (dialog.isEdit) {
                //编辑
                updateSmsTemplate(smsTemplateModel).then((response: ApiResult<null>) => {
                    emit("refresh", smsTemplateModel);
                    reset();
                    dialog.dialogFormVisible = false;
                    toast.success(response.msg);
                }).catch((e) => {
                    console.log(e);
                    if (!e.done) toast.error("加载数据失败");
                });
            } else {
                //新增
                addSmsTemplate(smsTemplateModel).then((response: ApiResult<null>) => {
                    emit("refresh", smsTemplateModel);
                    reset();
                    dialog.dialogFormVisible = false;
                    toast.success(response.msg);
                }).catch((e) => {
                    console.error(e);
                    if (!e.done) toast.error("加载数据失败");
                });
            }
        }
    });
}

/*重置表单*/
function reset(): void {
    Object.assign(smsTemplateModel, {
        templateName: "",
        templateSn: "",
        content: "",
        description: "",
        status: "1"
    });
}

/*关闭对话框*/
function onClose() {
    nextTick(() => {
        reset();
    });
}

defineExpose({ show });
</script>
<style scoped lang="scss">
.custom-block.warning {
    padding: 8px;
    background-color: #f56c6c1a;
    border-left: 5px solid #f56c6c;
    border-radius: 4px;
    margin: 8px 0;
}
</style>
