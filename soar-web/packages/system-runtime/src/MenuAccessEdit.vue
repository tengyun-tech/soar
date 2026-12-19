<template>
  <el-dialog
    :title="dialog.title"
    v-model="dialog.dialogFormVisible"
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
      <el-form :model="accessModel" ref="accessForm" label-width="100px" :rules="accessFormRules">
        <el-form-item label="用户" prop="userId">
          <el-input v-model="accessModel.userId" placeholder="请输入用户" />
        </el-form-item>
        <el-form-item label="菜单UID" prop="menuId">
          <el-input v-model="accessModel.menuId" placeholder="请输入菜单UID" />
        </el-form-item>
        <el-form-item label="访问次数" prop="quantity">
          <el-input v-model="accessModel.quantity" placeholder="请输入访问次数" />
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
import { addMenuAccess, updateMenuAccess, type MenuAccessRecord } from "@soar/core/api/access";
import toast from "@soar/core/common/toast";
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

const accessForm = ref<FormInstance | null>(null);
const accessModel = reactive<MenuAccessRecord>({
  userId: 0,
  menuId: 0,
  quantity: 0,
});

const accessFormRules: FormRules<typeof accessModel> = {};

function show(title: string, isEdit: boolean, data?: MenuAccessRecord) {
  dialog.title = title;
  dialog.isEdit = isEdit;
  if (data) {
    Object.assign(accessModel, data);
  }
  dialog.dialogFormVisible = true;
}

function submitForm(): void {
  accessForm.value?.validate((valid: boolean) => {
    if (!valid) {
      return;
    }
    if (dialog.isEdit) {
      updateMenuAccess(accessModel).then((response: ApiResult<null>) => {
        emit("refresh", accessModel);
        reset();
        dialog.dialogFormVisible = false;
        toast.success(response.msg);
      }).catch((e: RequestError) => {
        console.log(e);
        if (!e.done) {
          toast.error("加载数据失败");
        }
      });
      return;
    }
    addMenuAccess(Number(accessModel.menuId)).then((response: ApiResult<null>) => {
      emit("refresh", accessModel);
      reset();
      dialog.dialogFormVisible = false;
      toast.success(response.msg);
    }).catch((e: RequestError) => {
      console.error(e);
      if (!e.done) {
        toast.error("加载数据失败");
      }
    });
  });
}

function reset(): void {
  Object.assign(accessModel, {
    userId: 0,
    menuId: 0,
    quantity: 0,
  });
}

function onClose() {
  nextTick(() => {
    reset();
  });
}

defineExpose({ show });
</script>
