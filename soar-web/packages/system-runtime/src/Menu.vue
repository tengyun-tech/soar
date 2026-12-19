<script setup lang="ts">
import Toolbar from "@soar/component/Toolbar.vue";
import TreeTable from "@soar/component/treeTable/index.vue";
import {
    addMenu,
    checkMenuNameUnique,
    getMenuTreeData,
    menuTreeSelectData,
    removeMenu,
    updateMenu,
    type CheckMenuNameUniqueParams,
    type MenuRecord,
    type MenuTreeNode,
    type MenuTreeQueryParams,
} from "@soar/core/api/menu";
import {buildMenuTree, treeSelectFilter, validateForm,} from "@soar/core/common/utils";
import {h, nextTick, reactive, ref} from "vue";
import EIcon from "@soar/component/eIcon/e-icon.vue";
import {ElForm, ElTag} from "element-plus";
import type {FormInstance, FormRules} from "element-plus";
import {Delete, Edit, Plus, Refresh, Search, CopyDocument} from "@element-plus/icons-vue";
import toast from "@soar/core/common/toast";
import {useUserStore} from "@soar/core/stores";
import type {ApiResult} from "@soar/shared";
import type {DataTableColumnType} from "@soar/component/dataTable/DataTableType";

type MenuFormModel = MenuRecord & {
    id: number | string | null;
    parentId: number | string;
    visible: string;
    remark: string;
    children: MenuRecord[] | null;
};

type RequestError = {
    done?: boolean;
    data?: unknown;
};

const data = reactive<MenuRecord[]>([]);
const menuForm = ref<FormInstance | null>(null);
const columns: DataTableColumnType[] = [
    {
        label: "名称",
        prop: "menuName",
    },
    {
        label: "排序",
        prop: "orderNum",
    },
    {
        label: "菜单地址",
        prop: "url",
    },
    {
        label: "目标方式",
        prop: "target",
        formatter: (item: MenuRecord) => {
            if (!item || item.target == "_self") return "框架内";
            if (item.target == "_blank") return "新窗口";
            return item.target || "";
        },
    },
    {
        label: "图标",
        prop: "icon",
        render: function (createElement: typeof h, row: { row: MenuRecord }) {
            if (row && row.row && row.row.icon) {
                return createElement(
                    EIcon,
                    {
                        iconName: row.row.icon,
                    },
                    () => ""
                );
            }
        },
    },
    {
        label: "可见",
        prop: "visible",
        sortable: "custom",
        render: function (createElement: typeof h, row: { row: MenuRecord }) {
            if (row && row.row && (row.row.visible === "1" || row.row.visible === true)) {
                return createElement(
                    ElTag,
                    {
                        type: "success",
                    },
                    () => "显示"
                );
            } else if (row && row.row && (row.row.visible === "0" || row.row.visible === false)) {
                return createElement(
                    ElTag,
                    {
                        type: "warning",
                    },
                    () => "隐藏"
                );
            } else {
                return createElement("div", {}, [""]);
            }
        },
    },
    {
        label: "类型",
        prop: "menuType",
        render: function (createElement: typeof h, row: { row: MenuRecord }) {
            if (row && row.row && row.row.menuType === "M") {
                return createElement(
                    ElTag,
                    {
                        type: "success",
                    },
                    () => "目录"
                );
            } else if (row && row.row && row.row.menuType === "C") {
                return createElement(
                    ElTag,
                    {
                        type: "info",
                    },
                    () => "菜单"
                );
            } else if (row && row.row && row.row.menuType === "F") {
                return createElement(
                    ElTag,
                    {
                        type: "warning",
                    },
                    () => "按钮"
                );
            } else {
                return createElement(
                    ElTag,
                    {
                        type: "danger",
                    },
                    () => "未知"
                );
            }
        },
    },
    {
        label: "权限标识",
        prop: "perms",
    },
];
const operates = {
    width: 200,
    fixed: "right",
    list: [
        {
            label: "编辑",
            type: "warning",
            icon: Edit,
            plain: true,
            disabled: (index: number, row: MenuRecord) => {
                return false;
            },
            permission: "system:menu:edit",
            method: (index: number, row: MenuRecord) => {
                handleEdit(index, row);
            },
        },
        {
            label: "删除",
            type: "danger",
            icon: Delete,
            plain: true,
            disabled: (index: number, row: MenuRecord) => {
                return false;
            },
            permission: "system:menu:remove",
            method: (index: number, row: MenuRecord) => {
                handleDelete(index, row);
            },
        },
    ],
};
const selectFormModel = reactive<MenuTreeQueryParams>({
    menuName: ""
});
const dialog = reactive<{
    dialogFormVisible: boolean;
    title: string;
    isEdit: boolean;
    isBatchEditDisabled: boolean;
    isBatchRemoveDisabled: boolean;
    formData: MenuRecord[];
    treeData: MenuTreeNode[];
}>({
    dialogFormVisible: false,
    title: "对话框",
    isEdit: false,
    isBatchEditDisabled: true,
    isBatchRemoveDisabled: true,
    formData: [],
    treeData: [],
});
const menuModel = reactive<MenuFormModel>({
    id: null,
    parentId: "",
    orderNum: 1,
    menuType: "M",
    menuName: "",
    url: "",
    perms: "",
    visible: "1",
    icon: "",
    component: "",
    target: "",
    redirect: "",
    remark: "",
    children: [],
});
const menuFormRules: FormRules<typeof menuModel> = {
    menuName: [
        {required: true, message: "菜单名称不能为空", trigger: ["blur"]},
        {validator: validateMenuNameUnique, trigger: "blur"},
    ],
    menuType: [
        {required: true, message: "菜单类型不能为空", trigger: ["blur"]},
    ],
    url: [{required: true, message: "菜单地址不能为空", trigger: ["blur"]}],
    perms: [{required: true, message: "权限标识不能为空", trigger: ["blur"]}],
    orderNum: [
        {required: true, message: "显示排序不能为空", trigger: ["blur"]},
    ],
    visible: [
        {required: true, message: "菜单状态不能为空", trigger: ["blur"]},
    ],
};

