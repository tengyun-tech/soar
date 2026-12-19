<script setup lang="ts">
import {
    modifyPassword,
    updateUserInfo,
    updateUserAvatar,
    checkEmailUnique,
    checkPhoneUnique,
    getPostListByUserId,
    type UserPayload,
    type UserPostRecord,
} from "@soar/core/api/user";
import UserAvatar from "@soar/component/userAvatar/UserAvatar.vue";
import { maskEmailAddress, maskPhoneNumber } from "@soar/shared/utils/mask";
import { validateForm } from "@soar/core/common/form";
import { computed, onMounted, reactive, ref } from "vue";
import { useAppStore, useUserStore } from "@soar/core/stores";
import {StoreGeneric, storeToRefs} from "pinia";
import { useRoute, useRouter } from "vue-router";
import { Close, Check, User, Phone, Position } from "@element-plus/icons-vue";
import { ElForm } from "element-plus";
import type {FormInstance, FormRules} from "element-plus";
import toast from "@soar/core/common/toast";
import type {ApiResult} from "@soar/shared";
import type {LoginUserRoles} from "@soar/core/api/user";

const userStore = useUserStore();
const appStore = useAppStore();
const route = useRoute();
const router = useRouter();

const { userInfo, avatar, roles } = storeToRefs(<StoreGeneric>userStore);
let roleName = "";
const currentUserInfo = userInfo.value as UserPayload | null;
const currentRoles = roles.value as LoginUserRoles | null;
if (currentUserInfo?.admin) {
    roleName = "超级管理员";
} else {
    if (currentRoles?.roleNames) {
        roleName = currentRoles.roleNames.join(",");
    }
}

type ProfileUserModel = UserPayload & {
    roleName: string;
    posts: UserPostRecord[];
};

type ModifyPasswordModel = {
    oldPassword: string;
    newPassword: string;
    confirmPassword: string;
};

const userInfoForm = ref<FormInstance | null>(null);
const modifyPasswordForm = ref<FormInstance | null>(null);

const avatarSize = 128;
const activeName = ref("userInfo");
const userModel = reactive<ProfileUserModel>({
    name: "",
    email: "",
    phoneNumber: "",
    sex: "",
    roleName: roleName,
    posts: [],
    dept: {}
});
const modifyPasswordModel = reactive<ModifyPasswordModel>({
    oldPassword: "",
    newPassword: "",
    confirmPassword: ""
});

/*验证手机号码是否唯一*/
const validatePhoneUnique = function(rule: unknown, value: string, callback: (error?: Error) => void) {
    checkPhoneUnique({
        phoneNumber: value,
        id: userModel.id
    }).then((res: ApiResult<boolean>) => {
        if (res.data) {
            callback();
        } else {
            callback(new Error("手机号码已经存在"));
        }
    }).catch((err: unknown) => {
        console.log(err);
        callback(new Error("手机号码已经存在"));
    });
};

/*验证邮箱是否唯一*/
const validateEmailUnique = function(rule: unknown, value: string, callback: (error?: Error) => void) {
    checkEmailUnique({
        email: value,
        id: userModel.id
    }).then((res: ApiResult<boolean>) => {
        if (res.data) {
            callback();
        } else {
            callback(new Error("邮箱已经存在"));
        }
    }).catch((err: unknown) => {
        console.log(err);
        callback(new Error("邮箱已经存在"));
    });
};

const validatePass = function(rule: unknown, value: string, callback: (error?: Error) => void) {
    if (value === "") {
        callback(new Error("请再次输入密码"));
    } else if (value !== modifyPasswordModel.newPassword) {
        callback(new Error("两次输入密码不一致!"));
    } else {
        callback();
    }
};

const userInfoRules: FormRules<typeof userModel> = {
    name: [
        { required: true, message: "姓名不能为空", trigger: ["blur", "change"] }
    ],
    email: [
        { required: true, message: "邮箱不能为空", trigger: ["blur", "change"] },
        { type: "email", message: "请输入正确的邮箱地址", trigger: ["blur", "change"] },
        { validator: validateEmailUnique, trigger: "blur" }
    ],
    phoneNumber: [
        { required: true, message: "手机号码不能为空", trigger: "blur" },
        {
            required: true,
            pattern: /^1[345678]\d{9}$/,//可以写正则表达式
            message: "目前只支持中国大陆的手机号码",
            trigger: ["blur", "change"]
        },
        { validator: validatePhoneUnique, trigger: "blur" }
    ],
    sex: [
        { required: true, message: "性别不能为空", trigger: ["blur", "change"] }
    ]
};

