<script setup lang="ts">
import { getKaptchaPhone } from "@soar/core/api/validcode";
import { resetPassByPhone } from "@soar/core/api/login";
import {StoreGeneric, storeToRefs} from "pinia";
import { useAppStore } from "@soar/core/stores";
import { provide, reactive, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import toast from "@soar/core/common/toast";
import PasswordInput from "@soar/component/PasswordInput.vue";
import logoSmall from "@soar/assets/logo/logo_small.png";
import type {FormInstance} from "element-plus";

type RequestError = {
    done?: boolean;
    msg?: string;
};

const appStore = useAppStore();
const router = useRouter();
const route = useRoute();
const { projectInfo } = storeToRefs(<StoreGeneric>appStore);

const forgotForm: {
    phone: string,
    password: string,
    code: string,
    key: string
} = reactive({
    phone: "",
    password: "",
    code: "",
    key: ""
});
const forgotRules = {
    phone: [
        { required: true, trigger: "blur", message: "手机号不能为空" },
        { pattern: /^1[3-9]\d{9}$/, trigger: "blur", message: "请输入正确的11位手机号" }
    ],
    password: [
        { required: true, trigger: "blur", message: "账户密码不能为空" }
    ],
    code: [
        { required: true, trigger: "change", message: "验证码不能为空" }
    ]
};

provide("forgotForm", forgotForm);
provide("forgotRules", forgotRules);

const backType = ref("");
const loading = ref(false);
const forgotFormRef = ref<FormInstance | null>(null);
const state = reactive({
    time: 60,
    sendBtn: false
});

const handleForgot = function() {
    //@ts-ignore
    forgotFormRef.value?.validate((valid: boolean) => {
        if (valid) {
            loading.value = true;
            resetPassByPhone(forgotForm.phone, forgotForm.code, forgotForm.password)
                .then(() => {
                    toast.success("密码重置成功！");
                    setTimeout(() => {
                        const view = { path: "/login", query: { type: backType.value } };
                        router.push(view);
                    }, 1000);
                }).catch((err: RequestError) => {
                console.log(err);
            }).finally(() => {
                loading.value = false;
            });
        }
    });
};

const getParams = function() {
    const query = route.query;
    if (query) {
        backType.value = query.type as string;
    }
};

const getCode = function() {
    (forgotFormRef.value as any)?.validateField("phone", (valid: boolean) => {
        if (valid) {
            getKaptchaPhone(forgotForm.phone).then(() => {
                toast.success("短信验证码已发送，请注意查收");
                state.sendBtn = true;
                const interval = window.setInterval(() => {
                    if (state.time-- <= 0) {
                        state.time = 60;
                        state.sendBtn = false;
                        window.clearInterval(interval);
                    }
                }, 1000);
            }).catch((e: RequestError) => {
                if(!e.done) toast.error(e.msg || "短信验证码发送失败");
            });
        }
    });
};

getParams();
</script>
<template>
    <div class="forgot">
        <el-row>
            <el-col :span="16">
                <el-form ref="forgotFormRef" label-width="100px" :model="forgotForm" :rules="forgotRules"
                         class="forgot-form">
                    <h2 class="title">
                        <img :src="logoSmall" alt=""/>
                        <span>{{ projectInfo.name }}</span>
                    </h2>
                    <el-form-item prop="phone" label="手机号">
                        <el-input
                            v-model="forgotForm.phone"
                            type="text"
                            placeholder="请输入绑定手机号"
                            auto-complete="off"
                        >
                        </el-input>
                    </el-form-item>
                    <el-form-item prop="code" label="短信验证码">
                        <el-input
                            v-model="forgotForm.code"
                            auto-complete="off"
                            placeholder="请输入短信验证码"
                        >
                            <template #append>
                                <el-button @click="getCode" :disabled="state.sendBtn">
                                    {{ (!state.sendBtn && "获取验证码") || state.time + "s后重新获取" }}
                                </el-button>
                            </template>
                        </el-input>
                    </el-form-item>
                    <PasswordInput v-model="forgotForm.password" />
                    <div style="width:100%;">
                        <el-button
                            class="btn-submit"
                            :loading="loading"
                            type="primary"
                            style="width:100%;"
                            @click.prevent="handleForgot"
                        >
                            <span v-if="!loading">重  置</span>
                            <span v-else>重置中...</span>
                        </el-button>
                    </div>
                    <div class="opt-area">
                        <el-link :href="'/#/login?type='+backType">返回登录</el-link>
                    </div>
                </el-form>
            </el-col>
        </el-row>

        <!--  底部  -->
        <div class="el-forgot-footer">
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
.forgot {
    .forgot-form {
        .el-input-group__append {
            width: 115px;
            padding: 0 !important;

            .forgot-code {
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
.forgot {
    display: flex;
    justify-content: center;
    align-items: center;
    height: 100%;
    background-color: #222d32;
    background-image: url("../../assets/image/login/login_bk.png");
    background-repeat: no-repeat;
    background-size: cover;

    .forgot-form {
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

    .el-forgot-footer {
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
