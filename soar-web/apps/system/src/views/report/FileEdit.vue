<template>
    <el-dialog
        :title="dialog.title"
        v-model="dialog.dialogFormVisible"
        @close="onClose"
        align-center
        destroy-on-close
        width="800px"
    >
        <el-form
            :model="fileModel"
            ref="fileForm"
            label-width="100px"
            :rules="fileFormRules"
        >
            <el-form-item label="编号" prop="code">
                <el-input v-model="fileModel.code" placeholder="请输入编号" />
            </el-form-item>
            <el-form-item label="报表名称" prop="name">
                <el-input
                    v-model="fileModel.name"
                    placeholder="请输入报表名称"
                />
            </el-form-item>
            <el-form-item label="显示方式" prop="showType">
                <el-select
                    v-model="fileModel.showType"
                    placeholder="请选择显示方式"
                >
                    <el-option
                        v-for="(item, index) in showTypes"
                        :value="item"
                        :label="item"
                        v-bind:key="index"
                    />
                </el-select>
            </el-form-item>
            <el-form-item label="备注" prop="name">
                <el-input
                    v-model="fileModel.remark"
                    placeholder="默认作为菜单名称"
                />
            </el-form-item>
            <el-form-item label="报表类型" prop="type">
                <el-select
                    v-model="fileModel.type"
                    placeholder="请选择报表类型"
                >
                    <el-option
                        v-for="option in dictOptions('reportTypes')"
                        :key="option.value"
                        :label="option.label"
                        :value="option.value"
                    />
                </el-select>
            </el-form-item>
            <el-form-item label="报表内容" prop="content">
                <upload-file v-model="fileModel.reportFile" :limit="1" />
            </el-form-item>
            <div class="split-line"></div>
            <el-form-item label="挂载目录" prop="type">
                <el-tree-select
                    v-model="fileModel.parentMenuId"
                    :data="dialog.treeData"
                    :filter-node-method="filterMethod"
                    check-strictly
                    filterable
                    highlight-current
                    :default-expanded-keys="[fileModel.parentMenuId]"
                    ref="treeSelect"
                />
            </el-form-item>
            <el-form-item label="挂载方式" prop="content">
                <div class="menu-attach">
                    <el-select v-model="fileModel.target">
                        <el-option
                            v-for="option in optionData"
                            :key="option.value"
                            :label="option.label"
                            :value="option.value"
                        />
                    </el-select>
                    <el-button type="danger" @click="handleMenuAttach"
                        >挂载菜单
                    </el-button>
                </div>
                <label class="menu-attach-tip">保存时不会挂载菜单，如需创建菜单，请点击"挂载菜单"按钮</label>
            </el-form-item>
        </el-form>
        <template #footer>
            <div class="dialog-footer">
                <el-button type="primary" @click="submitForm">确 定</el-button><el-button @click="dialog.dialogFormVisible = false"
                    >取 消
                </el-button>
                
            </div>
        </template>
    </el-dialog>
</template>
<script setup lang="ts">
import { nextTick, reactive, ref } from "vue";
import { addFile, updateFile } from "@soar/system-api/report/file";
import { buildMenuTree, treeSelectFilter } from "@soar/core/common/utils";
import {
    addMenu,
    infoMenu,
    menuTreeSelectData,
    removeMenu,
    type MenuTreeNode,
} from "@soar/core/api/menu";
import toast from "@soar/core/common/toast";
import useDict from "@soar/core/composables/useDict";
import type {ApiResult} from "@soar/shared";
import type {FileRecord} from "@soar/system-api/report/file";

const {dictOptions} = useDict();
const emit = defineEmits(["refresh"]);

const showTypes = ["html", "pdf", "excel"];
type FileMenuInfo = { parentId?: number | string | null; target?: string };
type FileUploadItem = { file?: number; title?: string; url?: string; name?: string };
type FileFormRecord = FileRecord & { reportFile: FileUploadItem[] | FileUploadItem | [] };
type MenuPayload = {
    parentId?: number | string | null;
    orderNum: number;
    menuType: string;
    menuName: string;
    target?: string;
    url: string;
    perms: string;
    visible: string;
    icon: string;
    component: string;
    remark: string;
};

const dialog = reactive<{
    dialogFormVisible: boolean;
    title: string;
    isEdit: boolean;
    treeData: MenuTreeNode[];
}>({
    dialogFormVisible: false,
    title: "对话框",
    isEdit: false,
    treeData: [],
});
const fileForm = ref(null);

