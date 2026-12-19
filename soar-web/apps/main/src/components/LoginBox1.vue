<script setup lang="ts">
import logoSmall from "@soar/assets/logo/logo_small.png";
import {provide, reactive, ref} from "vue";
import {useAppStore, useUserStore} from "@soar/core/stores";
import {getKaptchaImage} from "@soar/core/api/validcode";
import toast from "@soar/core/common/toast";
import {StoreGeneric, storeToRefs} from "pinia";
import type {FormInstance} from "element-plus";
import type {ApiResult} from "@soar/shared";
import type {LoginResponseData} from "@soar/core/api/login";
import type {CaptchaImagePayload} from "@soar/core/api/validcode";

interface RequestError {
    msg?: string;
}

const emit = defineEmits(["success", "password"]);
const userStore = useUserStore();
const appStore = useAppStore();
const { projectInfo } = storeToRefs(<StoreGeneric>appStore);
const loginForm: {
    userType: string;
    userName: string;
    password: string;
    rememberMe: boolean;
    code: string;
    key: string;
} = reactive({
    userType: "",
    userName: "admin",
    password: "Admin@123456",
    rememberMe: false,
    code: "",
    key: "",
});
const loginRules = {
    userName: [{ required: true, trigger: "blur", message: "用户名不能为空" }],
    password: [{ required: true, trigger: "blur", message: "密码不能为空" }],
    code: [{ required: true, trigger: "change", message: "验证码不能为空" }],
};
const codeUrl = ref("");
const loading = ref(false);
const loginFormRef = ref<FormInstance | null>(null);
const login = function (userInfo: typeof loginForm) {
    return userStore.login(userInfo);
};

const handleLogin = function () {
    useAppStore().clear();
    loginFormRef.value?.validate((valid: boolean) => {
        if (valid) {
            loading.value = true;
            login(loginForm)
                .then((res: ApiResult<LoginResponseData>) => {
                    loading.value = false;
                    if (res.code == 0 && res.data.user) {
                        if (res.data.user.passwordLevel == false) {
                            //强制修改密码
                            userStore.setToken("");
                            userStore.setUserInfo(res.data.user);
                            emit("password");
                        } else {
                            emit("success");
                        }
                    } else {
                        toast.error("登录失败，用户不存在");
                    }
                })
                .catch((err: RequestError) => {
                    console.log(err);
                    loading.value = false;
                    getCode();
                });
        }
    });
};
const getCode = function () {
    getKaptchaImage()
        .then((res: ApiResult<CaptchaImagePayload>) => {
            codeUrl.value = res.data.base64Image;
            loginForm.key = res.data.key;
        })
        .catch((err: RequestError) => {
            console.error("获取验证码失败", err);
        });
};
getCode();
</script>

<template>
    <el-form
        ref="loginFormRef"
        :model="loginForm"
        :rules="loginRules"
        class="login-form"
    >
        <div class="title">
            <img :src="logoSmall" alt=""/>
            <span>{{ projectInfo.name }}</span>
        </div>
        <div class="subtitle">Smart Water Management System</div>
        <el-form-item prop="userName">
            <el-input
                v-model="loginForm.userName"
                type="text"
                auto-complete="off"
                placeholder="账号"
            >
            </el-input>
        </el-form-item>
        <el-form-item prop="password">
            <el-input
                v-model="loginForm.password"
                type="password"
                auto-complete="off"
                placeholder="密码"
                @keyup.enter="handleLogin"
                show-password
            >
            </el-input>
        </el-form-item>
        <el-form-item prop="code">
            <el-input
                v-model="loginForm.code"
                auto-complete="off"
                placeholder="验证码"
                @keyup.enter="handleLogin"
            >
                <template #append>
                    <img
                        class="login-code"
                        :src="codeUrl"
                        alt=""
                        @click="getCode"
                    />
                </template>
            </el-input>
        </el-form-item>
        <el-form-item style="width: 100%">
            <el-button
                class="btn-submit"
                :loading="loading"
                type="primary"
                style="width: 100%"
                @click.prevent="handleLogin"
            >
                <span v-if="!loading">登 录</span>
                <span v-else>登 录 中...</span>
            </el-button>
        </el-form-item>
        <div class="opt-area">
            <el-link href="/#/logon">没有账号？</el-link>
            <el-link href="/#/forgot"
            >忘记密码？</el-link
            >
        </div>
    </el-form>
</template>

<style scoped lang="scss">
.login-form {
    border-radius: 6px;
    background: #ffffff;
    width: 400px;
    padding: 25px;

    .el-input {
        height: 38px;

        input {
            height: 38px;
        }
    }

    .title {
        margin: 0 auto;
        text-align: center;
        color: #085fa8;
        font-size: 1.7rem;
        font-weight: 700;
        display: flex;
        flex-direction: row;
        align-items: center;

        img {
            height: 30px;
            margin-right: 15px;
        }
    }
    .subtitle{
        color: gray;
        font-size: 0.95rem;
        margin-bottom: 30px;
    }

    .opt-area {
        text-align: center;
        padding: 0 0 25px 0;

        .el-link {
            margin-right: 10px;

            &:last-child {
                margin-right: 0;
            }
        }
    }

    .btn-submit {
        height: 50px;
        font-size: 18px;
    }
    :deep(.el-input-group__append) {
        width: 115px;
        padding: 0 !important;

        .login-code {
            width: 115px;
            height: calc(100% - 2px);
            border-radius: 0 4px 4px 0;
            margin-left: -2px;
            cursor: pointer;
        }
    }
}
</style>
