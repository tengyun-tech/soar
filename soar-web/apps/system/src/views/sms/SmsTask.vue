<template>
    <div class="tableRow">
        <el-row class="select-list" style="border:0;">
            <el-form ref="selectForm" :inline="true" :model="selectFormModel"
                     label-position="right"
                     label-width="100px"
                     class="query-form" @submit.prevent>
                <el-form-item label="任务状态" prop="status">
                    <el-select v-model="selectFormModel.status" placeholder="请选择任务状态" clearable>
                        <el-option
                            v-for="option in statusOption"
                            :key="option.value"
                            :label="option.label"
                            :value="option.value" />
                    </el-select>
                </el-form-item>
                <el-form-item label="任务名称" prop="taskName">
                    <el-input v-model="selectFormModel.taskName" placeholder="请输入任务名称" clearable
                              @keyup.enter="onSearch" />
                </el-form-item>
                <el-form-item>
                    <el-button type="primary" :icon="Search" @click="onSearch">搜索</el-button>
                    <el-button type="warning" :icon="Refresh" @click="onRefreshSelectForm">重置</el-button>
                    <el-button type="danger" :icon="Edit" @click="onShowTemplate">模板配置</el-button>
                </el-form-item>
            </el-form>
        </el-row>
        <Toolbar>
            <el-button type="primary" :icon="Plus" plain @click="handleAdd" v-permission="'systool:sms:task:add'"
                       size="small">新增
            </el-button>
            <el-button type="info" :icon="Edit" :disabled="pageData.isBatchEditDisabled" plain size="small"
                       @click="handleBatchEdit" v-permission="'systool:sms:task:edit'">编辑
            </el-button>
            <el-button type="danger" :icon="Delete" :disabled="pageData.isBatchRemoveDisabled" plain size="small"
                       @click="handleBatchDelete" v-permission="'systool:sms:task:remove'">删除
            </el-button>
        </Toolbar>
        <data-table ref="dataTable"
                    :options="options"
                    :operates="operates"
                    :api="getSmsTaskList"
                    :columns="columns"
                    :query="selectFormModel"
                    @handleSelectionChange="handleSelectionChange" />
        <SmsTaskEdit ref="editDlg" @refresh="onSearch"></SmsTaskEdit>

        <SmsTemplateList ref="templateDraw"></SmsTemplateList>
    </div>
</template>
<script setup lang="ts">
import Toolbar from "@soar/component/Toolbar.vue";
import DataTable from "@soar/component/dataTable/DataTable.vue";
import { getSmsTaskList, removeSmsTask, execSmsTask, type SmsTaskQueryParams, type SmsTaskRecord } from "@soar/system-api/system/sms";
import { reactive, ref } from "vue";
import { resetForm } from "@soar/core/common/utils";
import { ElTag } from "element-plus";
import { useRouter } from "vue-router";
import { Plus, Delete, Edit, Refresh, Search, Promotion } from "@element-plus/icons-vue";

import SmsTaskEdit from "@/views/sms/SmsTaskEdit.vue";
import SmsTemplateList from "@/views/sms/SmsTemplateList.vue";
import toast from "@soar/core/common/toast";
import type {ApiResult} from "@soar/shared";

const router = useRouter();

const dataTable = ref(null);
const selectForm = ref(null);
const editDlg = ref(null);
const templateDraw = ref(null);