const fileModel = reactive<FileFormRecord>({
    code: "",
    name: "",
    showType: "",
    type: "",
    content: "",
    id: null,
    createdBy: "",
    createByName: "",
    createdAt: "",
    updatedBy: "",
    updateByName: "",
    updatedAt: "",
    remark: "",
    reportFile: [],
    menuId: "",
    parentMenuId: "",
    target: "_self",
});
const fileFormRules: any = {};
const optionData = [
    { value: "_self", label: "框架内" },
    { value: "_blank", label: "新窗口" },
];

function show(title: string, isEdit: boolean, data?: FileRecord) {
    dialog.title = title;
    dialog.isEdit = isEdit;
    if (data) {
        Object.assign(fileModel, data);
    }
    menuTreeSelectData()
        .then((response: ApiResult<MenuTreeNode[]>) => {
            if (response.data) {
                dialog.treeData = buildMenuTree(response.data);
            }
            dialog.dialogFormVisible = true;
        })
        .catch((e: any) => {
            console.error(e);
        });
    if (fileModel.menuId) {
        infoMenu({ id: fileModel.menuId }).then((ret: ApiResult<FileMenuInfo>) => {
            if (ret.code == 0) {
                fileModel.parentMenuId = ret.data.parentId || "";
                fileModel.target = ret.data.target || "_self";
            }
        });
    }
}

function submitForm(): void {
    (fileForm.value as any).validate((valid: boolean) => {
        if (valid) {
            if (dialog.isEdit) {
                //编辑
                if (Array.isArray(fileModel.reportFile) && fileModel.reportFile.length > 0) {
                    fileModel.reportFile = fileModel.reportFile[0];
                }
                updateFile(fileModel)
                    .then((response: ApiResult<null>) => {
                        emit("refresh", fileModel);
                        reset();
                        dialog.dialogFormVisible = false;
                        toast.success(response.msg);
                    })
                    .catch((e: any) => {
                        if (!e.done)
                            toast.error("更新数据失败");
                    });
            } else {
                //新增
                addFile(fileModel)
                    .then((response: ApiResult<null>) => {
                        emit("refresh", fileModel);
                        reset();
                        dialog.dialogFormVisible = false;
                        toast.success(response.msg);
                    })
                    .catch((e: any) => {
                        if (!e.done)
                            toast.error("加载数据失败");
                    });
            }
        }
    });
}

/*重置表单*/
function reset(): void {
    Object.assign(fileModel, {
        code: "",
        name: "",
        showType: "",
        type: "",
        content: "",
        id: null,
        createdBy: "",
        createByName: "",
        createdAt: "",
        updatedBy: "",
        updateByName: "",
        updatedAt: "",
        remark: "",
        reportFile: [],
        target: "_self",
        menuId: "",
        parentMenuId: "",
    });
}

/*关闭对话框*/
function onClose() {
    nextTick(() => {
        reset();
    });
}

function filterMethod(txt: string, data: unknown) {
    return treeSelectFilter(txt, data);
}

function handleMenuAttach() {
    const url = "/report/preview/" + (fileModel.code || "");
    const menuName = fileModel.remark || fileModel.name;
    const menu: MenuPayload = {
        parentId: fileModel.parentMenuId,
        orderNum: 0,
        menuType: "C",
        menuName: menuName || "",
        target: fileModel.target,
        url: url,
        perms: "system:report:preview",
        visible: "1",
        icon: "",
        component: url,
        remark: menuName || "",
    };
    if (fileModel.menuId) {
        removeMenu({ ids: [Number(fileModel.menuId)] }).then(() => {
            handleAddMenu(menu);
        });
    } else {
        handleAddMenu(menu);
    }
}

function handleAddMenu(menu: MenuPayload) {
    addMenu(menu).then((ret: ApiResult<{ id?: number | string }>) => {
        if (ret.code == 0) {
            fileModel.menuId = ret.data.id || "";
            updateFile(fileModel)
                .then((response: ApiResult<null>) => {
                    emit("refresh", fileModel);
                    reset();
                    dialog.dialogFormVisible = false;
                    toast.success(response.msg);
                })
                .catch((e: any) => {
                    if (!e.done)
                        toast.error("更新挂载结果失败");
                });
            toast.success("挂载成功");
        } else {
            toast.error(ret.msg || "挂载失败");
        }
    });
}

defineExpose({ show });
</script>
<style scoped lang="scss">
.menu-attach {
    display: flex;
    flex-direction: row;
    flex: 1;

    .el-select {
        flex: 1;
    }
}

.menu-attach-tip {
    font-size: 12px;
    color: red;
}

.split-line {
    border-top: 1px dashed #dedede;
    padding: 10px 0;
}
</style>
