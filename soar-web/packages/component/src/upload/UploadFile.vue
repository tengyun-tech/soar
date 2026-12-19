<template>
    <el-upload
        drag
        v-model:file-list="fileList"
        :action="action"
        multiple
        :on-preview="handlePreview"
        :on-remove="handleRemove"
        :before-remove="beforeRemove"
        :on-success="handleSuccess"
        :limit="limit"
        :on-exceed="handleExceed"
        :before-upload="handleBeforeUpload"
        :accept="props.accept"
    >
        <i class="el-icon-upload"/>
        <div class="el-upload__text">将文件拖到此处，或<em>点击上传</em></div>
        <template #tip>
            <div class="el-upload__tip">
                可传{{ limit }}个文件，单个文件大小不要超过 100MB.
            </div>
        </template>
    </el-upload>
</template>

<script setup lang="ts">
import type {UploadProps, UploadUserFile} from "element-plus";
import {ref} from "vue";
import toast from "@soar/core/common/toast";
import {getFileUploadUrl} from "@soar/core/api/file";

const emit = defineEmits(["update:modelValue", "success"]);

const fileList = ref<UploadUserFile[]>([]);
const props = defineProps<{
    options?: { type: any; default: {} };
    modelValue: { file: number; title: string; url: string }[];
    limit?: number;
    beforeUpload?: (rawFile: any) => boolean;
    accept?: string;
}>();
const limit = props.limit || 3;

const files = ref<any>(props.modelValue);
if (files.value) {
    if (typeof files.value.length != "undefined") {
        files.value.map((item: { file: number; title: string; url: string }, index: number) => {
            fileList.value.push({
                uid: item.file,
                name: item.title,
                status: "success",
            });
        });
    } else {
        fileList.value.push({
            uid: files.value.name,
            name: files.value.title,
            status: "success",
        });
    }
} else {
    files.value = [];
}

const action = getFileUploadUrl();
let silenceRemove = false;

const handleRemove: UploadProps["onRemove"] = (file, uploadFiles) => {
    //找到文件标记为删除
    files.value.map((item: { name: number; delFlag: number; }) => {
        if (item.name == file.uid) {
            item.delFlag = 1;
        }
    });
    emit("update:modelValue", files.value);
};

const handlePreview: UploadProps["onPreview"] = (uploadFile) => {
    if (uploadFile.response) {
        //新文件
        let resp = uploadFile.response as any;
        window.open(resp.data.url);
    } else if (uploadFile.url) {
        //旧文件
        window.open(uploadFile.url);
    }
};

const handleExceed: UploadProps["onExceed"] = (files, uploadFiles) => {
    toast.warning(
        `The limit is ${limit}, you selected ${
            files.length
        } files this time, add up to ${
            files.length + uploadFiles.length
        } totally`
    );
};

const handleSuccess: UploadProps["onSuccess"] = (response, uploadFile) => {
    //imageUrl.value = URL.createObjectURL(uploadFile.raw!)
    if (uploadFile.response) {
        let resp = uploadFile.response as any;
        if (resp.code == 0) {
            files.value.push({title: resp.data.title, name: resp.data.fname});
            emit("update:modelValue", files.value);
            emit("success", resp.data);
        } else {
            toast.error(resp.msg);
        }
    }
};

const beforeRemove: UploadProps["beforeRemove"] = (uploadFile, uploadFiles) => {
    if (silenceRemove) {
        silenceRemove = false;
        return true;
    }
    return toast.confirm(`确认要删除 ${uploadFile.name} 吗?`).then(
        () => true,
        () => false
    );
};

const handleBeforeUpload: UploadProps["beforeUpload"] = (rawFile) => {
    if (props.beforeUpload) {
        let f = props.beforeUpload(rawFile);
        if (!f) {
            silenceRemove = true;
        }
        return f;
    }
    return true;
};
</script>

<style scoped lang="scss">
</style>