const iconOptions = {
    FontAwesome: true,
};

function normalizeMenuVisible(visible: MenuRecord["visible"]): string {
    return visible === true || visible === "1" || visible === "true" ? "true" : "false";
}

function openMenuDialog(response: ApiResult<MenuTreeNode[]>): void {
    menuModel.menuType = menuModel.menuType || "M";
    menuModel.orderNum = menuModel.orderNum || 1;
    if (response.data) {
        dialog.treeData = buildMenuTree(response.data) as MenuTreeNode[];
    }
    dialog.dialogFormVisible = true;
}

/*新增*/
function handleAdd(): void {
    dialog.title = "添加菜单";
    dialog.isEdit = false;
    reset();
    let id = "";
    let parentId = "";
    if (dialog.formData.length > 0) {
        //取第一个
        id = String(dialog.formData[0].id ?? "");
        parentId = String(dialog.formData[0].parentId ?? "");
        if (dialog.formData.length > 1) {
            //找上级
            for (let i = 1; i < dialog.formData.length; i++) {
                if (parentId == String(dialog.formData[i].id ?? "")) {
                    //找到了上级，切换到这个菜单
                    id = String(dialog.formData[i].id ?? "");
                    parentId = String(dialog.formData[i].parentId ?? "");
                }
            }
        }
        menuModel.parentId = id;
    }
    menuTreeSelectData()
        .then((response: ApiResult<MenuTreeNode[]>) => {
            menuModel.menuType = "M";
            menuModel.orderNum = 1;
            openMenuDialog(response);
        })
        .catch((e) => {
            console.error(e);
        });
}

/**
 * 复制
 * @param index
 * @param row
 */
