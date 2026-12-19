<template>
    <el-dialog :title="dialog.title" v-model="dialog.dialogFormVisible"
               @close="onClose"
               align-center
               destroy-on-close
               width="780px">
        <template #header>
            <div class="el-dialog-header">
                <el-icon>
                    <Edit />
                </el-icon>
                {{ dialog.title }}
            </div>
        </template>
        <div class="el-dialog-container">
            <el-form :model="smsTaskModel" ref="smsTaskForm" label-width="100px" :rules="smsTaskFormRules">
                <el-form-item label="任务名称" prop="taskName">
                    <el-input v-model="smsTaskModel.taskName" placeholder="请输入任务名称" />
                </el-form-item>
                <el-form-item label="短信模板" prop="templateId">
                    <el-select v-model="smsTaskModel.templateId" placeholder="请选择短信模板"
                               @change="loadTemplateParams">
                        <el-option
                            v-for="option in templateOption"
                            :key="option.value"
                            :label="option.label"
                            :value="option.value"
                            :disabled="option.disabled"
                        />
                    </el-select>
                    <el-table
                        v-if="templateParamsList.length > 0"
                        :data="templateParamsList"
                        style="width: 100%;margin-top:8px;"
                        size="small"
                        border
                    >
                        <el-table-column prop="paramName" label="参数名称" width="140" align="center" />
                        <el-table-column prop="paramDesc" label="参数描述" width="140" align="center">
                            <template #default="scope">
                                {{ scope.row.paramDesc || "/" }}
                            </template>
                        </el-table-column>
                        <el-table-column prop="paramValue" label="参数值" align="center">
                            <template #default="scope">
                                <el-input v-model="scope.row.paramValue" placeholder="请输入参数值" />
                            </template>
                        </el-table-column>
                    </el-table>
                </el-form-item>
                <el-form-item label="接收号码" prop="recipientPhone">
                    <el-input
                        v-model="smsTaskModel.recipientPhone"
                        placeholder="请输入接收手机号码，多个号码以英文逗号、换行或者空格进行分割"
                        type="textarea"
                        :autosize="{ minRows: 6, maxRows: 12}"
                    />
                </el-form-item>
                <!--
                <el-form-item label="定时发送" prop="delayedState">
                    <el-switch
                        v-model="smsTaskModel.delayedState"
                        active-value="1"
                        inactive-value="0"
                    />
                </el-form-item>
                <el-form-item label="" prop="delayedTime" v-if="smsTaskModel.delayedState == '1'">
                    <el-date-picker clearable
                        v-model="smsTaskModel.delayedTime"
                        type="datetime"
                        format="YYYY-MM-DD HH:mm:ss"
                        value-format="YYYY-MM-DD HH:mm:ss"
                        placeholder="选择发送时间">
                    </el-date-picker>
                </el-form-item>
                -->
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
import { getCurrentInstance, nextTick, reactive, ref, onMounted } from "vue";
import {
    getAllSmsTemplateList,
    getSmsTemplateParamsList,
    addSmsTask,
    updateSmsTask,
    type SmsTaskRecord,
    type SmsTemplateParamsRecord,
    type SmsTemplateRecord,
} from "@soar/system-api/system/sms";
import { Edit } from "@element-plus/icons-vue";
import toast from "@soar/core/common/toast";
import {getPagedItems} from "@soar/shared/utils/page";
import type {ApiResult, FlexiblePageResult} from "@soar/shared/protocols";

const instance = getCurrentInstance();
const emit = defineEmits(["refresh"]);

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

