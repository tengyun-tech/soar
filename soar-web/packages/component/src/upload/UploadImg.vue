<template>
    <el-upload
        v-model:file-list="fileList"
        :action="action"
        list-type="picture-card"
        :auto-upload=true
        :multiple=false
        :on-preview="handlePreview"
        :on-remove="handleRemove"
        :before-remove="beforeRemove"
        :on-success="handleSuccess"
        :limit="limit"
        :on-exceed="handleExceed">
        <el-icon class="avatar-uploader-icon">
            <Plus />
        </el-icon>
    </el-upload>
</template>

<script setup lang="ts">
import type { UploadProps, UploadUserFile } from "element-plus";
import { reactive, ref } from "vue";
import { Plus } from "@element-plus/icons-vue";
import {getFileUploadUrl} from "@soar/core/api/file";
import toast from "@soar/core/common/toast";

const emit = defineEmits(["update:modelValue"]);
const limit = ref(1);

const fileList = reactive<UploadUserFile[]>([]);
const props = defineProps<{
    options?: any,
    modelValue: { fid: string, title: string, url: string }[]
}>();
const files: any = ref(props.modelValue);
if (files.value) {
    files.value.map((item: { fid: any; title: any; url: any; }) => {
        fileList.push({ uid: item.fid, name: item.title, url: item.url, status: "success" });
    });
} else {
    files.value = [];
}

const action = getFileUploadUrl();

const handleRemove: UploadProps["onRemove"] = (file, uploadFiles) => {
    //找到文件标记为删除
    files.value.map((item: { file: number; url: string | undefined; delFlag: number; }) => {
        if (item.file == file.uid || item.url == file.url) {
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
        `The limit is ${limit.value}, you selected ${files.length} files this time, add up to ${
            files.length + uploadFiles.length
        } totally`
    );
};

const handleSuccess: UploadProps["onSuccess"] = (response, uploadFile) => {
    //imageUrl.value = URL.createObjectURL(uploadFile.raw!)
    if (uploadFile.response) {
        let resp = uploadFile.response as any;
        files.value.push(resp.data);
        emit("update:modelValue", files.value);
    }
};

const beforeRemove: UploadProps["beforeRemove"] = (uploadFile, uploadFiles) => {
    return toast.confirm(
        `确认要删除 ${uploadFile.name} 吗?`
    ).then(
        () => true,
        () => false
    );
};
</script>

<style scoped lang="scss">
.avatar {
    width: 146px;
    height: 146px;
}
</style>
