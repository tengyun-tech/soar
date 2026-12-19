<script setup lang="ts">
import Cropper from './Cropper.vue';
import {computed, reactive, ref} from "vue";

const props = defineProps({
    circleUrl: {type: String, default: ''},
    size: {type: [String, Number], default: 'auto'}
});

const emit = defineEmits(['onSave']);

const cropperModel = ref(false); // 剪裁组件弹窗开关
const title = '修改头像';

const avatarSize = computed(() => {
    {
        const avatarSize: any = {};
        if (props.size === 'auto') {
            avatarSize.width = '100%';
            avatarSize.height = '100%';
            avatarSize.lineHeight = '100%';
            avatarSize.fontSize = '100%';
            avatarSize.size = 'large';
        } else {
            avatarSize.width = props.size + 'px';
            avatarSize.height = props.size + 'px';
            avatarSize.lineHeight = props.size + 'px';
            if (typeof props.size === 'number') {
                avatarSize.fontSize = (props.size / 6) + 'px';
                avatarSize.size = props.size;
            } else {
                avatarSize.fontSize = '100%';
                avatarSize.size = 'large';
            }
        }
        return avatarSize;
    }
});

const options: any = reactive({
    img: '', //裁剪图片的地址
    autoCrop: true, // 是否默认生成截图框
    autoCropWidth: 200, // 默认生成截图框宽度
    autoCropHeight: 200, // 默认生成截图框高度
    fixedBox: true // 固定截图框大小 不允许改变
});

const handleCrop = function (file: any, files: any) {
    // 点击弹出剪裁框
    file = file.raw;
    options.img = window.URL.createObjectURL(new Blob([file], {type: file.type}));
    cropperModel.value = true;
}

const uploadImage = function (data: any) {
    emit('onSave', data, (result: boolean) => {
        if (result) {
            cropperModel.value = false;
        }
    })
    // todo 交给业务取保存
    // fileUpload(data).then((res: any) => {
    //   cropperModel.value = false;
    //   handleAvatarSuccess(res);
    // }).catch((e) => {
    //   console.error(e);
    // });
}


const beforeClose = function (done: any) {
    cropperModel.value = false;
}
</script>
<template>
    <div class="user-avatar">
        <el-upload
            class="avatar-uploader"
            action=""
            :auto-upload="false"
            :show-file-list="false"
            :on-change="handleCrop">
            <el-avatar v-if="circleUrl" :size="avatarSize.size" :src="circleUrl" alt="用户头像" :key="circleUrl">
                <i class="el-icon-plus avatar-uploader-icon"
                   :style="{width:avatarSize.width,height:avatarSize.height,'line-height':avatarSize.lineHeight,'font-size':avatarSize.fontSize}"/>
            </el-avatar>
            <i v-else class="el-icon-plus avatar-uploader-icon"
               :style="{width:avatarSize.width,height:avatarSize.height,'line-height':avatarSize.lineHeight,'font-size':avatarSize.fontSize}"/>
        </el-upload>
        <!-- 剪裁组件弹窗 -->
        <el-dialog :title="title" v-model="cropperModel" align-center center width="800px" :close-on-click-modal="false">
            <cropper ref="cropper" :options="options" @upload="uploadImage">
            </cropper>
        </el-dialog>
    </div>
</template>

<style lang="scss">
.user-avatar {
    .avatar-uploader {

        .el-upload {
            border: 1px dashed #d9d9d9;
            border-radius: 50%;
            cursor: pointer;
            position: relative;
            overflow: hidden;
        }

        .el-upload:hover {
            border-color: #409EFF;
        }

        .avatar-uploader-icon {
            font-size: 28px;
            color: #8c939d;
            text-align: center;
        }
    }
}

</style>

