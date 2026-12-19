<script setup lang="ts">
import { computed, ref, watch } from "vue";
import { buildMenuTree, treeSelectFilter } from "@soar/core/common/utils";
import type { GenColumnRecord, GenTableRecord } from "@soar/system-api/systool/gen";

type GenTableType = GenTableRecord & {
    columns?: GenColumnRecord[];
};

type GenColumnType = GenColumnRecord;

type MenuTreeNode = {
    id: string | number;
    value: string | number;
    label: string;
    children?: MenuTreeNode[];
};

type GenInfoModel = Partial<GenTableRecord> & {
    options?: string | Record<string, unknown>;
    parentMenuId?: string;
    infoPage?: string;
    columns?: GenColumnRecord[];
};

const { info, tables, menus } = defineProps<{
    info: GenInfoModel;
    tables: GenTableType[];
    menus: MenuTreeNode[];
}>();

let gInfo = computed<GenInfoModel>(() => {
    if (typeof info.options == "string") {
        info.options = JSON.parse(info.options) as Record<string, unknown>;
    }
    const options = typeof info.options === "object" && info.options !== null ? info.options : undefined;
    info.parentMenuId = typeof options?.parentMenuId === "string" ? options.parentMenuId : "";
    info.infoPage = info.infoPage || "0";
    return info;
});

let _subColumns: GenColumnType[] = [];
const genInfoForm = ref(null);
const subColumns = ref(_subColumns);
const rules: any = {
    tplCategory: [
        { required: true, message: "请选择生成模板", trigger: "blur" },
    ],
    packageName: [
        { required: true, message: "请输入生成包路径", trigger: "blur" },
    ],
    moduleName: [
        { required: true, message: "请输入生成模块名", trigger: "blur" },
    ],
    businessName: [
        { required: true, message: "请输入生成业务名", trigger: "blur" },
    ],
    functionName: [
        { required: true, message: "请输入生成功能名", trigger: "blur" },
    ],
};
watch(
    () => gInfo.value.subTableName,
    (value, oldValue, onCleanup) => {
        setSubTableColumns(value);
    }
);

const clzDomain = computed(() => {
    const info = gInfo.value;
    let clz = "";
    if (info) {
        clz =
            info.packageName +
            "." +
            info.moduleName +
            ".domain." +
            info.className;
    }
    return clz;
});

/** 选择子表名触发 */
function subSelectChange(value: string) {
    gInfo.value.subTableFkName = "";
}

/** 选择生成模板触发 */
function tplSelectChange(value: string) {
    if (value !== "sub") {
        gInfo.value.subTableName = "";
        gInfo.value.subTableFkName = "";
    }
}

/** 设置关联外键 */
function setSubTableColumns(value?: string) {
    for (let item in tables) {
        const name = tables[item].tableName;
        if (value === name) {
            subColumns.value = tables[item].columns || [];
            break;
        }
    }
}

function filterMethod(txt: string, data: MenuTreeNode) {
    return treeSelectFilter(txt, data);
}