const templateOption = ref<Array<{ value: string; label: string; disabled: boolean }>>([]);
const templateParamsList = ref<Array<SmsTemplateParamsRecord & { paramDesc?: string; paramValue?: string }>>([]);
const smsTaskForm = ref(null);
const smsTaskModel = reactive<SmsTaskRecord>({
    taskName: "",
    templateId: "",
    templateParamsData: "[]",
    recipientPhone: "",
    delayedState: "",
    delayedTime: ""
});
const smsTaskFormRules: any = {
    templateId: [
        { required: true, message: "短信模板不能为空", trigger: "blur" }],
    taskName: [
        { required: true, message: "任务名称不能为空", trigger: "blur" }],
    recipientPhone: [
        { required: true, message: "接收手机号码不能为空", trigger: "blur" }],
    status: [
        { required: true, message: "任务状态不能为空", trigger: "blur" }],
    delayedState: [
        { required: true, message: "定时发送不能为空", trigger: "blur" }]
};

function show(title: string, isEdit: boolean, data?: SmsTaskRecord) {
    dialog.title = title;
    dialog.isEdit = isEdit;
    if (data) {
        Object.assign(smsTaskModel, data);
        loadTemplateParams(data.templateId || "");
    }
    dialog.dialogFormVisible = true;
}

function loadTemplate() {
    getAllSmsTemplateList().then((response: ApiResult<SmsTemplateRecord[]>) => {
        templateOption.value = response.data.map((item) => {
            return {
                value: item.templateId || "",
                label: item.templateName || "",
                disabled: item.status === "0"
            };
        });
    }).catch((e) => {
        console.log(e);
        if (!e.done) toast.error("加载数据失败");
    });
}

function loadTemplateParams(value: string) {
    if (value != "") {
        getSmsTemplateParamsList({ templateId: value }).then((response: ApiResult<FlexiblePageResult<SmsTemplateParamsRecord>>) => {
            const rows = getPagedItems(response.data);
            templateParamsList.value = rows.map((item) => {
                return {
                    ...item,
                    paramName: item.paramName,
                    paramDesc: item.description,
                    paramValue: getTemplateParamsValue(item.paramName)
                };
            });
        });
    }
}

function getTemplateParamsValue(paramName?: string) {
    if (!paramName) {
        return "";
    }
    if (smsTaskModel.templateParamsData == null) {
        return "";
    }
    const templateParamsData = JSON.parse(smsTaskModel.templateParamsData);
    return templateParamsData.find((item: any) => item[paramName] !== undefined)?.[paramName];
}

function spacesToCommas(input: string): string {
    // 使用正则表达式匹配空格和换行符，并将其替换为逗号
    return input.replace(/[ \n,]+/g, ",");
}

function submitForm(): void {
    (smsTaskForm.value as any).validate((valid: boolean) => {
        if (valid) {
            const paramsDataArray: Array<Record<string, string>> = [];
            templateParamsList.value.forEach((item)=>{
                if (item.paramName) {
                    const paramDataItem = { [item.paramName]: item.paramValue || "" };
                    paramsDataArray.push(paramDataItem);
                }
            });

            smsTaskModel.templateParamsData = JSON.stringify(paramsDataArray);
            smsTaskModel.recipientPhone = spacesToCommas(smsTaskModel.recipientPhone || "");
            if (dialog.isEdit) {
                //编辑
                updateSmsTask(smsTaskModel).then((response: ApiResult<null>) => {
                    emit("refresh", smsTaskModel);
                    reset();
                    dialog.dialogFormVisible = false;
                    toast.success(response.msg);
                }).catch((e) => {
                    console.log(e);
                    if (!e.done) toast.error("加载数据失败");
                });
            } else {
                //新增
                addSmsTask(smsTaskModel).then((response: ApiResult<null>) => {
                    emit("refresh", smsTaskModel);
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
    Object.assign(smsTaskModel, {
        taskName: "",
        status: "",
        templateId: "",
        templateParamsData: "[]",
        recipientPhone: "",
        delayedState: "",
        delayedTime: ""
    });
}

/*关闭对话框*/
function onClose() {
    nextTick(() => {
        reset();
    });
}

onMounted(() => {
    loadTemplate();
});

defineExpose({ show });
</script>
<style scoped lang="scss">
</style>
