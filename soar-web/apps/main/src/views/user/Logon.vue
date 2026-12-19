<script setup lang="ts">
import { getEmailCode } from "@soar/core/api/validcode";
import {StoreGeneric, storeToRefs} from "pinia";
import { useAppStore } from "@soar/core/stores";
import { provide, reactive, ref } from "vue";
import { useRouter } from "vue-router";
import {logon} from "@soar/core/api/login";
import toast from "@soar/core/common/toast";
import PasswordInput from "@soar/component/PasswordInput.vue";
import logoSmall from "@soar/assets/logo/logo_small.png";
import type {FormInstance} from "element-plus";
import type {ApiResult} from "@soar/shared";

interface RequestError {
    msg?: string;
}

const appStore = useAppStore();
const router = useRouter();
const { projectInfo } = storeToRefs(<StoreGeneric>appStore);

const state = reactive({
    time: 60,
    sendBtn: false
});

const registerForm: {
    userName: string;
    phone: string;
    email: string;
    password: string;
    code: string;
} = reactive({
    userName: "",
    phone: "",
    email: "",
    password: "",
    code: "",
});
const registerRules = {
    userName: [
        { required: true, trigger: "blur", message: "账号不能为空" }
    ],
    phone: [
        {
            pattern: /^(13[0-9]|14[5-9]|15[0-35-9]|16[5-7]|17[01-8]|18[0-9]|19[0135689])\d{8}$/,
            trigger: "blur",
            message: "手机号码格式有误"
        }
    ],
    email: [
        { required: true, trigger: "blur", message: "邮箱不能为空" }
    ],
    code: [
        { required: true, trigger: "change", message: "验证码不能为空" }
    ],
    password:[
        { required: true, trigger: "blur", message: "密码不能为空"}
    ]
};

provide("registerForm", registerForm);
provide("registerRules", registerRules);

const loading = ref(false);
const registerFormRef = ref<FormInstance | null>(null);

const handleRegister = function() {
    registerFormRef.value?.validate((valid: boolean) => {
        if (valid) {
            loading.value = true;
            logon(registerForm.userName,registerForm.phone, registerForm.email,
                registerForm.password, registerForm.email, registerForm.code).then((ret: ApiResult<null>)=>{
                loading.value = false;
                toast.success(ret.msg ||"注册成功");
                router.push({path: '/login'})
            }, ()=>{
                loading.value = false;
            })
        }
    });
};

const getCode = function() {
    registerFormRef.value?.validateField(["email"], (isValid: boolean) => {
        if (isValid) {
            getEmailCode(registerForm.email).then(() => {
                toast.success("验证码已发送，请注意查收");
                state.sendBtn = true;
                const interval = window.setInterval(() => {
                    if (state.time-- <= 0) {
                        state.time = 60;
                        state.sendBtn = false;
                        window.clearInterval(interval);
                    }
                }, 1000);
            }).catch((error: RequestError) => {
                toast.error(error.msg || "验证码发送失败");
            });
        }
    });
};

getCode();
</script>
<template>
    <div class="register">
        <el-row>
            <el-col :span="16">
                <el-form ref="registerFormRef" :model="registerForm" :rules="registerRules" label-width="80px" class="register-form">
                    <h2 class="title">
                        <img :src="logoSmall" alt=""/>
                        <span>{{ projectInfo.name }}</span>
                    </h2>
                    <el-form-item prop="userName" label="账号">
                        <el-input
                            v-model="registerForm.userName"
                            type="text"
                            placeholder="账号"
                            auto-complete="off"
                        >
                        </el-input>
                    </el-form-item>
                    <el-form-item prop="phone" label="手机号">
                        <el-input
                            v-model="registerForm.phone"
                            type="text"
                            placeholder="请输入手机号，选填"
                            auto-complete="off"
                        >
                        </el-input>
                    </el-form-item>
                    <el-form-item prop="email" label="邮箱">
                        <el-input
                            v-model="registerForm.email"
                            type="text"
                            placeholder="请输入邮箱，用来接收验证码"
                            auto-complete="off"
                        >
                        </el-input>
                    </el-form-item>
                    <el-form-item prop="code" label="验证码">
                        <el-input
                            v-model="registerForm.code"
                            auto-complete="off"
                            placeholder="邮箱验证码">
                            <template #append>
                                <el-button @click="getCode" :disabled="state.sendBtn">{{(!state.sendBtn && '获取验证码') || state.time + 's后重新获取'}}</el-button>
                            </template>
                        </el-input>
                    </el-form-item>
                    <PasswordInput prop="password" v-model="registerForm.password"/>
                    <div style="width:100%;">
                        <el-button
                            class="btn-submit"
                            :loading="loading"
                            type="primary"
                            style="width:100%;"
                            @click.prevent="handleRegister"
                        >
                            <span v-if="!loading">注 册</span>
                            <span v-else>注 册 中...</span>
                        </el-button>
                    </div>
                    <div class="opt-area">
                        <el-link href="/#/login?type=10">返回登录</el-link>
                    </div>
                </el-form>
            </el-col>
        </el-row>

        <!--  底部  -->
        <div class="el-register-footer">
            <div>建议使用谷歌浏览器,火狐浏览器或者360浏览器（急速模式）访问本系统</div>
            <span>Copyright © {{ projectInfo.copyrightYear }} {{ projectInfo.copyrightCompany
                }} All Rights Reserved.</span>
            <p>
                <a target="_blank" href="https://beian.miit.gov.cn">{{ projectInfo.icp }}</a>
            </p>
        </div>
    </div>
</template>
<style lang="scss">
.register {
    .register-form {
        .el-input-group__append {
            width: 115px;
            padding: 0 !important;

            .register-code {
                width: 115px;
                height: calc(100% - 2px);
                border-radius: 0 4px 4px 0;
                margin-left: -2px;
                cursor: pointer;
            }
        }
    }
}
</style>
<style lang="scss" scoped>
.register {
    display: flex;
    justify-content: center;
    align-items: center;
    height: 100%;
    background-color: #222d32;
    background-image: url("../../assets/image/login/login_bk.png");
    background-repeat: no-repeat;
    background-size: cover;

    .register-form {
        border-radius: 6px;
        background: #ffffff;
        width: 600px;
        padding: 25px;

        .el-input {
            height: 38px;

            input {
                height: 38px;
            }
        }

        .title {
            margin: 0 auto 30px auto;
            text-align: center;
            color: #3b4259;

            img {
                height: 30px;
                margin-right: 15px;
                vertical-align: text-bottom;
            }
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
    }

    .el-register-footer {
        height: 100px;
        line-height: 30px;
        position: fixed;
        bottom: 0;
        width: 100%;
        text-align: center;
        color: #fff;
        font-family: Arial, serif;
        font-size: 14px;
        letter-spacing: 1px;

        p a {
            color: #fff;
            line-height: 20px;
        }
    }
}

</style>
