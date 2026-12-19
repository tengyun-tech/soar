<template>
  <el-dialog :title="dialog.title" v-model="dialog.dialogFormVisible"
             @close="onClose"
             align-center
             destroy-on-close
             width="800px">
    <el-form :model="ideaReplyModel" id="ideaForm" ref="ideaForm" label-width="100px">
      <el-form-item label-width="0">
        <div class="reply-list">
          <div v-for="item in replys" class="reply-item">
            <span class="reply-user">
              <img class="reply-avatar"
                   :src="'/api/file/view/avatar/'+item.createdBy"
                   :title="item.createByName"
                   @click="replyTo(item.createdBy,item.createByName)"/>
            </span>
            <span class="reply-content" v-html="parseContent(item)"></span>
            <span class="reply-time">{{ item.createdAt }}</span>
          </div>
        </div>
      </el-form-item>
      <el-form-item label-width="0" prop="content">
        <el-input v-model="ideaReplyModel.content" placeholder="请输入回复内容">
          <template #prepend v-if="!!ideaReplyModel.replyTo">@{{ideaReplyModel.replyToName}}</template>
        </el-input>
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button><el-button @click="dialog.dialogFormVisible=false">取 消</el-button>
        
      </div>
    </template>
  </el-dialog>
</template>
<script setup lang="ts">
import { nextTick, reactive, ref } from "vue";
import { replyIdea, getReplylist, type IdeaRecord, type ReplyIdeaPayload, type IdeaReplyRecord } from "@soar/system-api/system/idea";
import toast from "@soar/core/common/toast";
import type {ApiResult} from "@soar/shared";
import type {FormInstance, FormRules} from "element-plus";

const emit = defineEmits(["refresh"]);

type IdeaMentionUser = {
  userId: string;
  name: string;
};

const dialog = reactive<{
  dialogFormVisible: boolean,
  title: string,
}
>({
  dialogFormVisible: false,
  title: "回复"
});
// const editorOption: any = {
//     placeholder: "请输入内容"
// };
const ideaForm = ref<FormInstance | null>(null);
const ideaReplyModel = reactive<ReplyIdeaPayload & { replyToName: string }>({
  ideaId: null,
  replyTo: "",
  replyToName: "",
  content: ""
});
const ideaFormRules: FormRules<typeof ideaReplyModel> = {
  content: [
    { required: true, message: "请输入回复内容", trigger: ["blur", "change"] }
  ]
};

const replys = ref<IdeaReplyRecord[]>([]);

function show(data?: IdeaRecord) {
  if (data) {
    ideaReplyModel.ideaId = data.id || null;
    getReplylist(data.id || 0).then((response: ApiResult<IdeaReplyRecord[]>) => {
      replys.value = response.data || [];
    });
  }
  dialog.dialogFormVisible = true;
}

function submitForm(): void {
  ideaForm.value?.validate((valid: boolean) => {
    if (valid) {
      replyIdea(ideaReplyModel).then((response: ApiResult<null>) => {
        emit("refresh", ideaReplyModel);
        reset();
        dialog.dialogFormVisible = false;
        toast.success(response.msg||"回复成功");
      }).catch((e) => {
        console.error(e);
        toast.error("加载数据失败");
      });
    }
  });
}

/*重置表单*/
function reset(): void {
  Object.assign(ideaReplyModel, {
    ideaId: null,
    replyTo: "",
    replyToName: "",
    content: ""
  });
  replys.value = [];
}

/*关闭对话框*/
function onClose() {
  nextTick(() => {
    reset();
  });
}

function replyTo(userId: string, uname: string){
  ideaReplyModel.replyTo = userId;
  ideaReplyModel.replyToName = uname;
}

function parseContent(reply: IdeaReplyRecord){
  let content = reply.content || "";
  content = content.replace(/\n/g, '<br/>');
  if (!reply.replyTo) {
    return content;
  }
  let users: IdeaMentionUser[] = [];
  try {
    users = JSON.parse(reply.replyTo) as IdeaMentionUser[];
  } catch (error) {
    console.error(error);
    return content;
  }
  if (users && users.length > 0) {
    for (let i = 0; i < users.length; i++) {
      const user = users[i];
      const txt = '@' + user.name;
      content = content.replaceAll(txt, "<a href='javascript:void(0)' data-user-id='" + user.userId + "' onclick='window.handleAtLink(\""+user.userId+"\")' class='at-link'>" + txt + "</a>");
    }
  }
  return content;
}
//@ts-ignore
window.handleAtLink = function(userId: string){
  console.log(userId);
}

defineExpose({ show });
</script>
<style scoped>
  .reply-list {
    flex: 1;
    .reply-item {
      display: flex;
      flex-direction: row;
      flex: 1;
      padding: 3px 0;
      .reply-user {
        display: flex;
        flex-direction: column;
        align-items: center;
        margin-right: 8px;
        padding-top: 4px;
        .reply-avatar{
          width: 32px;
          height: 32px;
          justify-content: center;
          border-radius: 3px;
        }
      }

      .reply-content {
        flex: 1;
        line-height: 1.5em;
        .user-at{
          padding-right: 5px;
          cursor: pointer;
        }
      }

      .reply-time {
        text-align: right;
        color: #b1b1b1;
      }
    }
  }

</style>
