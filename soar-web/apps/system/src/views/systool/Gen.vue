<script setup lang="ts">
import Toolbar from "@soar/component/Toolbar.vue";
import DataTable from '@soar/component/dataTable/DataTable.vue';
import {
    batchGenCode as _batchGenCode,
    type GenListQueryParams,
    type GenTableRecord,
    delTable,
    genCode as _genCode,
    getGenDBList,
    getGenList,
    importTable,
    syncDb
} from '@soar/system-api/systool/gen';
import {mimeMap, resolveBlob} from "@soar/core/common/utils";
import {nextTick, reactive, ref} from "vue";
import type {DataTableColumnType, DataTableOptionsType} from "@soar/component/dataTable/DataTableType";
import {Delete, Download, Edit, Refresh, Remove, Search, Upload} from '@element-plus/icons-vue';
import GenEdit from '@/views/systool/GenEdit.vue'
import toast from "@soar/core/common/toast";
import type {ApiResult} from "@soar/shared";

const dataTable = ref<InstanceType<typeof DataTable> | null>(null);
const selectForm = ref(null);
const inputDataTable = ref<InstanceType<typeof DataTable> | null>(null);
const editDlg = ref<InstanceType<typeof GenEdit> | null>(null);
const isCanImport = ref(true);

/*搜索框*/
const selectFormModel = reactive<GenListQueryParams>({
    tableName: '',
    tableComment: ''
});
const input = reactive({
    dialogFormVisible: false,
    title: '导入表',
});
const selectInputModel = reactive<GenListQueryParams>({
    tableName: '',
});
/*列信息*/
const columns: DataTableColumnType[] = [
    {label: 'ID', prop: 'id', width: 60, align: 'center'},
    {label: '表名', prop: 'tableName', align: 'left'},
    {label: '描述', prop: 'tableComment', showOverflowTooltip: true},
    {label: '实体', prop: 'className'},
    {label: '创建时间', prop: 'createdAt', width: 160, showOverflowTooltip: true},
    {label: '更新时间', prop: 'updatedAt', width: 160, showOverflowTooltip: true},
];

// table 的参数
const options: DataTableOptionsType = {
    stripe: true, // 是否为斑马纹 table
    loading: false, // 是否添加表格loading加载动画
    highlightCurrentRow: true, // 是否支持当前行高亮显示
    multipleSelect: true, // 是否支持列表项选中功能
    type: "selection",
    canFetch: true,
};
/*操作栏*/
const operates = {
    title: '操作',
    width: 'auto',
    fixed: 'right',
    list: [
        {
            label: '编辑',
            type: 'info',
            icon: Edit,
            plain: true,
            disabled: (index: number, row: GenTableRecord) => {
                return false;
            },
            permission: 'systool:gen:code',
            method: (index: number, row: GenTableRecord) => {
                editTable(index, row);
            }
        }, {
            label: '删除',
            type: 'danger',
            icon: Remove,
            plain: true,
            disabled: (index: number, row: GenTableRecord) => {
                return false;
            },
            permission: 'systool:gen:code',
            method: (index: number, row: GenTableRecord) => {
                deleteTable(index, row);
            }
        }, {
            label: '同步',
            type: 'warning',
            icon: Refresh,
            plain: true,
            disabled: (index: number, row: GenTableRecord) => {
                return false;
            },
            permission: 'systool:gen:code',
            method: (index: number, row: GenTableRecord) => {
                syncTable(index, row);
            }
        }, {
            label: '生成代码',
            type: 'primary',
            icon: Download,
            plain: true,
            disabled: (index: number, row: GenTableRecord) => {
                return false;
            },
            permission: 'systool:gen:code',
            method: (index: number, row: GenTableRecord) => {
                genCode(index, row);
            }
        },
    ]
};

const dialog = reactive<{
    isBatchGenCodeDisabled: boolean, isBatchRemoveDisabled: boolean,
    isBatchEditDisabled: boolean, formData: GenTableRecord[]
}>({
    isBatchGenCodeDisabled: true,
    isBatchRemoveDisabled: true,
    isBatchEditDisabled: true,
    formData: []
});

