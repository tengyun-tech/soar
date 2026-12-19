<template>
    <el-drawer
        v-model="drawer"
        :with-header="false"
        size="60%"
    >
        <div class="tableRow">
            <el-card class="box-cards" shadow="never" style="margin-bottom: 10px"
                     :body-style="{'padding-bottom': '10px'}">
                <el-row class="select-list" style="border:0;">
                    <el-form ref="selectForm" :model="selectFormModel" :label-position="'right'" label-width="100px"
                             class="query-form" @submit.prevent>
                        <el-row
                            style="margin-right: 0px"
                            :gutter="10"
                            type="flex"
                            class="grid-one-contentheight"
                            justify="start"
                        >
                            <el-col :span="8">
                                <el-form-item label="模板状态" prop="status">
                                    <el-select v-model="selectFormModel.status" placeholder="请选择模板状态" clearable>
                                        <el-option
                                            v-for="option in statusOption"
                                            :key="option.value"
                                            :label="option.label"
                                            :value="option.value" />
                                    </el-select>
                                </el-form-item>
                            </el-col>
                            <el-col :span="8">
                                <el-form-item label="模板名称" prop="templateName">
                                    <el-input v-model="selectFormModel.templateName" placeholder="请输入模板名称"
                                              clearable @keyup.enter="onSearch" />
                                </el-form-item>
                            </el-col>
                            <el-col :span="8">
                                <div style="float:right;">
                                    <el-button type="primary" :icon="Search" @click="onSearch">搜索</el-button>
                                    <el-button type="warning" :icon="Refresh" @click="onRefreshSelectForm">重置
                                    </el-button>
                                </div>
                            </el-col>
                        </el-row>
                    </el-form>
                </el-row>
            </el-card>
            <Toolbar>
                <el-button type="primary" :icon="Plus" plain @click="handleAdd" v-permission="'systool:smstemplate:add'"
                           size="small">新增
                </el-button>
            </Toolbar>
            <data-table ref="dataTable"
                        :options="options"
                        :operates="operates"
                        :api="getSmsTemplateList"
                        :columns="columns"
                        :query="selectFormModel"
                        @handleSelectionChange="handleSelectionChange" />
            <SmsTemplateEdit ref="editDlg" :statusOption="statusOption" @refresh="onSearch"></SmsTemplateEdit>
            <SmsTemplateParamsList ref="templateParamsDlg"></SmsTemplateParamsList>
        </div>
    </el-drawer>
</template>
<script setup lang="ts">
import Toolbar from "@soar/component/Toolbar.vue";
import DataTable from "@soar/component/dataTable/DataTable.vue";
import { getSmsTemplateList, removeSmsTemplate } from "@soar/system-api/system/sms";
import { h, reactive, ref } from "vue";
import { resetForm } from "@soar/core/common/utils";
import { ElTag } from "element-plus";
import { Plus, Delete, Edit, Refresh, Search } from "@element-plus/icons-vue";

import SmsTemplateEdit from "@/views/sms/SmsTemplateEdit.vue";
import SmsTemplateParamsList from "@/views/sms/SmsTemplateParamsList.vue";
import toast from "@soar/core/common/toast";
import type { DataTableColumnType } from "@soar/component/dataTable/DataTableType";
import type { ApiResult } from "@soar/shared";
import type { SmsTemplateQueryParams, SmsTemplateRecord } from "@soar/system-api/system/sms";

const drawer = ref(false);
const dataTable = ref<InstanceType<typeof DataTable> | null>(null);
const selectForm = ref();
const editDlg = ref<InstanceType<typeof SmsTemplateEdit> | null>(null);
const templateParamsDlg = ref<InstanceType<typeof SmsTemplateParamsList> | null>(null);

