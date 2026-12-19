<script setup lang="ts">
import Toolbar from "@soar/component/Toolbar.vue";
import DataTable from "@soar/component/dataTable/DataTable.vue";
import {
    Delete,
    Edit,
    Plus,
    Upload,
    Download,
    Search,
    Refresh,
    Key, Switch, Select
} from "@element-plus/icons-vue";
import {
    addUser,
    checkEmailUnique,
    checkPhoneUnique,
    checkUserNameUnique,
    downloadUserImportTemplate,
    exportUser,
    getUserImportUrl,
    getUserList,
    getUserRoleAndPost,
    removeUser,
    resetPwd,
    updateUser,
    type UserDetailQueryParams,
    type UserListQueryParams,
    type UserPayload,
    type UserPostRecord,
    type UserRoleAndPostResponse,
    type UserRoleRecord,
} from "@soar/core/api/user";
import { getPostList } from "@soar/system-api/system/post";
import { getRoleList } from "@soar/system-api/system/role";
import { maskPhoneNumber } from "@soar/shared/utils/mask";
import {download, resetForm, validateClear, validateForm} from "@soar/core/common/utils";
import { computed, h, nextTick, reactive, ref } from "vue";
import { ElForm, ElTag } from "element-plus";
import type {FormInstance, FormRules} from "element-plus";
import { useUserStore } from "@soar/core/stores";
import toast from "@soar/core/common/toast";
import useDict from "@soar/core/composables/useDict";
import DeptTreeSelect from "@soar/component/DeptTreeSelect.vue";
import OrgSelect from "@soar/component/OrgSelect.vue";
import type {PostRecord} from "@soar/system-api/system/post";
import type {RoleRecord} from "@soar/system-api/system/role";
import type {ApiResult, PageResult} from "@soar/shared";
import type {DataTableColumnType, DataTableOptionsType} from "@soar/component/dataTable/DataTableType";

type RefreshableTableRef = {
    refresh: () => void;
    exportData: () => void;
};

type UploadRef = {
    submit: () => void;
    clearFiles: () => void;
};

type RequestError = {
    data?: unknown;
    done?: boolean;
};

type UserQueryModel = Omit<UserListQueryParams, "orgId" | "deptId" | "userType" | "status" | "sex"> & {
    userType: string;
    orgId: number | null;
    deptId: string;
    status: string;
    sex: string;
    orderByColumn: string;
    isAsc: string;
};

type UserFormModel = Omit<UserPayload, "orgId" | "deptId"> & {
    orgId: number | null;
    deptId: number | null;
};

const userStore = useUserStore();
const userForm = ref<FormInstance | null>(null);
const selectForm = ref<FormInstance | null>(null);
const dataTable = ref<RefreshableTableRef | null>(null);
const upload = ref<UploadRef | null>(null);

const {dictOptions} = useDict();

const src = getUserImportUrl();

const headers: Record<string, string> = {
    Authorization: userStore.token
};

const isSuperAdmin = computed(() => {
    return userStore.userInfo?.superAdmin === true;
});

const columns: DataTableColumnType[] = [
    { label: "ID", prop: "id", align: "center", show: false },
    { label: "用户名", prop: "userName", align: "center" },
    { label: "姓名", prop: "name", align: "center", width: "80px" },
    {
        label: "部门",
        prop: "deptName", minWidth: 200
    },
    {
        label: "类型",
        prop: "userType",
        dictType: "userTypes",
        align: "center",
        showOverflowTooltip: true
    },
    {
        label: "手机",
        prop: "phoneNumber",
        align: "center",
        showOverflowTooltip: true,
        formatter: function(row: UserPayload) {
            return maskPhoneNumber(row?.phoneNumber || "");
        }
    },
    {
        label: "性别",
        prop: "sex",
        width: "60px",
        align: "center",
        formatter: function(row: UserPayload) {
            if (row && row.sex === "0") {
                return "男";
            } else if (row && row.sex === "1") {
                return "女";
            } else {
                return "保密";
            }
        }
    },
    {
        label: "状态",
        prop: "status", width: "80px",
        align: "center",
        render: function(createElement: typeof h, row: { row: UserPayload }) {
            if (row && row.row && row.row.status === 0) {
                return createElement(
                    ElTag,
                    {
                        type: "success"
                    },
                    () => "正常"
                );
            } else if (row && row.row && row.row.status === 2) {
                return createElement(
                    ElTag,
                    {
                        type: "info"
                    },
                    () => "待审核"
                );
            } else if (row && row.row && row.row.status === 1) {
                return createElement(
                    ElTag,
                    {
                        type: "warning"
                    },
                    () => "停用"
                );
            } else {
                return createElement(
                    ElTag,
                    {
                        type: "danger"
                    },
                    () => "未知"
                );
            }
        }
    },
    {
        label: "创建时间",
        prop: "createdAt",
        sortable: "custom",
        width: 160,
        align: "center",
        showOverflowTooltip: true
    },
    {
        label: "备注",
        prop: "remark",
        showOverflowTooltip: true, show: false
    }
];

