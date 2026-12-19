<template>
  <el-dialog
    :title="dialog.title"
    v-model="dialog.dialogFormVisible"
    @close="onClose"
    align-center
    destroy-on-close
    width="100%"
    style="height: 100%"
  >
    <el-container>
      <el-form
        :model="noticeModel"
        label-position="left"
        ref="noticeForm"
        label-width="100px"
        :rules="noticeFormRules"
      >
        <el-row>
          <el-col :span="12">
            <el-form-item label="封面" prop="cover">
              <UploadAvatar v-model="noticeModel.cover" />
            </el-form-item>
            <el-form-item label="类型" prop="type">
              <el-select v-model="noticeModel.type" placeholder="请选择类型">
                <el-option
                  v-for="option in optionData"
                  :key="option.value"
                  :label="option.label"
                  :value="option.value"
                />
              </el-select>
            </el-form-item>
            <el-form-item v-if="noticeModel.type == '3'" label="接收人" prop="recvs">
              <el-container class="recv-list">
                <el-tag
                  :closable="true"
                  @close="() => handleRemoveRecv(item)"
                  :key="index"
                  v-for="(item, index) in noticeModel.recvs"
                >
                  {{ item.uname }}
                </el-tag>
              </el-container>
              <el-link @click="chooseUser" style="margin-left: 10px">
                <el-icon>
                  <Plus />
                </el-icon>
                选择
              </el-link>
            </el-form-item>
            <el-form-item label="标题" prop="title">
              <el-input v-model="noticeModel.title" placeholder="标题" />
            </el-form-item>
            <el-form-item label="简介" prop="description">
              <el-input v-model="noticeModel.description" type="textarea" placeholder="简介" />
            </el-form-item>
            <el-form-item label="作者" prop="author">
              <el-input v-model="noticeModel.author" placeholder="作者" />
            </el-form-item>
            <el-form-item label="附件">
              <upload-file v-model="noticeModel.fileList" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item prop="content" label-width="0">
              <QuillEditor
                ref="myEditor"
                v-model="noticeModel.content"
                style="width: 100%; height: 50vh"
                :options="editorOption"
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
    </el-container>
    <template #footer>
      <div class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="dialog.dialogFormVisible = false">取 消</el-button>
      </div>
    </template>
  </el-dialog>
  <el-dialog title="用户选择" v-model="dialog.dialogUserVisible" align-center destroy-on-close width="80%">
    <system-user-choose @choose="chooseUserFinish"></system-user-choose>
  </el-dialog>
</template>

<script setup lang="ts">
import QuillEditor from "@soar/component/editor/Editor.vue";
import UploadAvatar from "@soar/component/upload/UploadAvatar.vue";
import UploadFile from "@soar/component/upload/UploadFile.vue";
import toast from "@soar/core/common/toast";
import { addNotice, getNoticeById, updateNotice, type NoticeRecord, type NoticeReceiver } from "@soar/core/api/notice";
import type { UserPayload } from "@soar/core/api/user";
import type { ApiResult } from "@soar/shared";
import { Plus } from "@element-plus/icons-vue";
import type { FormInstance, FormRules } from "element-plus";
import { nextTick, reactive, ref } from "vue";
import SystemUserChoose from "./UserChoose.vue";

const emit = defineEmits(["refresh"]);

type RequestError = {
  done?: boolean;
};

const dialog = reactive<{
  dialogFormVisible: boolean;
  dialogUserVisible: boolean;
  title: string;
  isEdit: boolean;
}>({
  dialogFormVisible: false,
  dialogUserVisible: false,
  title: "对话框",
  isEdit: false,
});

const editorOption = {
  placeholder: "请输入内容",
};

const noticeForm = ref<FormInstance | null>(null);

type NoticeFormModel = {
  id?: number;
  cover: string;
  type: string;
  title: string;
  description: string;
  content: string;
  files: string;
  readCnt: number;
  author: string;
  recvs: NoticeReceiver[];
  fileList: Array<{ file: number; title: string; url: string }>;
};

const noticeModel = reactive<NoticeFormModel>({
  cover: "",
  type: "",
  title: "",
  description: "",
  content: "",
  files: "",
  readCnt: 0,
  author: "",
  recvs: [],
  fileList: [],
});

const noticeFormRules: FormRules<NoticeFormModel> = {};

const optionData: { value: string; label: string }[] = [
  { value: "1", label: "公告" },
  { value: "2", label: "提醒" },
  { value: "3", label: "私信" },
];

function show(title: string, isEdit: boolean, data?: NoticeRecord) {
  dialog.title = title;
  dialog.isEdit = isEdit;
  if (isEdit && data?.id) {
    getNoticeById(data.id).then((ret: ApiResult<NoticeRecord>) => {
      if (ret.code === 0) {
        Object.assign(noticeModel, ret.data, {
          fileList: (ret.data.fileList || []).map((item) => ({
            file: item.file || 0,
            title: item.title || "",
            url: item.url || item.name || "",
          })),
          recvs: ret.data.recvs || [],
        });
      }
      dialog.dialogFormVisible = true;
    });
    return;
  }
  dialog.dialogFormVisible = true;
}

function submitForm(): void {
  noticeForm.value?.validate((valid: boolean) => {
    if (!valid) {
      return;
    }
    if (dialog.isEdit) {
      const data = Object.assign({}, noticeModel);
      updateNotice(data)
        .then((response: ApiResult<null>) => {
          emit("refresh", noticeModel);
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
      return;
    }
    addNotice(noticeModel)
      .then((response: ApiResult<null>) => {
        emit("refresh", noticeModel);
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
  Object.assign(noticeModel, {
    cover: "",
    type: "",
    title: "",
    description: "",
    content: "",
    files: "",
    readCnt: 0,
    recvs: [],
    fileList: [],
  });
}

function onClose() {
  nextTick(() => {
    reset();
  });
}

function chooseUser() {
  dialog.dialogUserVisible = true;
}

function chooseUserFinish(users: UserPayload[]) {
  if (users && users.length > 0) {
    users.map((item) => {
      if (!item.id || !item.name) {
        return;
      }
      let has = false;
      for (let i = 0; i < noticeModel.recvs.length; i++) {
        if ((noticeModel.recvs[i] as NoticeReceiver).userId == item.id) {
          has = true;
          break;
        }
      }
      if (!has) {
        noticeModel.recvs.push({ userId: item.id, uname: item.name });
      }
    });
  }
  dialog.dialogUserVisible = false;
}

function handleRemoveRecv(item: NoticeReceiver) {
  const index = noticeModel.recvs.indexOf(item);
  noticeModel.recvs.splice(index, 1);
}

defineExpose({ show });
</script>

<style scoped>
.el-col {
  padding: 0 10px;
}

.recv-list {
  .el-tag {
    margin-right: 5px;
  }
}
</style>