// table 的参数
const inputOptions: DataTableOptionsType = {
    stripe: true, // 是否为斑马纹 table
    loading: false, // 是否添加表格loading加载动画
    highlightCurrentRow: true, // 是否支持当前行高亮显示
    multipleSelect: true, // 是否支持列表项选中功能
    rowClassName: "dialogTableRow",
    type: "selection",
    defaultSort: {
        prop: 'id',
        order: 'desc'
    }
};
/*列信息*/
const inputColumns: DataTableColumnType[] = [
    {label: '表名', prop: 'tableName', showOverflowTooltip: true},
    {label: '描述', prop: 'tableComment', showOverflowTooltip: true},
    {label: '创建时间', prop: 'createdAt', width: "160px", showOverflowTooltip: true},
    {label: '更新时间', prop: 'updatedAt', width: "160px", showOverflowTooltip: true},
];
/*导入表 选中的表信息*/
const selectTable = ref<GenTableRecord[]>([]);

function importTableClick() {
    input.dialogFormVisible = true;
    nextTick(() => {
        (inputDataTable.value as any).refresh();
    })
}

/*关闭对话框*/
function closeDialog() {
    input.dialogFormVisible = false;
}

function submitForm(): void {
    const tableNames = selectTable.value
        .map((table) => table.tableName)
        .filter((tableName): tableName is string => Boolean(tableName));
    if(isCanImport.value == false) return;
    isCanImport.value = false;
    importTable({tables: tableNames}).then((res: ApiResult<null>) => {
        toast.success(res.msg || "导入成功");
        (dataTable.value as any).refresh();
        input.dialogFormVisible = false;
    }).catch(err => console.log(err)).finally(() => {
        isCanImport.value = true;
    })
}

/*选中导入表名称事件*/
function handleSelectionTable(val: GenTableRecord[]): void {
    selectTable.value = val;
}

/*选中事件*/
function handleSelectionChange(val: GenTableRecord[]): void {
    if (val) {
        dialog.isBatchGenCodeDisabled = val.length <= 0;
        dialog.isBatchEditDisabled = val.length !== 1;
        dialog.isBatchRemoveDisabled = val.length <= 0;
    }
    dialog.formData = val;
}

/*生成代码*/
function batchGenCode(evt: MouseEvent): void {
    toast.confirm('确定要生成选中表的代码吗？', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
    }).then(() => {
        const tableNames = dialog.formData
            .map((item) => item.tableName)
            .filter((tableName): tableName is string => Boolean(tableName));
        return _batchGenCode({'tableNames': tableNames});
    }).then((response: unknown) => {
        resolveBlob(response, mimeMap.zip);
    }).catch((e) => {
        console.error(e);
    });
}

function genCode(index: number, row: GenTableRecord): void {
    toast.confirm('确定要生成该表的代码吗？', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
    }).then(() => {
        return _genCode({'tableName': row.tableName || ""});
    }).then((response: unknown) => {
        resolveBlob(response, mimeMap.zip);
    }).catch((e) => {
        console.error(e);
    });
}

/*搜索*/
function onSearch(): void {
    (dataTable.value as any).refresh();
}

/*重置*/
function onRefreshSelectForm(): void {
    //恢复搜索默认信息
    (selectForm.value as any).resetFields();
    onSearch();
}

function deleteTable(index: number, row: GenTableRecord | null) {
    let rows = row ? [row] : dialog.formData.length > 0 ? dialog.formData : null;
    if (!rows) {
        toast.success('请先选择数据');
        return;
    }
    const names: string[] = [];
    const ids: number[] = [];
    rows.map((item) => {
        names.push(item.tableName || "");
        ids.push(Number(item.id));
    });
    toast.confirm('确定要删除' + names.join(",") + '吗？', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
    }).then(() => {
        return delTable(ids.join(","));
    }).then((response: ApiResult<null>) => {
        toast.success(response.msg || "删除成功");
        (dataTable.value as any).refresh();
    }).catch((e) => {
        console.error(e);
    });
}

