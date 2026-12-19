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
    <el-form :model="modifyPasswordModel" ref="mdPasswordForm" label-width="80px" :rules="modifyPasswordRules">
      <el-form-item label="旧密码" prop="oldPassword">
        <el-input v-model="modifyPasswordModel.oldPassword" placeholder="请输入旧密码" show-password />
      </el-form-item>
      <PasswordInput v-model="modifyPasswordModel.newPassword" />
      <el-form-item v-if="showTip">
        <div class="strong-level-tip">{{ tipMsg }}</div>
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="closeDialog" v-if="!showTip">取 消</el-button>
        <el-button type="primary" @click="submitModifyPassword" :disabled="!modifyPasswordModel.newPassword">保 存</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { nextTick, reactive, ref } from "vue";
import { StoreGeneric, storeToRefs } from "pinia";

import { useUserStore } from "@soar/core/stores";
import { modifyPassword } from "@soar/core/api/user";
import toast from "@soar/core/common/toast";
import PasswordInput from "@soar/component/PasswordInput.vue";

const userStore = useUserStore();
const { userInfo } = storeToRefs(<StoreGeneric>userStore);
const mdPasswordForm = ref(null);
const showTip = ref(!userInfo.value.passwordLevel);
const tipMsg = ref("您的密码强度不符合要求，请先完成密码修改。");

const dialog = reactive({
  visible: false,
  title: "修改密码",
  showClose: !showTip.value,
});

const modifyPasswordModel: any = reactive({
  oldPassword: "",
  newPassword: "",
});

const modifyPasswordRules: any = {
  oldPassword: [{ required: true, message: "原密码不能为空", trigger: ["blur"] }],
  newPassword: [{ required: true, message: "新密码不能为空", trigger: ["blur"] }],
};

const submitModifyPassword = function () {
  (mdPasswordForm.value as any).validate((valid: boolean) => {
    if (valid) {
      modifyPassword(modifyPasswordModel.newPassword, modifyPasswordModel.oldPassword).then((response: any) => {
        dialog.visible = false;
        toast.success(response.msg || "修改成功");
        setTimeout(() => {
          userStore.logout().then(() => {
            location.reload();
          });
        }, 500);
      });
    }
  });
};

const reset = function (): void {
  (mdPasswordForm.value as any).resetFields();
};

const closeDialog = function () {
  if (showTip.value) {
    toast.warning(`${tipMsg.value}，为了您的数据安全，请先完成密码修改。`);
    return;
  }
  dialog.visible = false;
  nextTick(() => {
    reset();
  });
};

const show = function (force?: boolean, msg?: string) {
  dialog.visible = true;
  dialog.showClose = !force;
  if (force) {
    showTip.value = true;
    tipMsg.value = msg || "您的密码强度不符合要求，请先完成密码修改。";
  }
};

defineExpose({ show });
</script>

<style lang="scss" scoped>
.strong-level-tip {
  color: red;
}
</style>
