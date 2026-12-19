<template>
    <el-image class="image-viewer"
              :src="avatar"
              :style="'width:'+width+';height:'+height"
              :zoom-rate="1.2"
              :max-scale="7"
              :min-scale="0.2"
              :preview-src-list="srcList"
              :initial-index="initialIndex"
              fit="cover" />
</template>

<script setup lang="ts">
import { computed, ref } from "vue";

const props = defineProps<{ src: string, images: string[], modelValue: string, width: string, height: string }>();
const width = ref(props.width || "100%");
const height = ref(props.height || "100%");
const avatar = computed(() => {
    return "/file/view/" + (props.src || props.modelValue);
});
const initialIndex = computed(() => {
    if (props.images && props.images.length > 0) {
        return props.images.indexOf(props.src || props.modelValue);
    }
    return 0;
});
const srcList = computed(() => {
    if (!props.images) {
        return ["/file/view/" + (props.src || props.modelValue)];
    }
    const arr: string[] = [];
    props.images.forEach((item) => {
        arr.push("/file/view/" + item);
    });
    return arr;
});
</script>

<style scoped lang="scss">
.image-viewer {

}
</style>