const modifyPasswordRules: FormRules<typeof modifyPasswordModel> = {
    oldPassword: [
        { required: true, message: "原密码不能为空", trigger: ["blur"] }
    ],
    newPassword: [
        { required: true, message: "新密码不能为空", trigger: ["blur"] }
    ],
    confirmPassword: [
        { required: true, message: "确认密码不能为空", trigger: ["blur"] },
        { validator: validatePass, trigger: "blur" }
    ]
};

const logout = function() {
    return userStore.logout();
};

const setUserInfo = function(userInfo: UserPayload) {
    userStore.setUserInfo(userInfo);
};

const submitForm = function() {
    const user: UserPayload = {
        id: userModel.id, userName: userModel.userName,
        email: userModel.email, phoneNumber: userModel.phoneNumber, sex: userModel.sex
    };
    updateUserInfo(user).then((response: ApiResult<UserPayload>) => {
        setUserInfo(response.data);
        toast.success(response.msg);
    }).catch((e) => {
        console.error(e);
        validateForm(e, userInfoForm.value as unknown as typeof ElForm, userInfoRules);
    });
};

const handleAvatarSuccess = function(res: { data: { url: string; fileName: string } }) {
    userModel.dept = {};
    userModel.posts = [];
    userModel.avatar = res.data.url;
    updateUserAvatar(Number(userModel.id), userModel.avatar || "", res.data.fileName).then((response: ApiResult<UserPayload>) => {
        setUserInfo(response.data);
        toast.success(response.msg);
    }).catch((e) => {
        console.error(e);
    });
};

const submitModifyPassword = function() {
    modifyPassword(modifyPasswordModel.newPassword, modifyPasswordModel.oldPassword).then((response: ApiResult<null>) => {
        toast.success(response.msg||"修改成功");
        setTimeout(() => {
            logout().then(() => {
                location.reload();
            }).catch((err: unknown) => {
                console.log(err);
            });
        }, 1000);
    }).catch((e) => {
        console.error(e);
        validateForm(e, modifyPasswordForm.value as unknown as typeof ElForm, modifyPasswordRules);
    });
};

const closeProfile = function() {
    appStore.delView(route).catch(reason => console.log(reason));
    router.push({ path: "/" }).catch(reason => console.log(reason));
};

const getData = function() {
    Object.assign(userModel, currentUserInfo || {});
    getPostListByUserId({ userId: currentUserInfo?.id }).then((response: ApiResult<UserPostRecord[]>) => {
        if (response) {
            userModel.posts = response.data || [];
        }
    }).catch((e) => {
        console.error(e);
    });
};

const deptAndPost = computed(() => {
    let deptName = "无部门";
    let postsName = "无岗位";
    let deptAndPostName;
    if (userModel.dept && userModel.dept.deptName) {
        deptName = typeof userModel.dept.deptName === "string" ? userModel.dept.deptName : "无部门";
    }
    if (userModel.posts) {
        postsName = "";
        if (userModel.posts.length > 0) {
            userModel.posts.forEach((post) => {
                postsName += (post.postName || "") + ",";
            });
        }
        if (postsName) {
            postsName = postsName.substring(0, postsName.length - 1);
        } else if (userModel.id === 1) {
            postsName = "超级管理员";
        }
    }
    deptAndPostName = deptName + "/" + postsName;
    if (deptAndPostName.length > 15) {
        deptAndPostName = deptAndPostName.substring(0, 15);
        deptAndPostName += "...";
    }
    return { deptAndPostName: deptAndPostName, title: deptName + "/" + postsName };
});

const maskedPhoneNumber = computed(() => maskPhoneNumber(userModel.phoneNumber || ""));
const maskedEmail = computed(() => maskEmailAddress(userModel.email || ""));