// table 的参数
const options: DataTableOptionsType = {
    stripe: true, // 是否为斑马纹 table
    loading: false, // 是否添加表格loading加载动画
    highlightCurrentRow: true, // 是否支持当前行高亮显示
    multipleSelect: true, // 是否支持列表项选中功能
    border: true,
    canFetch: true, //是否加载表格
};

//按钮操作组
const operates = {
    title: "操作",
    width: "150px",
    fixed: "right",
    list: [
        {
            label: "编辑",
            type: "warning",
            icon: Edit,
            plain: true,
            show: (index: number, row: UserPayload) => {
                return row.delFlag == 0;
            },
            disabled: (index: number, row: UserPayload) => {
                return row && row.id === 1;
            },
            permission: "system:user:edit",
            method: (index: number, row: UserPayload) => {
                handleEdit(index, row);
            }
        },
        {
            label: "更多",
            type: "warning",
            plain: true,
            children: [
                {
                    label: "删除",
                    type: "danger",
                    icon: Delete,
                    plain: true,
                    disabled: (index: number, row: UserPayload) => {
                        return row && row.id === 1;
                    },
                    permission: "system:user:remove",
                    method: (index: number, row: UserPayload) => {
                        handleDelete(index, row);
                    }
                },
                {
                    label: "通过审核",
                    type: "success",
                    icon: Select,
                    plain: true,
                    show: (index: number, row: UserPayload) => {
                        return row.delFlag == 0 && row.status === 2;
                    },
                    disabled: (index: number, row: UserPayload) => {
                        return row && row.id === 1;
                    },
                    permission: "system:user:edit",
                    method: (index: number, row: UserPayload) => {
                        handleApprove(index, row);
                    }
                },
                {
                    label: "重置密码",
                    type: "primary",
                    icon: Key,
                    plain: true,
                    show: (index: number, row: UserPayload) => {
                        return row.delFlag == 0;
                    },
                    disabled: (index: number, row: UserPayload) => {
                        return row && row.id === 1;
                    },
                    permission: "system:user:edit",
                    method: (index: number, row: UserPayload) => {
                        handleReset(index, row);
                    }
                },
                {
                    label: "恢复",
                    type: "success",
                    icon: Refresh,
                    plain: true,
                    show: (index: number, row: UserPayload) => {
                        return row.delFlag == 1;
                    },
                    disabled: (index: number, row: UserPayload) => {
                        return row && row.id === 1;
                    },
                    permission: "system:user:edit",
                    method: (index: number, row: UserPayload) => {
                        handleRestore(index, row);
                    }
                }
            ]
        }
    ]
};

const selectFormModel = reactive<UserQueryModel>({
    userName: "",
    userType: "",
    name: "",
    orgId: null,
    deptId: "",
    status: "",
    phoneNumber: "",
    sex: "",
    pageNum: null,
    pageSize: null,
    orderByColumn: "id",
    isAsc: "asc",
    delFlag: 0
});
const dialog = reactive<{
    dialogFormVisible: boolean;
    dialogImportVisible: boolean;
    title: string;
    isEdit: boolean;
    isBatchEditDisabled: boolean;
    isBatchRemoveDisabled: boolean;
    formData: UserPayload[];
    roles: UserRoleRecord[];
    posts: UserPostRecord[];
}>({
    dialogFormVisible: false,
    dialogImportVisible: false,
    title: "对话框",
    isEdit: false,
    isBatchEditDisabled: true,
    isBatchRemoveDisabled: true,
    formData: [],
    roles: [],
    posts: []
});

