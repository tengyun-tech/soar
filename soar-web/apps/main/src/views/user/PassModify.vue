<template>
    <el-dialog
        v-model="dialog.visible"
        :title="dialog.title"
        width="600px"
        align-center
        center
        :close-on-click-modal="false"
        :close-on-press-escape="false"
        :show-close="dialog.showClose"
    >
        <el-form :model="modifyPasswordModel" ref="mdPasswordForm" label-width="80px"
                 :rules="modifyPasswordRules">
            <el-form-item label="旧密码" prop="oldPassword">
                <el-input v-model="modifyPasswordModel.oldPassword" placeholder="请输入旧密码"
                          show-password />
            </el-form-item>
            <PasswordInput v-model="modifyPasswordModel.newPassword" />
            <el-form-item v-if="showTip">
                <div class="strong-level-tip">
                    {{ tipMsg }}
                </div>
            </el-form-item>
        </el-form>
        <template #footer>
            <div class="dialog-footer">
                <el-button @click="closeDialog" v-if="!showTip"> 取 消</el-button>
                <el-button type="primary" @click="submitModifyPassword" :disabled="!modifyPasswordModel.newPassword"> 保
                    存
                </el-button>
            </div>
        </template>
    </el-dialog>
</template>
<script setup lang="ts">
import { reactive, nextTick, ref } from "vue";
import { modifyPassword } from "@soar/core/api/user";
import {StoreGeneric, storeToRefs} from "pinia";
import { useUserStore } from "@soar/core/stores";
import toast from "@soar/core/common/toast";
import PasswordInput from "@soar/component/PasswordInput.vue";

const userStore = useUserStore();
const { userInfo } = storeToRefs(<StoreGeneric>userStore);
const mdPasswordForm = ref(null);
const showTip = ref(!userInfo.value.passwordLevel);
const tipMsg = ref("您的密码强度不符合要求，请及时修改密码，否则需要权限的接口将无法访问！！！");

const dialog = reactive({
    visible: false,
    title: "修改密码",
    showClose: !showTip.value
});
const modifyPasswordModel: any = reactive({
    oldPassword: "",
    newPassword: ""
});
const validatePass = (rule: any, value: any, callback: any) => {
    if (value === "") {
        callback(new Error("请再次输入密码"));
    } else if (value !== modifyPasswordModel.newPassword) {
        callback(new Error("两次输入密码不一致!"));
    } else {
        callback();
    }
};
const modifyPasswordRules: any = {
    oldPassword: [
        { required: true, message: "原密码不能为空", trigger: ["blur"] }
    ],
    newPassword: [
        { required: true, message: "新密码不能为空，请确保确认密码和新密码一致", trigger: ["blur"] }
    ]
};

const submitModifyPassword = function() {
    (mdPasswordForm.value as any).validate((valid: boolean) => {
        if (valid) {
            modifyPassword(modifyPasswordModel.newPassword, modifyPasswordModel.oldPassword).then((response: any) => {
                dialog.visible = false;
                toast.success(response.msg||"修改成功");
                setTimeout(() => {
                    userStore.logout().then(() => {
                        location.reload();
                    }).catch((err: any) => {
                        console.log(err);
                    });
                }, 500);
            }).catch((e) => {
                console.error(e);
            });
        }
    });
};
/*重置表单*/
const reset = function(): void {
    (mdPasswordForm.value as any).resetFields();
};

/*关闭对话框*/
const closeDialog = function() {
    if (showTip.value) {
        toast.warning(tipMsg.value + "，为了您的数据安全，请先完成密码修改！");
        return;
    }
    dialog.visible = false;
    nextTick(() => {
        reset();
    });
};
const show = function(force?: boolean, msg?: string) {
    dialog.visible = true;
    dialog.showClose = !force;
    if (force) {
        showTip.value = true;
        if (msg) {
            tipMsg.value = msg || "您的密码强度不符合要求，请及时修改密码，否则需要权限的接口将无法访问！！！";
        }
    }
};
defineExpose({ show });
</script>
<style lang="scss" scoped>
.strong-level-tip {
    color: red;
}
</style>
