<script setup lang="ts">
import {StoreGeneric, storeToRefs} from "pinia";
import { useAppStore } from "@soar/core/stores";
import { ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import PassModify from "@/views/user/PassModify.vue";
import LoginBox from "@/components/LoginBox.vue";
import {setupFederation} from "@/federation";

const appStore = useAppStore();

const router = useRouter();
const route = useRoute();
const { projectInfo } = storeToRefs(<StoreGeneric>appStore);

const modifyPwdDlg = ref(null);

const goHome = async function () {
    let path: any = "/";
    let query = route.query;
    if (query && query.redirect) {
        path = query.redirect || "";
        delete query.redirect;
    }
    await setupFederation();
    const view = { path: path, query: query };
    await router.replace(view);
};
const handleModifyPass = function (){
    modifyPwdDlg.value &&
    (modifyPwdDlg.value as any).show(true);
}
</script>
<template>
    <div class="login">
        <el-row>
            <el-col :span="16" class="center">
                <img
                    class="login-cover"
                    src="../../assets/image/login/login_cover.png"
                    alt=""
                />
            </el-col>
            <el-col :span="8">
                <LoginBox @success="goHome" @password="handleModifyPass" />
            </el-col>
        </el-row>

        <!--  底部  -->
        <div class="el-login-footer">
            <div>
                建议使用谷歌浏览器,火狐浏览器或者360浏览器（急速模式）访问本系统
            </div>
            <span
                >Copyright © {{ projectInfo.copyrightYear }}
                {{ projectInfo.copyrightCompany }} All Rights Reserved.</span
            >
            <p>
                <a target="_blank" href="https://beian.miit.gov.cn">{{
                    projectInfo.icp
                }}</a>
            </p>
        </div>
    </div>
    <PassModify ref="modifyPwdDlg" />
</template>
<style lang="scss" scoped>
.login {
    display: flex;
    justify-content: center;
    align-items: center;
    height: 100%;
    background-color: #222d32;
    background-image: url("../../assets/image/login/login_bk.png");
    background-repeat: no-repeat;
    background-size: cover;

    .center{
        display: flex;
        align-items: center;
    }

    .login-cover {
        width: 500px;
    }
    .el-login-footer {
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
