<template>
    <el-upload
        class="avatar-uploader"
        :action="action"
        :show-file-list=false
        :auto-upload=true
        :on-success="handleSuccess"
        :on-error="handleError">
        <img v-if="imageUrl" :src="imageUrl" class="avatar" alt=""/>
        <el-icon v-else class="avatar-uploader-icon">
            <Plus/>
        </el-icon>
    </el-upload>
</template>

<script setup lang="ts">
import type {UploadProps} from "element-plus";
import {computed} from "vue";
import {Plus} from "@element-plus/icons-vue";
import toast from "@soar/core/common/toast";
import {getFileUploadUrl, getFileViewUrl} from "@soar/core/api/file";

const emit = defineEmits(["update:modelValue"]);
const props = defineProps<{
    modelValue: any
}>();

const imageUrl = computed(() => {
    return getFileViewUrl(props.modelValue)
});

const action = getFileUploadUrl();

const handleSuccess: UploadProps["onSuccess"] = (response, uploadFile) => {
    if (uploadFile.response) {
        let resp = uploadFile.response as any;
        //废弃，改为通过modelValue构成url渲染图片 imageUrl.value = URL.createObjectURL(uploadFile.raw!);
        emit("update:modelValue", resp.data.fname);
    }
};
const handleError = (e: any) => {
    let msg = e.message;
    if (msg.startsWith("{")) {
        const obj = JSON.parse(msg);
        msg = obj.msg;
    }
    toast.error(msg);
}
</script>

<style scoped lang="scss">
.avatar {
    width: 146px;
    height: 146px;
}

.avatar-uploader {
    text-align: center;

    :deep(.el-upload) {
        border: 1px dashed var(--el-border-color);
        border-radius: 6px;
        cursor: pointer;
        position: relative;
        overflow: hidden;
        transition: var(--el-transition-duration-fast);

        &:hover {
            border-color: var(--el-color-primary);
        }
    }
}

:deep(.el-icon) {
    &.avatar-uploader-icon {
        font-size: 28px;
        color: #8c939d;
        width: 178px;
        height: 178px;
        text-align: center;
    }
}
</style>