const userModel = reactive<UserFormModel>({
    id: null,
    userName: "",
    userType: "10",
    name: "",
    email: "",
    phoneNumber: "",
    sex: "",
    orgId: null,
    deptId: null,
    roleIds: [],
    status: 0,
    remark: "",
    postIds: [],
    posts: [],
    dept: {},
    roles: []
});
const userFormRules: FormRules<typeof userModel> = {
    userType: [{ required: true, message: "用户类型不能为空", trigger: ["blur", "change"] }],
    userName: [
        { required: true, message: "用户名不能为空", trigger: ["blur", "change"] },
        {
            required: true,
            pattern: /^[a-zA-Z0-9_]*$/, //可以写正则表达式
            message: "用户名只能是字母或者数字",
            trigger: ["blur", "change"]
        },
        { validator: validateUserNameUnique, trigger: "blur" }
    ],
    name: [
        { required: true, message: "姓名不能为空", trigger: ["blur", "change"] }
    ],
    email: [
        {
            type: "email",
            pattern: /^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/, //可以写正则表达式
            message: "请输入正确的邮箱地址",
            trigger: ["blur", "change"]
        },
        { validator: validateEmailUnique, trigger: "blur" }
    ],
    phoneNumber: [
        { required: true, message: "手机号码不能为空", trigger: "blur" },
        {
            required: true,
            pattern: /^1[3456789]\d{9}$/, //可以写正则表达式
            message: "目前只支持中国大陆的手机号码",
            trigger: ["blur", "change"]
        },
        { validator: validatePhoneUnique, trigger: "blur" }
    ],
    sex: [
        { required: true, message: "性别不能为空", trigger: ["blur", "change"] }
    ]
};

/*验证用户名是否唯一*/
function validateUserNameUnique(rule: unknown, value: string, callback: (error?: Error) => void) {
    const userId = typeof userModel.id === "number" ? userModel.id : null;
    checkUserNameUnique({
        userName: value,
        id: userId
    })
        .then((res: ApiResult<boolean>) => {
            if (res.data && res.data) {
                callback();
            } else {
                callback(new Error("用户名已经存在"));
            }
        })
        .catch((err: unknown) => {
            console.log(err);
            callback(new Error("用户名已经存在"));
        });
}

/*验证手机号码是否唯一*/
function validatePhoneUnique(rule: unknown, value: string, callback: (error?: Error) => void) {
    const userId = typeof userModel.id === "number" ? userModel.id : null;
    checkPhoneUnique({
        phoneNumber: value,
        id: userId
    })
        .then((res: ApiResult<boolean>) => {
            if (res.data && res.data) {
                callback();
            } else {
                callback(new Error("手机号码已经存在"));
            }
        })
        .catch((err: unknown) => {
            console.log(err);
            callback(new Error("手机号码已经存在"));
        });
}

/*验证邮箱是否唯一*/
function validateEmailUnique(rule: unknown, value: string, callback: (error?: Error) => void) {
    if (!value) {
        callback();
        return;
    }
    const userId = typeof userModel.id === "number" ? userModel.id : null;
    checkEmailUnique({
        email: value,
        id: userId
    })
        .then((res: ApiResult<boolean>) => {
            if (res.data && res.data) {
                callback();
            } else {
                callback(new Error("邮箱已经存在"));
            }
        })
        .catch((err: unknown) => {
            console.log(err);
            callback(new Error("邮箱已经存在"));
        });
}

function handleEdit(index: number, row: UserPayload | null): void {
    //编辑
    const currentUser = row || dialog.formData[0];
    if (!currentUser) {
        return;
    }
    Object.assign(userModel, currentUser);
    userModel.dept = {};
    dialog.title = "编辑用户";
    dialog.isEdit = true;
    const userId = currentUser.id;

    getUserRoleAndPost({ userId })
        .then(({data}: {data: UserRoleAndPostResponse}) => {
            userModel.roleIds = data.roleIds || [];
            dialog.roles = data.roles || [];
            userModel.postIds = data.postIds || [];
            dialog.posts = data.posts || [];
            dialog.dialogFormVisible = true;
        })
        .catch((e: unknown) => {
            console.error(e);
        });
}

function handleAdd(): void {
    //打开新增
    dialog.title = "新增用户";
    dialog.isEdit = false;
    reset();
    Promise.all([
        getRoleList({ status: 0 }),
        getPostList({ status: 0 })
    ])
        .then(([role, post]: [
            ApiResult<PageResult<RoleRecord>>,
            ApiResult<PageResult<PostRecord>>
        ]) => {
            dialog.roles = role.data.rows;
            dialog.posts = post.data.rows;
            dialog.dialogFormVisible = true;
        })
        .catch((e) => {
            console.error(e);
            if (!e.done) toast.error("加载角色失败");
        });
}