/*搜索框*/
const selectFormModel = reactive<SmsTemplateQueryParams>({
    templateName: "",
    templateSn: "",
    status: ""
});
/*列信息*/
const columns: DataTableColumnType[] = [
    { label: "模板名称", prop: "templateName" },
    { label: "模板编号", prop: "templateSn", width: "160px", align: "center" },
    {
        label: "模板状态", prop: "status", width: "140px", align: "center",
        render: function(createElement: typeof h, row: { row: SmsTemplateRecord }) {
            if (row && row.row && row.row.status === "1") {
                return createElement(
                    ElTag,
                    {
                        type: "success"
                    },
                    () => "启用"
                );
            } else {
                return createElement(
                    ElTag,
                    {
                        type: "danger"
                    },
                    () => "禁用"
                );
            }
        }
    },
    { label: "创建时间", prop: "createdAt", width: "160px", align: "center" }
];
const statusOption = [
    { value: "0", label: "禁用" },
    { value: "1", label: "启用" }
];
// table 的参数
const options: any = {
    stripe: true, // 是否为斑马纹 table
    loading: false, // 是否添加表格loading加载动画
    highlightCurrentRow: true, // 是否支持当前行高亮显示
    multipleSelect: false, // 是否支持列表项选中功能
    canFetch: true,
    defaultSort: {
        prop: "id",
        order: "ascending"
    }
};
/*操作栏*/
const operates: any = {
    title: "操作",
    width: "auto",
    fixed: "right",
    list: [
        {
            label: "编辑",
            type: "warning",
            icon: Edit,
            plain: true,
            disabled: (index: any, row: any) => {
                return false;
            },
            permission: "systool:sms:template:edit",
            method: (index: number, row: SmsTemplateRecord) => {
                handleEdit(index, row);
            }
        },
        {
            label: "删除",
            type: "danger",
            icon: Delete,
            plain: true,
            disabled: (index: any, row: any) => {
                return false;
            },
            permission: "systool:sms:template:remove",
            method: (index: number, row: SmsTemplateRecord) => {
                handleDelete(index, row);
            }
        },
        {
            label: "模板参数",
            type: "danger",
            icon: Edit,
            plain: true,
            disabled: (index: any, row: any) => {
                return false;
            },
            permission: "systool:sms:template:params:edit",
            method: (index: any, row: SmsTemplateRecord) => {
                onShowTemplateParams(row.templateId || "");
            }
        }
    ]
};

const pageData = reactive<{
    isBatchEditDisabled: boolean,
    isBatchRemoveDisabled: boolean,
    formData: SmsTemplateRecord[]
}
>({
    isBatchEditDisabled: true,
    isBatchRemoveDisabled: true,
    formData: []
});

/*新增*/
function handleAdd() {
    (editDlg.value as any).show("新增短信模板", false);
}

/*编辑*/
function handleEdit(index: number, row: SmsTemplateRecord) {
    (editDlg.value as any).show("编辑短信模板", true, row);
}

/*编辑*/
function handleBatchEdit(evt: MouseEvent) {
    (editDlg.value as any).show("编辑短信模板", true, pageData.formData[0]);
}

/*删除*/
function handleDelete(index: number, row: SmsTemplateRecord) {
    toast.confirm("确定要删除该短信模板？", "警告", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
    }).then(() => {
        return removeSmsTemplate([Number(row.id)]);
    }).then((response: ApiResult<null>) => {
        (dataTable.value as any).refresh();
        toast.success(response.msg);
    }).catch((e) => {
        if(e!="cancel") {
            console.log(e);
            if(!e.done) toast.error("删除失败");
        }
    });
}

/*批量删除*/
function handleBatchDelete() {
    toast.confirm("确定要删除选定短信模板？", "警告", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
    }).then(() => {
        const ids = pageData.formData.map((item) => Number(item.id));
        return removeSmsTemplate(ids);
    }).then((response: ApiResult<null>) => {
        (dataTable.value as any).refresh();
        toast.success(response.msg);
    }).catch((e) => {
        if(e!="cancel") {
            console.log(e);
            if(!e.done) toast.error("删除失败");
        }
    });
}

/*选中事件*/
function handleSelectionChange(val: SmsTemplateRecord[]): void {
    if (val) {
        pageData.isBatchRemoveDisabled = val.length <= 0;
        pageData.isBatchEditDisabled = val.length !== 1;
    }
    pageData.formData = val;
}

/*搜索*/
function onSearch(): void {
    (dataTable.value as any).refresh();
}

/*重置*/
function onRefreshSelectForm(): void {
    //恢复搜索默认信息
    resetForm(selectForm);
    onSearch();
}

/*模板参数*/
function onShowTemplateParams(templateId: string): void {
    (templateParamsDlg.value as any).show(templateId);
}

/*打开*/
function show(): void {
    drawer.value = true;
}

defineExpose({ show });
</script>
<style scoped lang="scss">

</style>
