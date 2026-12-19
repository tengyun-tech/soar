<template>
    <div class="tableRow">
        <el-row class="select-list" v-permission="'report:file:list'">
            <el-form
                :inline="true"
                ref="selectForm"
                :model="selectFormModel"
                :label-position="'right'"
                label-width="80px"
                class="query-form"
                @submit.prevent
            >
                <el-form-item label="编号" prop="code">
                    <el-input
                        v-model="selectFormModel.code"
                        placeholder="请输入编号"
                        style="width: 200px"
                        clearable
                        @keyup.enter="onSearch"
                    />
                </el-form-item>
                <el-form-item label="报表名称" prop="name">
                    <el-input
                        v-model="selectFormModel.name"
                        placeholder="请输入报表名称"
                        style="width: 200px"
                        clearable
                        @keyup.enter="onSearch"
                    />
                </el-form-item>
                <el-form-item label="报表类型" prop="type">
                    <el-select
                        v-model="selectFormModel.type"
                        placeholder="请选择报表类型"
                        clearable
                    >
                        <el-option
                            v-for="option in dictOptions(
                                'reportTypes',
                                true
                            )"
                            :key="option.value"
                            :label="option.label"
                            :value="option.value"
                        />
                    </el-select>
                </el-form-item>
                <el-form-item>
                    <el-button type="primary" :icon="Search" @click="onSearch"
                        >搜索
                    </el-button>
                    <el-button
                        type="warning"
                        :icon="Refresh"
                        @click="onRefreshSelectForm"
                        >重置
                    </el-button>
                </el-form-item>
            </el-form>
        </el-row>
        <Toolbar>
            <el-button
                type="primary"
                :icon="Plus"
                plain
                @click="handleAdd"
                v-permission="'report:file:add'"
                size="small"
            >
                新增
            </el-button>
            <el-button
                type="primary"
                :icon="Edit"
                :disabled="pageData.isBatchEditDisabled"
                plain
                size="small"
                @click="handleBatchEdit"
                v-permission="'report:file:edit'"
                >编辑
            </el-button>
            <el-button
                type="primary"
                :icon="Tools"
                :disabled="pageData.isBatchEditDisabled"
                plain
                @click="handleBatchDesign"
                v-permission="'report:file:add'"
                size="small"
            >
                设计
            </el-button>
            <el-button
                type="primary"
                :icon="View"
                :disabled="pageData.isBatchEditDisabled"
                plain
                @click="handleBatchPreview"
                v-permission="'report:file:add'"
                size="small"
            >
                预览
            </el-button>
            <el-button
                type="danger"
                :icon="Delete"
                :disabled="pageData.isBatchRemoveDisabled"
                plain
                size="small"
                @click="handleBatchDelete"
                v-permission="'report:file:remove'"
                >删除
            </el-button>
        </Toolbar>
        <data-table
            ref="dataTable"
            :options="options"
            :operates="operates"
            :api="getFileList"
            :columns="columns"
            :query="selectFormModel"
            @handleSelectionChange="handleSelectionChange"
        />
        <FileEdit ref="editDlg" @refresh="onSearch"></FileEdit>
    </div>
</template>
<script setup lang="ts">
import Toolbar from "@soar/component/Toolbar.vue";
import DataTable from "@soar/component/dataTable/DataTable.vue";
import {
    getFileList,
    removeFile,
} from "@soar/system-api/report/file";
import { h, reactive, ref } from "vue";
import { resetForm } from "@soar/core/common/utils";
import {
    Plus,
    Delete,
    Edit,
    Refresh,
    Search,
    Tools,
    View,
} from "@element-plus/icons-vue";
import FileEdit from "@/views/report/FileEdit.vue";
import { ElTag } from "element-plus";
import type { DataTableColumnType, DataTableOptionsType } from "@soar/component/dataTable/DataTableType";
import {buildApiUrl} from "@soar/core/api/common";
import { removeMenu } from "@soar/core/api/menu";
import useDict from "@soar/core/composables/useDict";
import toast from "@soar/core/common/toast";
import config from "@soar/config";
import type {ApiResult} from "@soar/shared";
import type {FileQueryParams, FileRecord} from "@soar/system-api/report/file";

const {dictOptions} = useDict();
const dataTable = ref<InstanceType<typeof DataTable> | null>(null);
const selectForm = ref();
const editDlg = ref<InstanceType<typeof FileEdit> | null>(null);