function handleBatchDelete(): void {
    //删除
    toast.confirm("确定要删除选定用户？", "警告", {
            confirmButtonText: "确定",
            cancelButtonText: "取消",
            type: "warning"
        })
        .then(() => {
            const ids = dialog.formData
                .map((item) => item.id)
                .filter((id): id is number => typeof id === "number");
            return removeUser({ ids: ids, force: selectFormModel.delFlag==1 });
        })
        .then((response: ApiResult<null>) => {
            dataTable.value?.refresh();
            toast.success(response.msg||"删除成功");
        })
        .catch((e) => {
            console.error(e);
        });
}

function onSearch(): void {
    selectFormModel.delFlag = 0;
    dataTable.value?.refresh();
}

function onRefreshSelectForm(): void {
    //恢复搜索默认信息
    resetForm(selectForm);
    selectFormModel.orgId = null;
    selectFormModel.deptId = "";
    onSearch();
}

function closeDialog(): void {
    nextTick(() => {
        reset();
    });
}

function submitForm(): void {
    userForm.value?.validate((valid: boolean) => {
        if (valid) {
            userModel.roles = [];
            userModel.dept = {};
            userModel.posts = [];
            const payload: UserPayload = {
                ...userModel,
                orgId: userModel.orgId ?? undefined,
                deptId: userModel.deptId ?? undefined,
            };
            if (dialog.isEdit) {
                //编辑
                updateUser(payload)
                    .then((response: ApiResult<null>) => {
                        dataTable.value?.refresh();
                        reset();
                        dialog.dialogFormVisible = false;
                        toast.success(response.msg);
                    })
                    .catch((e: RequestError) => {
                        console.error(e);
                        validateForm(e.data as any, userForm.value as unknown as typeof ElForm, userFormRules);
                    });
            } else {
                //新增
                addUser(payload)
                    .then((response: ApiResult<null>) => {
                        dataTable.value?.refresh();
                        reset();
                        dialog.dialogFormVisible = false;
                        toast.success(response.msg);
                    })
                    .catch((e: RequestError) => {
                        console.error(e);
                        validateForm(e as any, userForm.value as unknown as typeof ElForm, userFormRules);
                    });
            }
        }
    });
}

function handleDelete(index: number, row: UserPayload): void {
    //删除
    if (typeof row.id !== "number") {
        return;
    }
    const userId = row.id;
    toast.confirm("确定要删除该用户？", "警告", {
            confirmButtonText: "确定",
            cancelButtonText: "取消",
            type: "warning"
        })
        .then(() => {
            return removeUser({ ids: [userId], force: row.delFlag==1 });
        })
        .then((response: ApiResult<null>) => {
            dataTable.value?.refresh();
            toast.success(response.msg);
        })
        .catch((e) => {
            console.error(e);
        });
}

function handleReset(index: number, row: UserPayload): void {
    //删除
    if (typeof row.id !== "number" && typeof row.id !== "string") {
        return;
    }
    const userId = row.id;
    toast.confirm("确定要重置该用户的登录密码吗？", "警告", {
            confirmButtonText: "确定",
            cancelButtonText: "取消",
            type: "warning"
        })
        .then(() => {
            return resetPwd({ id: userId });
        })
        .then((response: ApiResult<null>) => {
            dataTable.value?.refresh();
            toast.success(response.msg||"重置密码成功");
        })
        .catch((e) => {
            console.error(e);
        });
}

function handleApprove(index: number, row: UserPayload): void {
    if (typeof row.id !== "number" && typeof row.id !== "string") {
        return;
    }
    toast.confirm("确定通过该用户的审核吗？审核通过后账号状态将更新为正常。", "提示", {
            confirmButtonText: "确定",
            cancelButtonText: "取消",
            type: "warning"
        })
        .then(() => {
            return updateUser({ id: row.id, status: 0 });
        })
        .then((response: ApiResult<null>) => {
            dataTable.value?.refresh();
            toast.success(response.msg || "审核通过");
        })
        .catch((e) => {
            console.error(e);
        });
}