function handleCopy(index?: number, row?: MenuRecord | null): void {
    dialog.title = "编辑菜单";
    dialog.isEdit = false;
    menuTreeSelectData()
        .then((response: ApiResult<MenuTreeNode[]>) => {
            const currentMenu = row ?? dialog.formData[0];
            if (!currentMenu) {
                return;
            }
            Object.assign(menuModel, currentMenu);
            menuModel.id = "";
            menuModel.id = null;
            menuModel.children = [];
            menuModel.visible = normalizeMenuVisible(menuModel.visible);
            openMenuDialog(response);
        })
        .catch((e: RequestError) => {
            console.error(e);
        });
}
/*编辑*/
function handleEdit(index: number, row: MenuRecord | null): void {
    dialog.title = "编辑菜单";
    dialog.isEdit = true;
    menuTreeSelectData()
        .then((response: ApiResult<MenuTreeNode[]>) => {
            const currentMenu = row ?? dialog.formData[0];
            if (!currentMenu) {
                return;
            }
            Object.assign(menuModel, currentMenu);
            menuModel.visible = normalizeMenuVisible(menuModel.visible);
            openMenuDialog(response);
        })
        .catch((e: RequestError) => {
            console.error(e);
        });
}

/*删除*/
function handleDelete(index: number, row: MenuRecord): void {
    if (typeof row.id !== "number") {
        return;
    }
    const menuId = row.id;
    toast.confirm("确定要删除该选项？", "警告", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
    })
        .then(() => {
            return removeMenu({ids: [menuId]});
        })
        .then((response: ApiResult<null>) => {
            getData();
            toast.success(response.msg);
        })
        .catch((e: RequestError | "cancel") => {
            if (e !== "cancel") {
                console.error(e);
                if (!e.done) toast.error("删除失败");
            }
        });
}

function submitForm(): void {
    menuForm.value?.validate((valid: boolean) => {
        if (valid) {
            const payload: MenuRecord = {...menuModel};
            switch (payload.menuType) {
                case "M":
                    payload.component = "Layout";
                    delete payload.perms;
                    break;
                case "C":
                    delete payload.redirect;
                    break;
                case "F":
                    delete payload.url;
                    delete payload.icon;
                    delete payload.component;
                    delete payload.redirect;
                    break;
            }
            delete payload.children;

            if (dialog.isEdit) {
                //编辑
                updateMenu(payload)
                    .then((response: ApiResult<null>) => {
                        getData().then(() => {
                            reset();
                        });
                        dialog.dialogFormVisible = false;
                        toast.success(response.msg);
                    })
                    .catch((e: RequestError) => {
                        console.error(e);
                        validateForm(e.data as any, menuForm.value as unknown as typeof ElForm, menuFormRules);
                    });
            } else {
                //新增
                addMenu(payload)
                    .then((response: ApiResult<{ id?: number | string }>) => {
                        getData().then(() => {
                            reset();
                        });
                        dialog.dialogFormVisible = false;
                        toast.success(response.msg);
                    })
                    .catch((e: RequestError) => {
                        console.error(e);
                        validateForm(e.data as any, menuForm.value as unknown as typeof ElForm, menuFormRules);
                    });
            }
        }
    });
}

/*验证菜单名称是否唯一*/
function validateMenuNameUnique(rule: unknown, value: string, callback: (error?: Error) => void): void {
    const params: CheckMenuNameUniqueParams = {
        menuName: value,
        id: menuModel.id,
        parentId: menuModel.parentId,
    };
    checkMenuNameUnique(params)
        .then((res: ApiResult<boolean>) => {
            if (res.data) {
                callback();
            } else {
                callback(new Error("菜单已经存在"));
            }
        })
        .catch((err: unknown) => {
            console.log(err);
            callback(new Error("菜单已经存在"));
        });
}

/*选中事件*/
function handleSelectionChange(val: MenuRecord[]): void {
    if (val) {
        dialog.isBatchRemoveDisabled = val.length <= 0;
        dialog.isBatchEditDisabled = val.length !== 1;
    }
    dialog.formData = val;
}

/*批量删除*/
function handleBatchDelete(): void {
    //删除
    toast.confirm("确定要删除选定选项？", "警告", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning",
    })
        .then(() => {
            const ids = dialog.formData
                .map((item) => item.id)
                .filter((id): id is number => typeof id === "number");
            return removeMenu({ids: ids});
        })
        .then((response: ApiResult<null>) => {
            getData();
            toast.success(response.msg);
        })
        .catch((e: RequestError | "cancel") => {
            if (e !== "cancel") {
                console.error(e);
                if (!e.done) toast.error("删除失败");
            }
        });
}

