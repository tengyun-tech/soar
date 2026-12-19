<template>
  <el-dialog
    :title="dialog.title"
    v-model="dialog.dialogFormVisible"
    @close="onClose"
    align-center
    destroy-on-close
    width="800px"
  >
    <template #header>
      <div class="el-dialog-header">
        <el-icon><Edit /></el-icon>{{ dialog.title }}
      </div>
    </template>
    <div class="el-dialog-container">
      <el-form :model="dictModel" ref="dictForm" label-width="100px" :rules="dictFormRules">
        <el-form-item label="字典编码" prop="dictCode">
          <el-input v-model="dictModel.dictCode" placeholder="请输入字典编码" />
        </el-form-item>
        <el-form-item label="字典名称" prop="dictName">
          <el-input v-model="dictModel.dictName" placeholder="请输入字典名称" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="dictModel.status">
            <el-radio v-for="option in optionData" :key="option.value" :value="option.value">{{ option.label }}</el-radio>
          </el-radio-group>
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
import { addDict, updateDict, type DictItem } from "@soar/system-api/system/dict";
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

const dictForm = ref<FormInstance | null>(null);
const dictModel = reactive<DictItem>({
  dictCode: "",
  dictName: "",
  status: "",
});
const dictFormRules: FormRules<typeof dictModel> = {
  dictCode: [{ required: true, message: "字典编码不能为空", trigger: "blur" }],
  dictName: [{ required: true, message: "字典名称不能为空", trigger: "blur" }],
  status: [{ required: true, message: "状态不能为空", trigger: "blur" }],
};
const optionData: { value: number; label: string }[] = [
  { value: 0, label: "禁用" },
  { value: 1, label: "启用" },
];

function show(title: string, isEdit: boolean, data?: Partial<DictItem>) {
  dialog.title = title;
  dialog.isEdit = isEdit;
  if (data) {
    Object.assign(dictModel, data);
  }
  dialog.dialogFormVisible = true;
}

function submitForm(): void {
  dictForm.value?.validate((valid: boolean) => {
    if (!valid) {
      return;
    }
    if (dialog.isEdit) {
      updateDict(dictModel)
        .then((response: ApiResult<null>) => {
          emit("refresh", dictModel);
          reset();
          dialog.dialogFormVisible = false;
          toast.success(response.msg || "保存成功");
        })
        .catch((e: RequestError) => {
          console.log(e);
          if (!e.done) {
            toast.error("保存数据失败");
          }
        });
      return;
    }
    addDict(dictModel)
      .then((response: ApiResult<null>) => {
        emit("refresh", dictModel);
        reset();
        dialog.dialogFormVisible = false;
        toast.success(response.msg || "新增成功");
      })
      .catch((e: RequestError) => {
        console.error(e);
        if (!e.done) {
          toast.error("保存数据失败");
        }
      });
  });
}

function reset(): void {
  Object.assign(dictModel, {
    dictCode: "",
    dictName: "",
    status: "",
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