function handleSelectionChange(val: UserPayload[]): void {
    //返回选中对象
    if (val) {
        dialog.isBatchRemoveDisabled = val.length <= 0;
        dialog.isBatchEditDisabled = val.length !== 1;
    }
    dialog.formData = val;
}

function reset(): void {
    validateClear(userForm.value as unknown as typeof ElForm);
    Object.assign(userModel, {
        id: null,
        userName: "",
        name: "",
        email: "",
        phoneNumber: "",
        sex: "",
        orgId: null,
        deptId: null,
        roleIds: [],
        status: 0,
        remark: "",
        postIds: [],
        posts: [],
        dept: {},
        roles: []
    });
}

/*导出excel*/
function handleExport(): void {
    dataTable.value?.exportData();
}

/*下载用户导入模板*/
function downloadTemplate(): void {
    downloadUserImportTemplate()
        .then((response: ApiResult<{ fileName?: string }>) => {
            if (response && response.data?.fileName) {
                download(response.data.fileName);
            }
        })
        .catch((e) => {
            console.error(e);
        });
}

/*打开导入对话框*/
function handleImport(): void {
    dialog.title = "用户导入";
    dialog.dialogFormVisible = false;
    dialog.dialogImportVisible = true;
}

/*上传*/
function submitUpload() {
    upload.value?.submit();
}

/*上传成功*/
function uploadSuccess(res: { result: boolean; msg: string }) {
    console.log(res);
    if (res.result) {
        //上传成功
        toast.success(`导入成功，${res.msg}`);
    } else {
        //上传失败
        toast.warning(`导入失败，${res.msg}`);
        upload.value?.clearFiles();
    }
}

/*文件上传失败*/
function uploadError(res: { message: string }) {
    console.log(res.message);
    const result = JSON.parse(res.message) as { msg?: string };

    toast.error(`导入失败，${result.msg}`);
}

function handleExceed(files: File[], fileList: File[]) {
    toast.warning(
        `当前限制选择 3 个文件，本次选择了 ${files.length} 个文件，共选择了 ${
            files.length + fileList.length
        } 个文件`
    );
}

function closeUploadDialog() {
    nextTick(() => {
        upload.value?.clearFiles();
    });
}

function handleRecycle() {
    selectFormModel.delFlag = 1;
    dataTable.value?.refresh();
}

function handleSearchOrgChange() {
    selectFormModel.deptId = "";
}

function handleFormOrgChange() {
    userModel.deptId = null;
}

function handleRestore(index: number, row: UserPayload) {
    if (typeof row.id !== "number" && typeof row.id !== "string") {
        return;
    }
    updateUser({ id: row.id, delFlag: 0 }).then(((ret: ApiResult<null>) => {
        toast.success("恢复成功");
        handleRecycle();
    })).catch((e) => {
        console.error(e);
        if (!e.done) toast.error("恢复失败");
    });
}