/*搜索框*/
const selectFormModel = reactive<FileQueryParams>({
    code: "",
    name: "",
    type: "",
    content: "",
});
/*列信息*/
const columns: DataTableColumnType[] = [
    { label: "编号", prop: "code", align: "center", width: "100px" },
    { label: "报表名称", prop: "name" },
    {
        label: "报表类型",
        prop: "type",
        align: "center",
        width: "100px",
        dictType: "reportTypes",
    },
    { label: "显示方式", prop: "showType", align: "center", width: "100px" },
    {
        label: "挂载",
        prop: "menuId",
        align: "center",
        width: "100px",
        render: function (createElement: typeof h, context: { row: FileRecord }) {
            return createElement(
                ElTag,
                {
                    type: context.row.menuId ? "success" : "info",
                },
                context.row.menuId ? "是" : "否"
            );
        },
    },
    { label: "备注", prop: "remark" },
    { label: "更新时间", prop: "updatedAt", align: "center", width: "140px" },
    { label: "更新人", prop: "updateByName", align: "center", width: "100px" },
];
// table 的参数
const options: DataTableOptionsType = {
    stripe: true, // 是否为斑马纹 table
    loading: false, // 是否添加表格loading加载动画
    highlightCurrentRow: true, // 是否支持当前行高亮显示
    multipleSelect: true, // 是否支持列表项选中功能
    defaultSort: {
        prop: "id",
        order: "desc",
    },
};
/*操作栏*/
const operates = {
    title: "操作",
    width: "auto",
    fixed: "right",
    list: [
        {
            label: "设计",
            type: "success",
            icon: Tools,
            plain: true,
            disabled: (index: number, row: FileRecord) => {
                return false;
            },
            // render:(createElement, context)=>{
            //   return createElement(
            //     ElButton,
            //     {
            //       icon: Tools,
            //       type: "primary",
            //       size: "small",
            //       onclick: ()=>{
            //         handleDesign(context.index, context.row)
            //       }
            //     },
            //     "设计"
            //   );
            // },
            permission: "report:file:edit",
            method: (index: number, row: FileRecord) => {
                handleDesign(index, row);
            },
        },
        {
            label: "预览",
            type: "info",
            icon: Tools,
            plain: true,
            disabled: (index: number, row: FileRecord) => {
                return false;
            },
            permission: "report:file:edit",
            method: (index: number, row: FileRecord) => {
                handlePreview(index, row);
            },
        },
        {
            label: "编辑",
            type: "warning",
            icon: Edit,
            plain: true,
            disabled: (index: number, row: FileRecord) => {
                return false;
            },
            permission: "report:file:edit",
            method: (index: number, row: FileRecord) => {
                handleEdit(index, row);
            },
        },
    ],
};

const pageData = reactive<{
    isBatchEditDisabled: boolean;
    isBatchRemoveDisabled: boolean;
    formData: FileRecord[];
}>({
    isBatchEditDisabled: true,
    isBatchRemoveDisabled: true,
    formData: [],
});

/**
 * 设计报表体
 * @param index
 * @param row
 */
function handleDesign(index: number, row: FileRecord) {
    console.log(config)
    if (row.type == "1") {
        const report = config.app.ureport + "?_u=" + (row.name || "");
        window.open(report);
    } else {
        toast.warning("当前报表不支持在线设计");
    }
}

function handleBatchDesign(evt: MouseEvent) {
    handleDesign(0, pageData.formData[0]);
}

function handlePreview(index: number, row: FileRecord) {
    window.open(buildApiUrl(`/report/preview/${row.code || ""}`));
}

function handleBatchPreview(evt: MouseEvent) {
    handlePreview(0, pageData.formData[0]);
}

/*新增*/
function handleAdd() {
    (editDlg.value as any).show("新增报表内容", false);
}

/*编辑*/
function handleEdit(index: number, row: FileRecord) {
    (editDlg.value as any).show("编辑报表内容", true, row);
}

/*编辑*/
function handleBatchEdit(evt: MouseEvent) {
    (editDlg.value as any).show("编辑报表内容", true, pageData.formData[0]);
}

/*删除*/
function handleDelete(index: number, row: FileRecord) {
    toast.confirm("确定要删除该报表内容？", "警告", {
            confirmButtonText: "确定",
            cancelButtonText: "取消",
            type: "warning",
        })
        .then(() => {
            return removeFile([Number(row.id)]);
        })
        .then((response: ApiResult<null>) => {
            (dataTable.value as any).refresh();
            toast.success(response.msg);
        })
        .catch((e: any) => {
            if (e != "cancel") {
                toast.error(e.message || "删除失败");
            }
        });
}

/*批量删除*/
function handleBatchDelete() {
    toast.confirm("确定要删除选定报表内容？", "警告", {
            confirmButtonText: "确定",
            cancelButtonText: "取消",
            type: "warning",
        })
        .then(() => {
            const ids = pageData.formData.map((item) => Number(item.id));
            const menuIds = pageData.formData
                .map((item) => Number(item.menuId))
                .filter((item) => !Number.isNaN(item));
            return removeFile(ids).then((ret: ApiResult<null>) => {
                if (ret.code == 0) {
                    return removeMenu({ ids: menuIds });
                }
                return ret;
            });
        })
        .then((response: ApiResult<null>) => {
            (dataTable.value as any).refresh();
            toast.success(response.msg);
        })
        .catch((e: any) => {
            if (e != "cancel") {
                toast.error(e.message || "删除失败");
            }
        });
}

/*选中事件*/
function handleSelectionChange(val: FileRecord[]): void {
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
</script>
<style scoped lang="scss"></style>