/*搜索框*/
const selectFormModel = reactive<SmsTaskQueryParams>({
    taskName: "", status: ""
});
/*列信息*/
const columns: any = [
    { label: 'ID', prop: 'id', width: '60', align: "center" },
    {
        label: "任务名称", prop: "taskName", render: function(createElement:any, data:any) {
            return createElement("a", {
                onClick: () => handleDetail(data.row.id)
            }, data.row.taskName);
        }
    },
    {
        label: "任务状态", prop: "status", width: "160px", align: "center",
        render: function(createElement:any, row:any) {
            if (row && row.row && row.row.status === "1") {
                return createElement(
                    ElTag,
                    {
                        type: "success"
                    },
                    () => "执行成功"
                );
            } else {
                return createElement(
                    ElTag,
                    {
                        type: "warning"
                    },
                    () => "待执行"
                );
            }
        }
    },
    // {label: "定时发送", prop: "delayedState", width: "160px", align: "center", formatter: function(row:any) {
    //   return row.delayedState === "1" ? DateUtil.format(row.delayedTime, 'YYYY-MM-DD HH:mm:ss') : "未设置";
    // }},
    { label: "创建时间", prop: "createdAt", width: "160px", align: "center" }
];
const statusOption = [
    { value: "0", label: "待执行" },
    { value: "1", label: "执行成功" }
];
// table 的参数
const options: any = {
    stripe: true, // 是否为斑马纹 table
    loading: false, // 是否添加表格loading加载动画
    highlightCurrentRow: true, // 是否支持当前行高亮显示
    multipleSelect: true, // 是否支持列表项选中功能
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
            permission: "systool:sms:task:edit",
            method: (index: number, row: any) => {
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
            permission: "systool:sms:task:remove",
            method: (index: number, row: any) => {
                handleDelete(index, row);
            }
        },
        {
            label: "立即执行",
            type: "primary",
            icon: Promotion,
            plain: true,
            show: (index: any, row: { status: string; }) => {
                return row.status === "0";
            },
            disabled: (index: any, row: any) => {
                return false;
            },
            permission: "systool:sms:task:exec",
            method: (index: any, row: { id: any; }) => {
                handleExec(row.id);
            }
        },
        {
            label: "再次执行",
            type: "primary",
            icon: Promotion,
            plain: true,
            show: (index: any, row: { status: string; }) => {
                return row.status === "1";
            },
            disabled: (index: any, row: any) => {
                return false;
            },
            permission: "systool:sms:task:exec",
            method: (index: any, row: { id: any; }) => {
                handleExec(row.id);
            }
        }
    ]
};

const pageData = reactive<{
    isBatchEditDisabled: boolean,
    isBatchRemoveDisabled: boolean,
    formData: SmsTaskRecord[]
}
>({
    isBatchEditDisabled: true,
    isBatchRemoveDisabled: true,
    formData: []
});

/*新增*/
function handleAdd() {
    (editDlg.value as any).show("新增短信发送任务", false);
}

/*编辑*/
function handleEdit(index: number, row: SmsTaskRecord) {
    (editDlg.value as any).show("编辑短信发送任务", true, row);
}

/*编辑*/
function handleBatchEdit(evt: MouseEvent) {
    (editDlg.value as any).show("编辑短信发送任务", true, pageData.formData[0]);
}

/*删除*/
function handleDelete(index: number, row: SmsTaskRecord) {
    toast.confirm("确定要删除该短信发送任务？", "警告", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
    }).then(() => {
        return removeSmsTask([Number(row.id)]);
    }).then((response: ApiResult<null>) => {
        (dataTable.value as any).refresh();
        toast.success(response.msg);
    }).catch((e) => {
        if(e!="cancel") {
            if(e!="cancel") {
                console.log(e);
                if(!e.done) toast.error("删除失败");
            }
        }
    });
}

/*批量删除*/
function handleBatchDelete() {
    toast.confirm("确定要删除选定短信发送任务？", "警告", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
    }).then(() => {
        const ids: number[] = [];
        pageData.formData.forEach((item, index) => {
            ids[index] = Number(item.id);
        });
        return removeSmsTask(ids);
    }).then((response: ApiResult<null>) => {
        (dataTable.value as any).refresh();
        toast.success(response.msg);
    }).catch((e) => {
        if(e!="cancel") {
            console.log(e);
            toast.error("删除失败");
        }
    });
}

/*执行任务*/
function handleExec(id: number | string | string[]): void {
    toast.confirm("确定要立即执行该短信发送任务？", "警告", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
    }).then(() => {
        return execSmsTask(id);
    }).then((response: ApiResult<null>) => {
        (dataTable.value as any).refresh();
        toast.success(response.msg);
    }).catch((e) => {
        console.log(e);
        toast.error("执行失败");
    });
}

function handleDetail(id: number | string | string[]) {
    router.push({ path: `/sys/systool/sms/${id}` });
}

/*选中事件*/
function handleSelectionChange(val: SmsTaskRecord[]): void {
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

/*模板配置*/
function onShowTemplate(): void {
    (templateDraw.value as any).show();
}
</script>
<style scoped lang="scss">

</style>
