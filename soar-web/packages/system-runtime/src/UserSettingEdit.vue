<template>
  <el-dialog
    v-model="dialog.dialogFormVisible"
    :title="dialog.title"
    @close="onClose"
    align-center
    destroy-on-close
    width="600px"
  >
    <template #header>
      <div class="el-dialog-header">
        <el-icon><Edit /></el-icon>{{ dialog.title }}
      </div>
    </template>
    <div class="el-dialog-container">
      <el-form
        ref="settingForm"
        :model="settingModel"
        label-width="100px"
        :rules="settingFormRules"
      >
        <el-form-item label="用户" prop="userId">
          <el-input v-model="settingModel.userId" placeholder="请输入用户" />
        </el-form-item>
        <el-form-item label="收藏的菜单" prop="favMenu">
          <el-input v-model="settingModel.favMenu" type="textarea" placeholder="请输入内容" />
        </el-form-item>
        <el-form-item label="系统皮肤" prop="skin">
          <el-input v-model="settingModel.skin" placeholder="请输入系统皮肤" />
        </el-form-item>
      </el-form>
    </div>
    <template #footer>
      <div class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="dialog.dialogFormVisible = false">取 消</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import toast from "@soar/core/common/toast";
import {
  addUserSetting,
  updateUserSetting,
  type UserSettingRecord,
} from "@soar/core/api/userSetting";
import type { ApiResult } from "@soar/shared";
import { Edit } from "@element-plus/icons-vue";
import type { FormInstance, FormRules } from "element-plus";
import { nextTick, reactive, ref } from "vue";

const emit = defineEmits(["refresh"]);

type RequestError = {
  done?: boolean;
};

const dialog = reactive<{
  dialogFormVisible: boolean;
  title: string;
  isEdit: boolean;
}>({
  dialogFormVisible: false,
  title: "对话框",
  isEdit: false,
});

const settingForm = ref<FormInstance | null>(null);
const settingModel = reactive<UserSettingRecord>({
  userId: "",
  favMenu: "",
  skin: "",
});
const settingFormRules: FormRules<typeof settingModel> = {};

function show(title: string, isEdit: boolean, data?: UserSettingRecord) {
  dialog.title = title;
  dialog.isEdit = isEdit;
  if (data) {
    Object.assign(settingModel, data);
  }
  dialog.dialogFormVisible = true;
}

function submitForm(): void {
  settingForm.value?.validate((valid: boolean) => {
    if (!valid) {
      return;
    }
    if (dialog.isEdit) {
      updateUserSetting(settingModel)
        .then((response: ApiResult<null>) => {
          emit("refresh", settingModel);
          reset();
          dialog.dialogFormVisible = false;
          toast.success(response.msg);
        })
        .catch((e: RequestError) => {
          console.log(e);
          if (!e.done) {
            toast.error("加载数据失败");
          }
        });
      return;
    }
    addUserSetting(settingModel)
      .then((response: ApiResult<null>) => {
        emit("refresh", settingModel);
        reset();
        dialog.dialogFormVisible = false;
        toast.success(response.msg);
      })
      .catch((e: RequestError) => {
        console.error(e);
        if (!e.done) {
          toast.error("加载数据失败");
        }
      });
  });
}

function reset(): void {
  Object.assign(settingModel, {
    userId: "",
    favMenu: "",
    skin: "",
  });
}

function onClose() {
  nextTick(() => {
    reset();
  });
}

defineExpose({ show });
</script>

<style scoped lang="scss"></style>