function filterMethod(txt: string, data: MenuTreeNode): boolean {
    return treeSelectFilter(txt, data);
}

function getData(): Promise<void> {
    return getMenuTreeData(selectFormModel)
        .then((response: ApiResult<MenuRecord[]>) => {
            data.length = 0;
            Object.assign(data, response.data || []);
        })
        .catch((e: RequestError) => {
            console.error(e);
        });
}

/*搜索*/
function onSearch(): void {
    getData();
}

function onRefreshSelectForm(): void {
    reset();
}

function onLoadMenu(): void {
    useUserStore().loadUserInfo();
}

/*重置表单*/
function reset(): void {
    Object.assign(menuModel, {
        id: null,
        parentId: "",
        orderNum: 1,
        menuType: "M",
        menuName: "",
        url: "",
        perms: "",
        visible: "1",
        icon: "",
        component: "",
        target: "",
        redirect: "",
        remark: "",
        children: [],
    });
}

/*关闭对话框*/
function closeDialog(): void {
    nextTick(() => {
        reset();
    });
}

function typeChange(val: string): void {
    nextTick(() => {
        menuModel.menuType = val;
    });
}

getData();
</script>
<template>
    <div class="tableRow">
        <el-row class='select-list' v-permission="'system:menu:list'">
            <el-form :inline='true' ref='selectForm' :model='selectFormModel' :label-position="'right'"
                     label-width='80px'
                     class='query-form' @submit.prevent>
                <el-form-item label='名称' prop='code'>
                    <el-input v-model='selectFormModel.menuName' placeholder='请输入菜单名称' style='width: 200px'
                              clearable
                              @keyup.enter='onSearch'/>
                </el-form-item>
                <el-form-item>
                    <el-button type='primary' :icon='Search' @click='onSearch'>搜索</el-button>
                    <el-button type='warning' :icon='Refresh' @click='onRefreshSelectForm'>重置</el-button>
                    <el-button type='success' :icon='Refresh' @click='onLoadMenu'>重新加载系统菜单</el-button>
                </el-form-item>
            </el-form>
        </el-row>
        <Toolbar>
            <el-button
                type="primary"
                :icon="Plus"
                plain
                @click="handleAdd"
                size="small"
                v-permission="'system:menu:add'"
            >
                新增
            </el-button>
            <el-button
                type="info"
                :icon="Edit"
                :disabled="dialog.isBatchEditDisabled"
                plain
                size="small"
                @click="
                    () => {
                        handleEdit(0, null);
                    }
                "
                v-permission="'system:menu:edit'"
            >
                编辑
            </el-button>
            <el-button
                type="danger"
                :icon="Delete"
                :disabled="dialog.isBatchRemoveDisabled"
                plain
                size="small"
                @click="handleBatchDelete"
                v-permission="'system:menu:remove'"
            >
                删除
            </el-button>
            <el-button
                type="success"
                :icon="CopyDocument"
                :disabled="dialog.isBatchRemoveDisabled"
                plain
                size="small"
                @click="handleCopy"
                v-permission="'system:menu:remove'"
            >
                复制
            </el-button>
        </Toolbar>
        <tree-table
            :columns="columns"
            :data="data"
            :operates="operates"
            @handle-selection-change="handleSelectionChange"
        />
        <el-dialog
            :title="dialog.title"
            v-model="dialog.dialogFormVisible"
            :destroy-on-close="false"
            @close="closeDialog"
            align-center
            width="600px"
        >
            <template #header>
                <div class="el-dialog-header">
                    <el-icon>
                        <Edit/>
                    </el-icon>
                    {{ dialog.title }}
                </div>
            </template>
            <div class="el-dialog-container">
                <el-form
                    :model="menuModel"
                    ref="menuForm"
                    label-width="100px"
                    :rules="menuFormRules"
                >
                    <el-form-item label="菜单类型" prop="menuType">
                        <el-radio-group
                            v-model="menuModel.menuType"
                            @change="typeChange"
                        >
                            <el-radio value="M">目录</el-radio>
                            <el-radio value="C">菜单</el-radio>
                            <el-radio value="F">按钮</el-radio>
                        </el-radio-group>
                    </el-form-item>
                    <el-form-item label="上级菜单" prop="parentId">
                        <!--el-tree-select  文档地址 https://ayiaq1.github.io/el-tree-select/website/#/components/ElTreeSelect-->
                        <el-tree-select
                            v-model="menuModel.parentId"
                            :data="dialog.treeData"
                            :filter-node-method="filterMethod"
                            check-strictly
                            filterable
                            highlight-current
                            :default-expanded-keys="[menuModel.parentId]"
                            ref="treeSelect"
                        />
                    </el-form-item>
                    <el-form-item label="菜单名称" prop="menuName">
                        <el-input
                            v-model="menuModel.menuName"
                            placeholder="菜单名称"
                        />
                    </el-form-item>
                    <el-form-item
                        label="菜单地址"
                        prop="url"
                        v-if="
                            menuModel.menuType !== 'F' ||
                            menuModel.menuType == 'F'
                        "
                    >
                        <el-input
                            v-model="menuModel.url"
                            placeholder="菜单地址"
                        />
                    </el-form-item>
                    <el-form-item
                        label="目标方式"
                        prop="url"
                        v-if="menuModel.menuType == 'C'"
                    >
                        <el-select
                            v-model="menuModel.target"
                            placeholder="请选择目标方式"
                        >
                            <el-option value="_self" label="框架内"/>
                            <el-option value="_blank" label="新窗口"/>
                        </el-select>
                    </el-form-item>
                    <el-form-item
                        label="权限标识"
                        prop="perms"
                        v-if="menuModel.menuType !== 'M'"
                    >
                        <el-input
                            v-model="menuModel.perms"
                            placeholder="权限标识"
                        />
                    </el-form-item>
                    <el-form-item label="显示排序" prop="orderNum">
                        <el-input-number
                            v-model="menuModel.orderNum"
                            value="1"
                            :min="1"
                            label="显示顺序"
                        />
                    </el-form-item>
                    <el-form-item
                        label="菜单状态"
                        v-if="menuModel.menuType !== 'F'"
                        prop="visible"
                    >
                        <el-switch
                            v-model="menuModel.visible"
                            active-color="#13ce66"
                            inactive-color="#ff4949"
                            active-text="显示"
                            inactive-text="隐藏"
                            active-value="true"
                            inactive-value="false"
                        />
                    </el-form-item>
                    <el-form-item
                        label="图标"
                        prop="icon"
                        v-if="
                            menuModel.menuType === 'M' ||
                            menuModel.menuType === 'C'
                        "
                    >
                        <e-icon-picker
                            v-model="menuModel.icon"
                            :options="iconOptions"
                        />
                    </el-form-item>
                    <el-form-item
                        label="组件路径"
                        prop="component"
                        v-if="
                            menuModel.menuType === 'C' ||
                            menuModel.menuType == 'F'
                        "
                    >
                        <el-input
                            v-model="menuModel.component"
                            placeholder="组件路径"
                        />
                    </el-form-item>
                    <el-form-item
                        label="默认路径"
                        prop="redirect"
                        v-if="menuModel.menuType === 'M'"
                    >
                        <el-input
                            v-model="menuModel.redirect"
                            placeholder="默认路径"
                        />
                    </el-form-item>
                    <el-form-item label="备注" prop="remark">
                        <el-input
                            v-model="menuModel.remark"
                            placeholder="备注"
                            maxlength="100"
                        />
                    </el-form-item>
                </el-form>
            </div>
            <template #footer>
                <div class="dialog-footer">
                    <el-button type="primary" @click="submitForm"
                    >确 定
                    </el-button
                    >
                    <el-button @click="dialog.dialogFormVisible = false"
                    >取 消
                    </el-button
                    >
                </div>
            </template>
        </el-dialog>
    </div>
</template>
<style scoped lang="scss">
.el-dialog-container {
    height: 60vh;
    overflow: auto;
}
</style>
