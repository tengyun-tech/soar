<script setup lang="ts">
import { reactive, ref } from "vue";
import { StoreGeneric, storeToRefs } from "pinia";
import type { FormInstance } from "element-plus";

import { useAppStore, useUserStore } from "@soar/core/stores";
import { getKaptchaImage } from "@soar/core/api/validcode";
import type { LoginResponseData } from "@soar/core/api/login";
import toast from "@soar/core/common/toast";
import type { ApiResult } from "@soar/shared";

interface RequestError {
  msg?: string;
}

const emit = defineEmits(["success", "password"]);
const userStore = useUserStore();
const appStore = useAppStore();
const { projectInfo } = storeToRefs(<StoreGeneric>appStore);

const loginForm = reactive({
  userType: "",
  userName: "",
  password: "",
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

const handleLogin = function () {
  appStore.clear();
  loginFormRef.value?.validate((valid: boolean) => {
    if (valid) {
      loading.value = true;
      userStore
        .login(loginForm)
        .then((res: ApiResult<LoginResponseData>) => {
          loading.value = false;
          if (res.code === 0 && res.data.user) {
            if (res.data.user.passwordLevel === false) {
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
          console.error(err);
          loading.value = false;
          getCode();
        });
    }
  });
};

const getCode = function () {
  getKaptchaImage()
    .then((res: any) => {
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
  <div class="login-container">
    <h2 class="login-title">欢迎登录</h2>
    <p class="login-subtitle">{{ projectInfo.name }}</p>
    <el-form ref="loginFormRef" class="login-form" :model="loginForm" :rules="loginRules">
      <el-form-item prop="userName">
        <label for="userName" class="form-label">用户名 / 手机号 / 邮箱</label>
        <el-input id="userName" v-model="loginForm.userName" autocomplete="off" placeholder="请输入用户名" />
      </el-form-item>

      <el-form-item prop="password">
        <label for="password" class="form-label">密码</label>
        <el-input id="password" v-model="loginForm.password" type="password" autocomplete="off" placeholder="请输入密码" />
      </el-form-item>

      <el-form-item prop="code">
        <label for="code" class="form-label">验证码</label>
        <el-input v-model="loginForm.code" auto-complete="off" placeholder="验证码" @keyup.enter="handleLogin">
          <template #append>
            <img class="login-code" :src="codeUrl" alt="" @click="getCode" />
          </template>
        </el-input>
      </el-form-item>
    </el-form>

    <div class="login-options">
      <a href="/#/forgot" class="forgot-link">忘记密码？</a>
    </div>

    <el-button @click="handleLogin" class="btn-submit" :loading="loading">
      立即登录
    </el-button>
  </div>
</template>

<style scoped lang="scss">
.login-container {
  display: flex;
  flex-direction: column;
  gap: 24px;
  width: 420px;
  padding: 32px 32px 40px;
  border-radius: 16px;
  background: #ffffff;
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.12);
}

.login-title {
  margin: 0;
  font-size: 24px;
  font-weight: 700;
  color: #1f2937;
}

.login-subtitle {
  margin: -8px 0 0;
  font-size: 14px;
  color: #6b7280;
}

.form-label {
  display: block;
  margin-bottom: 4px;
  font-size: 14px;
  font-weight: 500;
  color: #374151;
}

.login-options {
  display: flex;
  justify-content: flex-end;
}

.forgot-link {
  color: #2563eb;
  text-decoration: underline;
}

.btn-submit {
  width: 100%;
  height: 48px;
  border: 0;
  border-radius: 8px;
  background: linear-gradient(to right, #1d4ed8, #0f766e);
  color: #fff;
}

:deep(.el-input-group__append) {
  width: 115px;
  padding: 0 !important;

  .login-code {
    width: 115px;
    height: calc(100% - 2px);
    margin-left: -2px;
    cursor: pointer;
  }
}
</style>
