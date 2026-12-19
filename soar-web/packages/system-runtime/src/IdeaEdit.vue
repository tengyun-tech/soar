<template>
    <el-dialog :title="dialog.title" v-model="dialog.dialogFormVisible"
               @close="onClose"
               align-center
               destroy-on-close
               width="600px">
        <el-form :model="ideaModel" ref="ideaForm" label-width="100px" :rules="ideaFormRules">
            <el-form-item label="类型" prop="type">
                <el-select v-model="ideaModel.type" placeholder="请选择类型">
                    <el-option
                        v-for="option in optionData"
                        :key="option.value"
                        :label="option.label"
                        :value="option.value"/>
                </el-select>
            </el-form-item>
            <el-form-item label="内容" prop="content">
                <el-input v-model="ideaModel.content" type="textarea" placeholder="请输入内容" />
            </el-form-item>
            <el-form-item label="联系方式" prop="contact">
                <el-input v-model="ideaModel.contact" placeholder="请输入联系方式" />
            </el-form-item>
            <el-form-item label="图片" prop="img">
                <upload-file v-model="ideaModel.imgList" :limit="5" accept="image/*" />
            </el-form-item>
            <el-form-item label="已回复" prop="status" v-if="dialog.isEdit">
                <el-switch v-model="ideaModel.status" />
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
import { getCurrentInstance, nextTick, reactive, ref } from "vue";
import { addIdea, updateIdea, type IdeaRecord } from "@soar/system-api/system/idea";
import toast from "@soar/core/common/toast";
import UploadFile from "@soar/component/upload/UploadFile.vue";
import type {ApiResult} from "@soar/shared";
import type {FormInstance, FormRules} from "element-plus";

const instance = getCurrentInstance();
const emit = defineEmits(["refresh"]);

type UploadImageItem = {
    file: number;
    title: string;
    name?: string;
    url: string;
    delFlag?: number;
};

type IdeaSubmitPayload = Pick<IdeaRecord, "id" | "type" | "content" | "contact" | "img"> & {
    status: number;
};

const dialog = reactive<{
    dialogFormVisible: boolean,
    title: string,
    isEdit: boolean
}
>({
    dialogFormVisible: false,
    title: "对话框",
    isEdit: false
});
// const editorOption: any = {
//     placeholder: "请输入内容"
// };
const ideaForm = ref<FormInstance | null>(null);
const ideaModel = reactive<IdeaRecord & {
    imgList: UploadImageItem[];
}>({
    type: "",
    content: "",
    contact: "",
    img: "",
    imgList: [],
    status: false
});
const ideaFormRules: FormRules<typeof ideaModel> = {};
//下拉框选择内容，不用可删除
const optionData: { value: string, label: string }[] = [{ value: "1", label: "功能建议" },
    { value: "2", label: "BUG反馈" }, { value: "3", label: "业务咨询" }];

function show(title: string, isEdit: boolean, data?: IdeaRecord) {
    dialog.title = title;
    dialog.isEdit = isEdit;
    if (data) {
        Object.assign(ideaModel, data);
        ideaModel.status = data.status == 1 ? true : false;
        ideaModel.imgList = parseImgList(data.img || "");
    }
    dialog.dialogFormVisible = true;
}

function submitForm(): void {
    ideaForm.value?.validate((valid: boolean) => {
        if (valid) {
            const payload = buildSubmitPayload();
            if (dialog.isEdit) {
                //编辑
                updateIdea(payload).then((response: ApiResult<null>) => {
                    emit("refresh", ideaModel);
                    reset();
                    dialog.dialogFormVisible = false;
                    toast.success(response.msg || "保存成功");
                }).catch((e) => {
                    console.error(e);
                    if (!e.done) toast.error("加载数据失败");
                });
            } else {
                //新增
                addIdea(payload).then((response: ApiResult<null>) => {
                    emit("refresh", ideaModel);
                    reset();
                    dialog.dialogFormVisible = false;
                    toast.success(response.msg || "新增成功");
                }).catch((e) => {
                    console.error(e);
                    if (!e.done) toast.error("加载数据失败");
                });
            }
        }
    });
}

/*重置表单*/
function reset(): void {
    Object.assign(ideaModel, {
        type: "",
        content: "",
        contact: "",
        img: "",
        imgList: [],
        status: null
    });
}

function parseImgList(img: string) {
    if (!img) {
        return [] as UploadImageItem[];
    }
    return img
        .split(";")
        .map((item) => item.trim())
        .filter((item) => !!item)
        .slice(0, 5)
        .map((item, index): UploadImageItem => {
            const parts = item.split("/");
            const title = parts[parts.length - 1] || ("图片" + (index + 1));
            return { file: index, title, name: item, url: item };
        });
}

function joinImgList(list: UploadImageItem[]) {
    if (!Array.isArray(list)) {
        return "";
    }
    return list
        .filter((item) => item && item.delFlag !== 1)
        .map((item) => item.name || item.url || "")
        .filter((item) => !!item)
        .slice(0, 5)
        .join(";");
}

function buildSubmitPayload(): IdeaSubmitPayload {
    return {
        id: ideaModel.id,
        type: ideaModel.type,
        content: ideaModel.content,
        contact: ideaModel.contact,
        img: joinImgList(ideaModel.imgList),
        status: dialog.isEdit ? (ideaModel.status ? 1 : 0) : 0
    };
}

/*关闭对话框*/
function onClose() {
    nextTick(() => {
        reset();
    });
}

defineExpose({ show });
</script>
<style scoped>

</style>
