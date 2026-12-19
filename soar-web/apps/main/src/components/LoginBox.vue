<script setup lang="ts">
import {reactive, ref} from "vue";
import {getKaptchaImage} from "@soar/core/api/validcode";
import {useAppStore, useUserStore} from "@soar/core/stores";
import {StoreGeneric, storeToRefs} from "pinia";
import toast from "@soar/core/common/toast";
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
const {projectInfo} = storeToRefs(<StoreGeneric>appStore);
const loginForm: {
    userType: string;
    userName: string;
    password: string;
    rememberMe: boolean;
    code: string;
    key: string;
} = reactive({
    userType: "",
    userName: "",
    password: "",
    rememberMe: false,
    code: "",
    key: "",
});
const loginRules = {
    userName: [{required: true, trigger: "blur", message: "用户名不能为空"}],
    password: [{required: true, trigger: "blur", message: "密码不能为空"}],
    code: [{required: true, trigger: "change", message: "验证码不能为空"}],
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
                        toast.error(res.msg || "登录失败，用户不存在");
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
    <!-- 右侧登录框 -->
    <div class="login-container">
        <h2 class="login-title">欢迎登录</h2>
        <p class="login-subtitle">{{ projectInfo.name }}</p>
        <el-form ref="loginFormRef" class="login-form"
                 :model="loginForm"
                 :rules="loginRules">
            <!-- 用户名输入 -->
            <el-form-item prop="userName">
                <label for="userName" class="form-label">用户名 / 手机号 /
                    邮箱</label>
                <el-input type="text" id="userName" v-model="loginForm.userName" autocomplete="off"
                          placeholder="请输入用户名"/>
            </el-form-item>

            <!-- 密码输入 -->
            <el-form-item prop="password">
                <label for="password" class="form-label">密码</label>
                <el-input type="password" id="password" v-model="loginForm.password" autocomplete="off"
                          placeholder="请输入密码"/>
            </el-form-item>

            <el-form-item prop="code">
                <label for="code" class="form-label">验证码</label>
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
        </el-form>

        <!-- 记住我和忘记密码 -->
        <div class="login-options">
            <label class="remember-label">
                <input type="checkbox" class="remember-checkbox">
                <span>记住我</span>
            </label>
            <a href="/#/forgot" class="forgot-link">忘记密码？</a>
        </div>

        <!-- 登录按钮 -->
        <el-button @click="handleLogin"
                   class="btn-submit">
            立即登录
        </el-button>
    </div>
</template>

<style scoped lang="scss">
.login-container {
    display: flex;
    flex-direction: column;
    gap: 24px;
    width: 450px;
    padding: 32px 32px 50px;
    border-radius: 16px;
    background: #ffffff;
    box-shadow: 0 10px 25px rgba(0, 0, 0, 0.1);
    --el-border-radius-base: 0.5rem;

    .login-title {
        margin: 0;
        font-size: 24px;
        font-weight: 700;
        line-height: 1.35;
        color: #1f2937;
    }

    .login-subtitle {
        margin: -8px 0 0;
        font-size: 14px;
        color: #6b7280;
    }

    .login-form {
        margin-top: 20px;
    }

    .form-label {
        display: block;
        margin-bottom: 4px;
        font-size: 14px;
        font-weight: 500;
        color: #374151;
    }

    .el-input {
        height: 40px;

        input {
            height: 40px;
        }
    }

    input:focus {
        outline: none;
        border-color: #2196F3;
    }

    .login-options {
        display: flex;
        align-items: center;
        justify-content: space-between;
        font-size: 14px;
    }

    .remember-label {
        display: inline-flex;
        align-items: center;
        gap: 8px;
        color: #4b5563;
    }

    .remember-checkbox {
        border-radius: 4px;
        accent-color: #2563eb;
    }

    .forgot-link {
        color: #2563eb;
        text-decoration: underline;

        &:hover {
            color: #1e40af;
        }
    }

    .btn-submit {
        width: 100%;
        height: 50px;
        padding: 10px 0;
        border: 0;
        border-radius: 8px;
        background: linear-gradient(to right, #3b82f6, #4f46e5);
        box-shadow: 0 4px 6px rgba(31, 41, 55, 0.12);
        font-size: 18px;
        font-weight: 600;
        color: white;
        transition: all 0.3s ease-in-out;

        &:hover {
            transform: translateY(-2px);
            background: linear-gradient(to right, #2563eb, #4338ca);
        }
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
