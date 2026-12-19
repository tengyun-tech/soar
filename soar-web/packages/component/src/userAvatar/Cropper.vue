<script setup lang="ts">
import { reactive, ref } from "vue";
import { Plus, Minus, ArrowLeft, ArrowRight } from "@element-plus/icons-vue";

const props = defineProps({
  options:{type: Object, default: {
      img: '', //裁剪图片的地址
      autoCrop: true, // 是否默认生成截图框
      autoCropWidth: 200, // 默认生成截图框宽度
      autoCropHeight: 200, // 默认生成截图框高度
      fixedBox: true // 固定截图框大小 不允许改变
    }},
  formDataName:{type: String, default: 'file'}
});

const emit = defineEmits(['upload']);


const cropper = ref(null);


const previews: any = ref({});

const option = reactive({
  img: props.options?.img,
  size: 1,
  full: false,
  outputType: "png",
  canMove: true,
  fixedBox: props.options?.fixedBox,
  original: false,
  canMoveBox: true,
  autoCrop: props.options?.autoCrop,
  // 只有自动截图开启 宽度高度才生效
  autoCropWidth: props.options?.autoCropWidth,
  autoCropHeight: props.options?.autoCropHeight,
  centerBox: false,
  high: false,
  cropData: {},
  enlarge: 1,
  mode: 'contain',
  maxImgSize: 3000,
  limitMinSize: [50, 50],
  fixed: false,
  fixedNumber: [2, 1],
  fillColor: '',
});

// 向左旋转
const rotateLeft = function() {
  (cropper.value as any).rotateLeft();
}

// 向右旋转
const rotateRight = function() {
  (cropper.value as any).rotateRight();
}

// 图片缩放
const changeScale = function(num: number) {
  num = num || 1;
  (cropper.value as any).changeScale(num);
}

// 上传图片
const uploadImg = function() {
  (cropper.value as any).getCropBlob((data: any) => {
    const formData = new FormData();
    formData.append(props.formDataName, data);
    upload(formData);
    (cropper.value as any).clearCrop();
  });
}

const upload = function(res: any) {
  emit('upload', res);
}

// 实时预览
const realTime = function(data: any) {
  previews.value = data;
}
const imgLoad = (msg: any) => {
  console.log(msg);
}

const cropMoving = (data: any) => {
  option.cropData = data;
}
</script>
<template>
  <div>
    <el-row>
      <el-col :xs="24" :md="12" :style="{height: '350px'}">
        <vueCropper
          ref="cropper"
          v-bind="option"
          @realTime="realTime"
          @imgLoad="imgLoad"
          @cropMoving="cropMoving"
        ></vueCropper>
      </el-col>
      <el-col :xs="24" :md="12" :style="{height: '350px'}">
        <span class="avatar-title">头像预览</span>
        <div class="avatar-upload-preview" :style="{'width':`${previews.w}px`,'height':`${previews.h}px`}">
            <img :src="previews.url" :style="previews.img" alt="头像"/>
        </div>
      </el-col>
    </el-row>
    <br/>
    <el-row>
      <el-col :lg="{span: 1, offset: 2}" :md="2">
        <el-button :icon="Plus" size="small" @click="changeScale(1)"/>
      </el-col>
      <el-col :lg="{span: 1, offset: 1}" :md="2">
        <el-button :icon="Minus" size="small" @click="changeScale(-1)"/>
      </el-col>
      <el-col :lg="{span: 1, offset: 1}" :md="2">
        <el-button :icon="ArrowLeft" size="small" @click="rotateLeft()"/>
      </el-col>
      <el-col :lg="{span: 1, offset: 1}" :md="2">
        <el-button :icon="ArrowRight" size="small" @click="rotateRight()"/>
      </el-col>
      <el-col :lg="{span: 2, offset: 6}" :md="2">
        <el-button type="primary" size="small" @click="uploadImg()">上 传</el-button>
      </el-col>
    </el-row>
  </div>
</template>
<style scoped lang="scss">
.avatar-title {
  display: block;
  text-align: center;
}

.avatar-upload-preview {
  position: absolute;
  top: 50%;
  transform: translate(50%, -50%);
  width: 180px;
  height: 180px;
  border-radius: 50%;
  box-shadow: 0 0 4px #ccc;
  overflow: hidden;
}
</style>

