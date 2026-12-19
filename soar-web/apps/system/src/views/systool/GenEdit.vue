<script setup lang='ts'>
import BasicInfoForm from './BasicInfoForm.vue'
import {getGenTable, type GenColumnRecord, type GenTableRecord, updateGenTable} from '@soar/system-api/systool/gen'
import GenInfoForm from './GenInfoForm.vue'
import {menuTreeSelectData, type MenuTreeNode} from '@soar/core/api/menu'
import {reactive, ref} from 'vue'
import {Edit} from '@element-plus/icons-vue'
import toast from "@soar/core/common/toast";
import type {ApiResult} from '@soar/shared';

type FormWithValidate = {
    validate: (callback: (result: boolean) => void) => void;
};

type BasicInfoExpose = {
    basicInfoForm: FormWithValidate;
};

type GenInfoValue = Partial<GenTableRecord> & {
    columns?: GenColumnRecord[];
    treeCode?: string;
    treeName?: string;
    treeParentCode?: string;
    parentMenuId?: string;
    params?: Record<string, unknown>;
};

type GenInfoExpose = {
    genInfoForm: FormWithValidate;
    gInfo: GenInfoValue;
};

// 选中选项卡的 name
const info = ref<Partial<GenTableRecord>>({tableName: "", tableComment: "", className: "", functionAuthor: "", remark: ""})
const cloumns = ref<GenColumnRecord[]>([])
const tables = ref<GenTableRecord[]>([])
const menus = ref<MenuTreeNode[]>([])
const isCanSave = ref(true)

const basicInfo = ref<BasicInfoExpose | null>(null)
const genInfo = ref<GenInfoExpose | null>(null)

const dialog = reactive<{
    dialogFormVisible: boolean,
    title: string,
}
>({
    dialogFormVisible: false,
    title: '对话框'
})

/** 提交按钮 */
function submitForm() {
    const basicForm = basicInfo.value?.basicInfoForm
    const genForm = genInfo.value?.genInfoForm
    const genTable = genInfo.value?.gInfo
    if (!basicForm || !genForm || !genTable) {
        toast.error("表单未准备好")
        return
    }
    if (isCanSave.value == false) return;
    isCanSave.value = false;
    Promise.all([basicForm, genForm].map(getFormPromise)).then(res => {
        const validateResult = res.every(item => item)
        if (validateResult) {
            //字段信息
            genTable.columns = cloumns.value
            //生成信息
            genTable.params = {
                treeCode: genTable.treeCode,
                treeName: genTable.treeName,
                treeParentCode: genTable.treeParentCode,
                parentMenuId: genTable.parentMenuId
            }
            Object.assign(genTable, {
                tableName: info.value.tableName,
                tableComment: info.value.tableComment,
                className: info.value.className,
                functionAuthor: info.value.functionAuthor,
                remark: info.value.remark,
            });
            updateGenTable(genTable as GenTableRecord).then((res: ApiResult<null>) => {
                toast.success(res.msg || "保存成功")
                if (res.code === 0) {
                    close();
                }
            }).finally(() => {
                isCanSave.value = true;
            })
        } else {
            toast.error('表单校验未通过，请重新检查提交内容')
            isCanSave.value = true;
        }
    })
}

function getFormPromise(form: FormWithValidate) {
    return new Promise<boolean>((resolve) => {
        form.validate((res: boolean) => {
            resolve(res)
        })
    })
}

/** 关闭按钮 */
function close() {
    dialog.dialogFormVisible = false
}

function initData(table: GenTableRecord) {
    cloumns.value.length = 0;
    info.value = table;
    tables.value.length = 0;
    if (table) {
        // 获取表详细信息
        getGenTable(String(table.id)).then((res: ApiResult<{ rows: GenColumnRecord[]; info: GenTableRecord; tables: GenTableRecord[] }>) => {
            cloumns.value = res.data.rows
            info.value = res.data.info
            tables.value = res.data.tables
        })
        /** 查询菜单下拉列表 */
        menuTreeSelectData().then((response: ApiResult<MenuTreeNode[]>) => {
            menus.value = response.data
        })
    }
}

const activeName = ref('basic')

function show(table: GenTableRecord) {
    dialog.title = '生成编辑 - ' + (table.tableComment || "");
    if (table) {
        initData(table);
    }
    dialog.dialogFormVisible = true;
}