function syncTable(index: number, row: GenTableRecord | null) {
    const selectedRow = row ? row : dialog.formData.length > 0 ? dialog.formData[0] : null;
    if (!selectedRow || !selectedRow.tableName) {
        toast.success('请先选择数据');
        return;
    }
    toast.confirm('确定要同步' + selectedRow.tableName + '吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'info'
    }).then(() => {
        return syncDb({tableName: selectedRow.tableName});
    }).then((response: ApiResult<null>) => {
        toast.success(response.msg || "同步成功");
        (dataTable?.value as any).refresh();
    }).catch((e) => {
        console.error(e);
    });
}

function editTable(index: number, row: GenTableRecord | null) {
    const item = row ? row : dialog.formData[0];
    if (item) {
        (editDlg.value as any).show(item)
    }
}

function onFilter() {
    (inputDataTable.value as any).refresh();
}
</script>
<template>
    <div class="tableRow">
        <el-row class="select-list" v-permission="'systool:gen:list'">
            <el-form :inline="true" ref="selectForm" :model="selectFormModel" :label-position="'right'"
                     label-width="80px" @submit.prevent>
                <el-form-item label="表名称" prop="tableName">
                    <el-input v-model="selectFormModel.tableName" placeholder="表名称" style="width: 200px" clearable
                              @keyup.enter="onSearch"/>
                </el-form-item>
                <el-form-item label="表描述" prop="tableComment">
                    <el-input v-model="selectFormModel.tableComment" placeholder="表描述" style="width: 200px" clearable
                              @keyup.enter="onSearch"/>
                </el-form-item>
                <el-form-item>
                    <el-button type="primary" :icon="Search" @click="onSearch">搜索
                    </el-button>
                    <el-button type="warning" :icon="Refresh" @click="onRefreshSelectForm">重置
                    </el-button>
                </el-form-item>
            </el-form>
        </el-row>
        <Toolbar>
            <el-button type="primary" :icon="Download" size="small" plain @click="batchGenCode"
                       :disabled="dialog.isBatchGenCodeDisabled"
                       v-permission="'systool:gen:code'">
                生成
            </el-button>
            <el-button type="default" :icon="Upload" size="small" plain @click="importTableClick"
                       v-permission="'systool:gen:list'">
                导入
            </el-button>
            <el-button type="info" :icon="Edit" size="small" plain @click="()=>{editTable(0,null)}"
                       :disabled="dialog.isBatchEditDisabled"
                       v-permission="'systool:gen:edit'">
                编辑
            </el-button>
            <el-button type="danger" :icon="Delete" size="small" plain @click="()=>{deleteTable(0, null)}"
                       :disabled="dialog.isBatchRemoveDisabled"
                       v-permission="'systool:gen:remove'">
                删除
            </el-button>
        </Toolbar>
        <data-table ref="dataTable"
                    :options="options"
                    :operates="operates"
                    :api="getGenList"
                    :columns="columns"
                    :query="selectFormModel"
                    @handle-selection-change="handleSelectionChange"
        />
        <GenEdit ref='editDlg'/>
        <el-dialog :title="input.title"
                   v-model="input.dialogFormVisible"
                   :destroy-on-close="false"
                   @close="closeDialog"
                   align-center
                   width="800px">
            <div style="padding-bottom: 4px;">
                <label style="margin-right: 5px;">过滤</label>
                <el-input v-model="selectInputModel.tableName" placeholder="表名称" style="width: 200px" clearable
                          @change="onFilter"/>
            </div>

            <data-table ref="inputDataTable"
                        :options="inputOptions"
                        :api="getGenDBList"
                        :columns="inputColumns"
                        :query="selectInputModel"
                        @handle-selection-change="handleSelectionTable"
            />

            <template #footer>
                <div class="dialog-footer">
                    <el-button type="primary" @click="submitForm" :disabled="!isCanImport">确 定</el-button>
                    <el-button @click="input.dialogFormVisible=false">取 消</el-button>
                </div>
            </template>
        </el-dialog>
    </div>
</template>
<style scoped lang="scss">

</style>