defineExpose({ genInfoForm, gInfo });
</script>
<template>
    <el-form ref="genInfoForm" :model="gInfo" :rules="rules" label-width="20px">
        <el-card>
            <el-row>
                <el-col :span="12">
                    <el-form-item prop="tplCategory">
                        <span>生成模板</span>
                        <el-select
                            v-model="gInfo.tplCategory"
                            @change="tplSelectChange"
                        >
                            <el-option label="单表（增删改查）" value="crud" />
                            <el-option label="树表（增删改查）" value="tree" />
                            <el-option label="主子表（增删改查）" value="sub" />
                        </el-select>
                    </el-form-item>
                </el-col>
                <el-col :span="12">
                    <el-form-item prop="packageName">
                        <span>
                            生成包路径
                            <el-tooltip
                                content="生成在哪个java包下，例如 com.ty.system"
                                placement="top"
                            >
                                <i class="el-icon-question"></i>
                            </el-tooltip>
                        </span>
                        <el-input v-model="gInfo.packageName" />
                    </el-form-item>
                </el-col>
                <el-col :span="12">
                    <el-form-item prop="moduleName">
                        <span>
                            生成模块名
                            <el-tooltip
                                content="可理解为子系统名，例如 system"
                                placement="top"
                            >
                                <i class="el-icon-question"></i>
                            </el-tooltip>
                        </span>
                        <el-input v-model="gInfo.moduleName" />
                    </el-form-item>
                </el-col>
                <el-col :span="12">
                    <el-form-item prop="businessName">
                        <span>
                            生成业务名
                            <el-tooltip
                                content="可理解为功能英文名，例如 user"
                                placement="top"
                            >
                                <i class="el-icon-question"></i>
                            </el-tooltip>
                        </span>
                        <el-input v-model="gInfo.businessName" />
                    </el-form-item>
                </el-col>
                <el-col :span="12">
                    <el-form-item prop="functionName">
                        <span>
                            生成功能名
                            <el-tooltip
                                content="用作类描述，例如 用户"
                                placement="top"
                            >
                                <i class="el-icon-question"></i>
                            </el-tooltip>
                        </span>
                        <el-input v-model="gInfo.functionName" />
                    </el-form-item>
                </el-col>
                <el-col :span="12">
                    <el-form-item>
                        <span>
                            上级菜单
                            <el-tooltip
                                content="分配到指定菜单下，例如 系统管理"
                                placement="top"
                            >
                                <i class="el-icon-question"></i>
                            </el-tooltip>
                        </span>
                        <el-tree-select
                            v-model="gInfo.parentMenuId"
                            :data="buildMenuTree(menus)"
                            :render-after-expand="false"
                            :filter-node-method="filterMethod"
                            check-strictly
                            filterable
                            placeholder="请选择系统菜单"
                        />
                    </el-form-item>
                </el-col>
                <el-col :span="24">
                    <el-form-item prop="genType">
                        <span>
                            生成代码方式
                            <el-tooltip
                                content="默认为zip压缩包下载，也可以自定义生成路径"
                                placement="top"
                            >
                                <i class="el-icon-question"></i>
                            </el-tooltip>
                        </span>
                        <el-radio v-model="gInfo.genType" value="0"
                            >zip压缩包</el-radio
                        >
                        <el-radio v-model="gInfo.genType" value="1"
                            >自定义路径</el-radio
                        >
                    </el-form-item>
                    <el-form-item>
                        <span>预览：生成Java文件实体类名：</span
                        ><span>{{ clzDomain }}</span>
                    </el-form-item>
                </el-col>
                <el-col :span="24" v-if="gInfo.genType == '1'">
                    <el-form-item prop="genPath">
                        <span>
                            自定义路径
                            <el-tooltip
                                content="填写磁盘绝对路径，若不填写，则生成到当前Web项目下"
                                placement="top"
                            >
                                <i class="el-icon-question"></i>
                            </el-tooltip>
                        </span>
                        <el-input v-model="gInfo.genPath">
                            <template #append>
                                <el-dropdown>
                                    <el-button type="primary">
                                        最近路径快速选择
                                        <i
                                            class="el-icon-arrow-down el-icon--right"
                                        ></i>
                                    </el-button>
                                    <template #dropdown>
                                        <el-dropdown-menu>
                                            <el-dropdown-item
                                                @click="gInfo.genPath = '/'"
                                                >恢复默认的生成基础路径</el-dropdown-item
                                            >
                                        </el-dropdown-menu>
                                    </template>
                                </el-dropdown>
                            </template>
                        </el-input>
                    </el-form-item>
                </el-col>
                <el-col :span="24">
                    <el-form-item prop="genType">
                        <span>
                            是否需要生成详情页面
                            <el-tooltip
                                content="在列表不能显示完全内容的时候，可以通过详情页面查看完整数据"
                                placement="top"
                            >
                                <i class="el-icon-question"></i>
                            </el-tooltip>
                        </span>
                        <el-radio v-model="gInfo.infoPage" value="0"
                            >不需要</el-radio
                        >
                        <el-radio v-model="gInfo.infoPage" value="1"
                            >需要</el-radio
                        >
                    </el-form-item>
                </el-col>
            </el-row>
        </el-card>
        <el-card style="margin-top: 10px" v-show="gInfo.tplCategory === 'tree'">
            <template #header><h4 class="form-header">其他信息</h4></template>
            <el-row>
                <el-col :span="12">
                    <el-form-item>
                        <span>
                            树编码字段
                            <el-tooltip
                                content="树显示的编码字段名， 如：dept_id"
                                placement="top"
                            >
                                <i class="el-icon-question"></i>
                            </el-tooltip>
                        </span>
                        <el-select
                            v-model="gInfo.treeCode"
                            placeholder="请选择"
                        >
                            <el-option
                                v-for="(column, index) in gInfo.columns"
                                :key="index"
                                :label="
                                    column.columnName +
                                    '：' +
                                    (column.columnComment || '')
                                "
                                :value="column.columnName || ''"
                            />
                        </el-select>
                    </el-form-item>
                </el-col>
                <el-col :span="12">
                    <el-form-item>
                        <span>
                            树父编码字段
                            <el-tooltip
                                content="树显示的父编码字段名， 如：parent_Id"
                                placement="top"
                            >
                                <i class="el-icon-question"></i>
                            </el-tooltip>
                        </span>
                        <el-select
                            v-model="gInfo.treeParentCode"
                            placeholder="请选择"
                        >
                            <el-option
                                v-for="(column, index) in gInfo.columns"
                                :key="index"
                                :label="
                                    column.columnName +
                                    '：' +
                                    (column.columnComment || '')
                                "
                                :value="column.columnName || ''"
                            />
                        </el-select>
                    </el-form-item>
                </el-col>
                <el-col :span="12">
                    <el-form-item>
                        <span>
                            树名称字段
                            <el-tooltip
                                content="树节点的显示名称字段名， 如：dept_name"
                                placement="top"
                            >
                                <i class="el-icon-question"></i>
                            </el-tooltip>
                        </span>
                        <el-select
                            v-model="gInfo.treeName"
                            placeholder="请选择"
                        >
                            <el-option
                                v-for="(column, index) in gInfo.columns"
                                :key="index"
                                :label="
                                    column.columnName +
                                    '：' +
                                    (column.columnComment || '')
                                "
                                :value="column.columnName || ''"
                            />
                        </el-select>
                    </el-form-item>
                </el-col>
            </el-row>
        </el-card>
        <el-card style="margin-top: 10px" v-show="gInfo.tplCategory === 'sub'">
            <template #header><h4 class="form-header">关联信息</h4></template>
            <el-row>
                <el-col :span="12">
                    <el-form-item>
                        <span>
                            关联子表的表名
                            <el-tooltip
                                content="关联子表的表名， 如：sys_user"
                                placement="top"
                            >
                                <i class="el-icon-question"></i>
                            </el-tooltip>
                        </span>
                        <el-select
                            v-model="gInfo.subTableName"
                            placeholder="请选择"
                            @change="subSelectChange"
                        >
                            <el-option
                                v-for="(table, index) in tables"
                                :key="index"
                                :label="
                                    table.tableName + '：' + table.tableComment
                                "
                                :value="table.tableName"
                            />
                        </el-select>
                    </el-form-item>
                </el-col>
                <el-col :span="12">
                    <el-form-item>
                        <span>
                            子表关联的外键名
                            <el-tooltip
                                content="子表关联的外键名， 如：user_id"
                                placement="top"
                            >
                                <i class="el-icon-question"></i>
                            </el-tooltip>
                        </span>
                        <el-select
                            v-model="gInfo.subTableFkName"
                            placeholder="请选择"
                        >
                            <el-option
                                v-for="(column, index) in subColumns"
                                :key="index"
                                :label="
                                    column.columnName +
                                    '：' +
                                    column.columnComment
                                "
                                :value="column.columnName"
                            />
                        </el-select>
                    </el-form-item>
                </el-col>
            </el-row>
        </el-card>
    </el-form>
</template>
<style scoped lang="scss"></style>