defineExpose({show})
</script>
<template>
    <el-dialog :title='dialog.title'
               v-model='dialog.dialogFormVisible'
               align-center
               destroy-on-close
               width='80%'
               lock-scroll>
        <template #header>
            <div class='el-dialog-header'>
                <el-icon>
                    <Edit/>
                </el-icon>
                {{ dialog.title }}
            </div>
        </template>
        <el-tabs v-model='activeName'>
            <el-tab-pane label='基本信息' name='basic'>
                <div class='el-dialog-container'>
                    <BasicInfoForm ref='basicInfo' :info='info'/>
                </div>
            </el-tab-pane>
            <el-tab-pane label='字段信息' name='column'>
                <div class='el-dialog-container'>
                    <el-table ref='dragTable' :data='cloumns' row-key='columnId'>
                        <el-table-column label='序号' type='index' min-width='5%' class-name='allowDrag'/>
                        <el-table-column
                            label='字段列名'
                            prop='columnName'
                            min-width='10%'
                            :show-overflow-tooltip='true'
                        />
                        <el-table-column label='字段描述' min-width='10%'>
                            <template #default='scope'>
                                <el-input v-model='scope.row.columnComment'></el-input>
                            </template>
                        </el-table-column>
                        <el-table-column
                            label='物理类型'
                            prop='columnType'
                            min-width='10%'
                            :show-overflow-tooltip='true'
                        />
                        <el-table-column label='Java类型' min-width='11%'>
                            <template #default='scope'>
                                <el-select v-model='scope.row.javaType'>
                                    <el-option label='Long' value='Long'/>
                                    <el-option label='String' value='String'/>
                                    <el-option label='Integer' value='Integer'/>
                                    <el-option label='Double' value='Double'/>
                                    <el-option label='BigDecimal' value='BigDecimal'/>
                                    <el-option label='Date' value='Date'/>
                                </el-select>
                            </template>
                        </el-table-column>
                        <el-table-column label='java属性' min-width='10%'>
                            <template #default='scope'>
                                <el-input v-model='scope.row.javaField'></el-input>
                            </template>
                        </el-table-column>
                        <el-table-column label='插入' min-width='5%'>
                            <template #default='scope'>
                                <el-checkbox true-value='1' false-value='0' v-model='scope.row.isInsert'></el-checkbox>
                            </template>
                        </el-table-column>
                        <el-table-column label='编辑' min-width='5%'>
                            <template #default='scope'>
                                <el-checkbox true-value='1' false-value='0' v-model='scope.row.isEdit'></el-checkbox>
                            </template>
                        </el-table-column>
                        <el-table-column label='列表' min-width='5%'>
                            <template #default='scope'>
                                <el-checkbox true-value='1' false-value='0' v-model='scope.row.isList'></el-checkbox>
                            </template>
                        </el-table-column>
                        <el-table-column label='查询' min-width='5%'>
                            <template #default='scope'>
                                <el-checkbox true-value='1' false-value='0' v-model='scope.row.isQuery'></el-checkbox>
                            </template>
                        </el-table-column>
                        <el-table-column label='查询方式' min-width='10%'>
                            <template #default='scope'>
                                <el-select v-model='scope.row.queryType'>
                                    <el-option label='=' value='EQ'/>
                                    <el-option label='!=' value='NE'/>
                                    <el-option label='>' value='GT'/>
                                    <el-option label='>=' value='GTE'/>
                                    <el-option label='<' value='LT'/>
                                    <el-option label='<=' value='LTE'/>
                                    <el-option label='LIKE' value='LIKE'/>
                                    <el-option label='BETWEEN' value='BETWEEN'/>
                                </el-select>
                            </template>
                        </el-table-column>
                        <el-table-column label='必填' min-width='5%'>
                            <template #default='scope'>
                                <el-checkbox true-value='1' false-value='0'
                                             v-model='scope.row.isRequired'></el-checkbox>
                            </template>
                        </el-table-column>
                        <el-table-column label='显示类型' min-width='12%'>
                            <template #default='scope'>
                                <el-select v-model='scope.row.htmlType'>
                                    <el-option label='文本框' value='input'/>
                                    <el-option label='文本域' value='textarea'/>
                                    <el-option label='下拉框' value='select'/>
                                    <el-option label='单选框' value='radio'/>
                                    <el-option label='复选框' value='checkbox'/>
                                    <el-option label='日期控件' value='datetime'/>
                                    <el-option label='图片上传' value='imageUpload'/>
                                    <el-option label='文件上传' value='fileUpload'/>
                                    <el-option label='富文本控件' value='editor'/>
                                </el-select>
                            </template>
                        </el-table-column>
                    </el-table>
                </div>
            </el-tab-pane>
            <el-tab-pane label='生成信息' name='genInfo'>
                <div class='el-dialog-container'>
                    <GenInfoForm ref='genInfo' :info='info' :tables='tables' :menus='menus'/>
                </div>
            </el-tab-pane>
        </el-tabs>
        <template #footer>
            <div class='dialog-footer'>
                <el-button type='primary' size='large' @click='submitForm' :disabled="!isCanSave">保存并退出</el-button>
                <el-button size='large' @click='close()'>关闭</el-button>
            </div>
        </template>
    </el-dialog>
</template>
<style scoped lang='scss'>
.el-dialog-container {
    height: calc(100vh - 300px);
    overflow: auto;
}
</style>
