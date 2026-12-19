<template>
  <el-dialog
    :title="dialog.title"
    v-model="dialog.dialogFormVisible"
    @close="onClose"
    destroy-on-close
    width="80%"
  >
    <template #header>
      <div class="el-dialog-header">
        <el-icon>
          <Edit />
        </el-icon>
        {{ dialog.title }}
      </div>
    </template>
    <div class="el-dialog-container">
      <el-form :model="msgModel" ref="msgForm" label-width="100px" :rules="msgFormRules">
        <el-form-item label="接收人" prop="receiver">
          <UserSelect v-model="msgModel.receiver" placeholder="请输入接收人" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input type="textarea" :rows="15" ref="myEditor" v-model="msgModel.content" />
        </el-form-item>
      </el-form>
    </div>
    <template #footer>
      <div class="dialog-footer">
        <el-button type="primary" @click="submitForm">发 送</el-button>
        <el-button @click="dialog.dialogFormVisible = false">取 消</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import UserSelect from "@soar/component/UserSelect.vue";
import toast from "@soar/core/common/toast";
import { sendMsg } from "@soar/system-api/system/msg";
import type { ApiResult } from "@soar/shared";
import { Edit } from "@element-plus/icons-vue";
import type { FormInstance, FormRules } from "element-plus";
import { nextTick, reactive, ref } from "vue";
import type { MsgRecord, SendMsgPayload } from "@soar/system-api/system/msg";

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

const msgForm = ref<FormInstance | null>(null);

type MsgFormModel = Omit<SendMsgPayload, "receiver"> & { receiver: string };

const msgModel = reactive<MsgFormModel>({
  msgId: "",
  groupId: "",
  type: "",
  sender: null,
  receiver: "",
  content: "",
  replyTo: null,
  atUser: null,
  readed: 0,
});

const msgFormRules: FormRules<MsgFormModel> = {};

function show(title: string, isEdit: boolean, data?: MsgRecord) {
  dialog.title = title;
  dialog.isEdit = isEdit;
  if (data) {
    Object.assign(msgModel, data);
  }
  dialog.dialogFormVisible = true;
}

function submitForm(): void {
  msgForm.value?.validate((valid: boolean) => {
    if (!valid) {
      return;
    }
    sendMsg(msgModel)
      .then((response: ApiResult<null>) => {
        emit("refresh", msgModel);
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
  Object.assign(msgModel, {
    msgId: "",
    groupId: "",
    type: "",
    sender: "",
    receiver: "",
    content: "",
    replyTo: "",
    atUser: "",
    readed: 0,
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