</script>
<template>
    <div class="tableRow">
        <el-row class="select-list" v-permission="'system:user:list'">
            <el-form
                ref="selectForm"
                :label-position="'right'"
                :model="selectFormModel"
            >
                <el-row
                    style="margin-right: 0px"
                    :gutter="10"
                    type="flex"
                    class="grid-one-contentheight"
                    justify="start"
                >
                    <el-col :span="24" class="audit-tip-row">
                        <el-alert
                            title="状态为待审核的用户，需要审核通过后才能正常使用系统功能。可通过快捷筛选查看待审核用户。"
                            type="primary"
                            :closable="false"
                            show-icon
                        />
                    </el-col>
                    <el-col :span="5">
                        <el-form-item label="账号" prop="userName">
                            <el-input
                                v-model="selectFormModel.userName"
                                placeholder="登录账号"
                                clearable
                                @keyup.enter="onSearch"
                            />
                        </el-form-item>
                    </el-col>
                    <el-col :span="5">
                        <el-form-item label="姓名" prop="name">
                            <el-input
                                v-model="selectFormModel.name"
                                placeholder="姓名"
                                clearable
                                @keyup.enter="onSearch"
                            />
                        </el-form-item>
                    </el-col>

                    <el-col :span="5">
                        <el-form-item v-if="isSuperAdmin" label="机构" prop="orgId">
                            <org-select
                                v-model="selectFormModel.orgId"
                                placeholder="机构"
                                @update:model-value="handleSearchOrgChange"
                            />
                        </el-form-item>
                    </el-col>

                    <el-col :span="5">
                        <el-form-item label="部门" prop="deptId">
                            <dept-tree-select
                                v-model="selectFormModel.deptId"
                                placeholder="部门"
                                :super-admin="isSuperAdmin"
                                :org-id="selectFormModel.orgId"
                                :disabled="isSuperAdmin && !selectFormModel.orgId"
                            />
                        </el-form-item>
                    </el-col>
                    <el-col :span="5">
                        <el-form-item label="手机" prop="phoneNumber">
                            <el-input
                                v-model="selectFormModel.phoneNumber"
                                placeholder="手机号码"
                                clearable
                                @keyup.enter="onSearch"
                            />
                        </el-form-item>
                    </el-col>
                    <el-col :span="5">
                        <el-form-item label="类型" prop="userType">
                            <el-select value="" v-model="selectFormModel.userType" clearable placeholder="用户类型">
                                <el-option label="全部" value="" />
                                <el-option
                                    v-for='option in dictOptions("userTypes")'
                                    :key="option.value"
                                    :label="option.label"
                                    :value="option.value"/>
                            </el-select>
                        </el-form-item>
                    </el-col>
                    <el-col :span="5">
                        <el-form-item label="性别" prop="sex">
                            <el-select
                                value=""
                                v-model="selectFormModel.sex"
                                placeholder="性别"
                            >
                                <el-option label="男" value="0" />
                                <el-option label="女" value="1" />
                                <el-option label="保密" value="2" />
                            </el-select>
                        </el-form-item>
                    </el-col>
                    <el-col :span="5">
                        <el-form-item label="状态" prop="status">
                            <el-select
                                value=""
                                v-model="selectFormModel.status"
                                placeholder="状态"
                            >
                                <el-option label="正常" value="0" />
                                <el-option label="停用" value="1" />
                                <el-option label="待审核" value="2" />
                            </el-select>
                        </el-form-item>
                    </el-col>
                    <el-col :span="4">
                        <el-form-item>
                            <el-button type="primary" :icon="Search" @click="onSearch"
                            >搜索
                            </el-button>
                            <el-button
                                type="warning"
                                :icon="Refresh"
                                @click="onRefreshSelectForm()"
                            >重置
                            </el-button>
                        </el-form-item>
                    </el-col>
                </el-row>
            </el-form>
        </el-row>
        <Toolbar>
            <el-button
                type="primary"
                :icon="Plus"
                plain
                @click="handleAdd"
                size="small"
                v-permission="'system:user:add'"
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
                v-permission="'system:user:edit'"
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
                v-permission="'system:user:remove'"
            >
                删除
            </el-button>
            <el-button
                type="success"
                :icon="Upload"
                plain
                @click="handleImport"
                size="small"
                v-permission="'system:user:import'"
            >
                导入
            </el-button>
            <el-button
                type="warning"
                :icon="Download"
                plain
                @click="handleExport"
                size="small"
                v-permission="'system:user:export'"
            >
                导出
            </el-button>
            <el-button
                type="info"
                :icon="Switch"
                plain
                @click="handleRecycle"
                size="small"
                v-permission="'system:user:list'"
            >
                回收站
            </el-button>
        </Toolbar>
        <data-table
            ref="dataTable"
            :api="getUserList"
            :export-api="exportUser"
            :options="options"
            :columns="columns"
            :operates="operates"
            :query="selectFormModel"
            @handle-selection-change="handleSelectionChange"
        />

        <el-dialog
            :title="dialog.title"
            v-model="dialog.dialogFormVisible"
            :destroy-on-close="false"
            @close="closeDialog"
            :close-on-click-modal="false"
            align-center
            width="600px"
        >
            <el-form
                :model="userModel"
                ref="userForm"
                label-width="100px"
                :rules="userFormRules"
            >
                <el-form-item label="用户类型" prop="userType">
                    <el-select value="" v-model="userModel.userType" placeholder="用户类型">
                        <el-option
                            v-for='option in dictOptions("userTypes")'
                            :key="option.value"
                            :label="option.label"
                            :value="option.value"/>
                    </el-select>
                </el-form-item>
                <el-form-item label="用户名" prop="userName">
                    <el-input
                        v-model="userModel.userName"
                        placeholder="用户名"
                        :disabled="dialog.isEdit"
                    />
                </el-form-item>
                <el-form-item label="姓名" prop="name">
                    <el-input v-model="userModel.name" placeholder="姓名" />
                </el-form-item>

                <el-form-item v-if="isSuperAdmin" label="机构" prop="orgId">
                    <org-select
                        v-model="userModel.orgId"
                        placeholder="请选择机构"
                        @update:model-value="handleFormOrgChange"
                    />
                </el-form-item>

                <el-form-item label="部门" prop="deptId">
                    <dept-tree-select
                        v-model="userModel.deptId"
                        placeholder="请选择部门"
                        :super-admin="isSuperAdmin"
                        :org-id="userModel.orgId"
                        :disabled="isSuperAdmin && !userModel.orgId"
                    />
                </el-form-item>

                <el-form-item label="角色" prop="roleIds">
                    <el-select
                        value=""
                        v-model="userModel.roleIds"
                        multiple
                        filterable
                        clearable
                        placeholder="角色"
                    >
                        <el-option
                            v-for="item in dialog.roles"
                            :key="item.id"
                            :label="item.roleName"
                            :value="item.id"/>
                    </el-select>
                </el-form-item>

                <el-form-item label="岗位" prop="postIds">
                    <el-select
                        value=""
                        v-model="userModel.postIds"
                        multiple
                        filterable
                        clearable
                        placeholder="岗位"
                    >
                        <el-option
                            v-for="item in dialog.posts"
                            :key="item.id"
                            :label="item.postName"
                            :value="item.id"/>
                    </el-select>
                </el-form-item>
                <el-form-item label="状态" prop="status">
                    <el-switch
                        v-model="userModel.status"
                        active-color="#13ce66"
                        inactive-color="#ff4949"
                        active-text="正常"
                        inactive-text="停用"
                        :active-value="0"
                        :inactive-value="1"
                    />
                </el-form-item>
                <el-form-item label="邮箱" prop="email">
                    <el-input v-model="userModel.email" placeholder="邮箱" />
                </el-form-item>
                <el-form-item label="手机" prop="phoneNumber">
                    <el-input
                        v-model="userModel.phoneNumber"
                        placeholder="手机"
                    />
                </el-form-item>
                <el-form-item label="性别" prop="sex">
                    <el-select value="" v-model="userModel.sex" placeholder="性别">
                        <el-option label="男" :value="0" />
                        <el-option label="女" :value="1" />
                        <el-option label="保密" :value="2" />
                    </el-select>
                </el-form-item>
                <el-form-item label="备注" prop="remark">
                    <el-input
                        v-model="userModel.remark"
                        placeholder="备注"
                        maxlength="100"
                    />
                </el-form-item>
            </el-form>
            <template #footer>
                <div class="dialog-footer">
                    <el-button type="primary" @click="submitForm">确 定</el-button><el-button @click="dialog.dialogFormVisible = false">取 消</el-button>

                </div>
            </template>
        </el-dialog>

        <el-dialog
            :title="dialog.title"
            v-model="dialog.dialogImportVisible"
            :destroy-on-close="false"
            @close="closeUploadDialog"
            :close-on-click-modal="false"
            align-center
            width="500px"
        >
            <el-upload
                drag
                ref="upload"
                :action="src"
                :show-file-list="true"
                :auto-upload="false"
                :headers="headers"
                accept=".xls,.xlsx"
                :on-success="uploadSuccess"
                :on-exceed="handleExceed"
                :on-error="uploadError"
                :limit="1"
            >
                <i class="el-icon-upload" />
                <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>

                <template #tip>
                    <div class="el-upload__tip">
                        <el-alert title="只能上传xls/xlsx文件" type="warning" show-icon>
                        </el-alert>
                        <br />
                        <el-alert type="info" show-icon :closable="false">
                            <span>没有模板？ 点击&nbsp;<a href="javascript:void(0)"
                                                         @click="downloadTemplate">下载模板</a></span>
                        </el-alert>
                    </div>
                </template>
            </el-upload>
            <template #footer>
                <div class="dialog-footer">
                    <el-button @click="dialog.dialogImportVisible = false"
                    >取 消
                    </el-button
                    >
                    <el-button type="primary" @click="submitUpload">确 定</el-button>
                </div>
            </template>
        </el-dialog>
    </div>
</template>

<style scoped lang="scss">
.audit-tip-row {
    width: 100%;
    margin-bottom: 12px;
}

a {
    color: #8c939d;

    &:hover {
        color: #b4bccc;
        text-decoration: underline;
    }
}
</style>