onMounted(() => {
    getData();
});
</script>
<template>
    <div>
        <el-row :gutter="20">
            <el-col :xs="24" :sm="24" :lg="8">
                <el-card class="box-card" shadow="always">
                    <template #header>
                        <span>个人资料</span>
                    </template>
                    <ul>
                        <li class="item clearfix">
                            <user-avatar :circleUrl="avatar" :size="avatarSize"
                                         @handleAvatarSuccess="handleAvatarSuccess" />
                        </li>
                        <li class="item clearfix">
                            <span class="floatLeft"><i class="fa fa-user" /> 登录名称：</span>
                            <span class="floatRight">{{ userModel.userName }}</span></li>
                        <li class="item clearfix">
                            <span class="floatLeft"><i class="fa fa-envira" /> 拥有角色：</span>
                            <span class="floatRight">{{ userModel.roleName }}</span></li>
                        <li class="item clearfix">
                            <span class="floatLeft"><i class="fa fa-phone" /> 手机号码：</span>
                            <span class="floatRight">{{ maskedPhoneNumber }}</span>
                        </li>
                        <li class="item clearfix">
                            <span class="floatLeft"><i class="fa fa-group" /> 所属部门：</span>
                            <span class="floatRight" :title="deptAndPost.title">{{ deptAndPost.deptAndPostName }}</span>
                        </li>
                        <li class="item clearfix">
                            <span class="floatLeft"><i class="fa fa-envelope-o" /> 邮箱地址：</span>
                            <span class="floatRight">{{ maskedEmail }}</span>
                        </li>
                        <li class="item clearfix">
                            <span class="floatLeft"><i class="fa fa-calendar" /> 创建时间：</span>
                            <span class="floatRight">{{ userModel.createdAt }}</span>
                        </li>
                    </ul>
                </el-card>
            </el-col>
            <el-col :xs="24" :sm="24" :lg="16">
                <el-card class="box-card" shadow="always">
                    <template #header>
                        <span>基本资料</span>
                    </template>
                    <el-tabs v-model="activeName">
                        <el-tab-pane label="基本资料" name="userInfo" class="userInfo">
                            <el-form :model="userModel" ref="userInfoForm" :rules="userInfoRules" label-width="80px">
                                <el-form-item label="姓名" prop="name">
                                    <el-input v-model="userModel.name" :prefix-icon="User" placeholder="姓名" />
                                </el-form-item>
                                <el-form-item label="邮箱" prop="email">
                                    <el-input v-model="userModel.email" :prefix-icon="Position"
                                              placeholder="邮箱" />
                                </el-form-item>
                                <el-form-item label="手机" prop="phoneNumber">
                                    <el-input v-model="userModel.phoneNumber" :prefix-icon="Phone"
                                              placeholder="手机" />
                                </el-form-item>
                                <el-form-item label="性别" prop="sex">
                                    <el-select value="" v-model="userModel.sex" placeholder="性别">
                                        <el-option label="男" value="0" />
                                        <el-option label="女" value="1" />
                                        <el-option label="保密" value="2" />
                                    </el-select>
                                </el-form-item>
                            </el-form>
                            <div class="bottom">
                                <el-button @click="closeProfile" :icon="Close"> 关 闭</el-button>
                                <el-button type="primary" @click="submitForm" :icon="Check"> 保 存
                                </el-button>
                            </div>
                        </el-tab-pane>
                        <el-tab-pane label="修改密码" name="modifyPassword" class="userInfo">
                            <el-form :model="modifyPasswordModel" ref="modifyPasswordForm" label-width="80px"
                                     :rules="modifyPasswordRules">
                                <el-form-item label="旧密码" prop="oldPassword">
                                    <el-input v-model="modifyPasswordModel.oldPassword" placeholder="请输入旧密码"
                                              show-password />
                                </el-form-item>
                                <el-form-item label="新密码" prop="newPassword">
                                    <el-input v-model="modifyPasswordModel.newPassword" placeholder="请输入新密码"
                                              show-password />
                                </el-form-item>
                                <el-form-item label="确认密码" prop="confirmPassword">
                                    <el-input v-model="modifyPasswordModel.confirmPassword" placeholder="请确认密码"
                                              show-password />
                                </el-form-item>
                            </el-form>
                            <div class="bottom">
                                <el-button @click="closeProfile" :icon="Close"> 关 闭</el-button>
                                <el-button type="primary" @click="submitModifyPassword" :icon="Check">
                                    保 存
                                </el-button>
                            </div>
                        </el-tab-pane>
                    </el-tabs>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>
<style scoped lang="scss">

.box-card {
    .item {
        color: #606266;
        font-size: 14px;
        padding: 10px 10px;
        border-bottom: 1px solid rgb(231, 234, 236);

        .floatLeft {
            float: left;

            .fa {
                margin-right: 5px;
                width: 15px;
                height: 15px;
            }
        }

        .floatRight {
            float: right;
        }

        .user-avatar {
            display: flex;
            justify-content: center;
            align-items: center;
        }
    }

    ul {
        margin: 0;
        padding: 0;
        list-style-type: none;
    }
}

.bottom {
    float: right;
    text-align: center;
}

.col-item {
    margin-bottom: 20px;
}

</style>
