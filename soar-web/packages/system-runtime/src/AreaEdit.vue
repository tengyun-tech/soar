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
      <el-form :model="areaModel" ref="areaForm" label-width="100px" :rules="areaFormRules">
        <el-form-item label="地区编码" prop="code">
          <el-input v-model="areaModel.code" placeholder="请输入地区编码" />
        </el-form-item>
        <el-form-item label="地区名称" prop="name">
          <el-input v-model="areaModel.name" placeholder="请输入地区名称" />
        </el-form-item>
        <el-form-item label="地区等级 分省市区" prop="level">
          <el-input v-model="areaModel.level" placeholder="请输入地区等级 分省市区" />
        </el-form-item>
        <el-form-item label="祖籍ID列表" prop="ancestors">
          <el-input v-model="areaModel.ancestors" type="textarea" placeholder="请输入内容" />
        </el-form-item>
        <el-form-item label="祖籍名列表" prop="ancestorsName">
          <el-input v-model="areaModel.ancestorsName" type="textarea" placeholder="请输入内容" />
        </el-form-item>
        <el-form-item label="父id" prop="parentId">
          <el-input v-model="areaModel.parentId" placeholder="请输入父id" />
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
import { addArea, updateArea } from "@soar/system-api/system/area";
import type { ApiResult } from "@soar/shared";
import { Edit } from "@element-plus/icons-vue";
import type { FormInstance, FormRules } from "element-plus";
import { nextTick, reactive, ref } from "vue";
import type { AreaRecord } from "@soar/system-api/system/area";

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

const areaForm = ref<FormInstance | null>(null);
const areaModel = reactive<AreaRecord>({
  code: "",
  name: "",
  level: "",
  ancestors: "",
  ancestorsName: "",
  parentId: "",
});
const areaFormRules: FormRules<typeof areaModel> = {};

function show(title: string, isEdit: boolean, data?: AreaRecord) {
  dialog.title = title;
  dialog.isEdit = isEdit;
  if (data) {
    Object.assign(areaModel, data);
  }
  dialog.dialogFormVisible = true;
}

function submitForm(): void {
  areaForm.value?.validate((valid: boolean) => {
    if (!valid) {
      return;
    }
    if (dialog.isEdit) {
      updateArea(areaModel)
        .then((response: ApiResult<null>) => {
          emit("refresh", areaModel);
          reset();
          dialog.dialogFormVisible = false;
          toast.success(response.msg || "保存成功");
        })
        .catch((e: RequestError) => {
          console.log(e);
          if (!e.done) {
            toast.error("加载数据失败");
          }
        });
      return;
    }
    addArea(areaModel)
      .then((response: ApiResult<null>) => {
        emit("refresh", areaModel);
        reset();
        dialog.dialogFormVisible = false;
        toast.success(response.msg || "新增成功");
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
  Object.assign(areaModel, {
    code: "",
    name: "",
    level: "",
    ancestors: "",
    ancestorsName: "",
    parentId: "",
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
