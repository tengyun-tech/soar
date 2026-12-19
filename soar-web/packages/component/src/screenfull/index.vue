<script setup lang="ts">
import screenfull from "screenfull";
import { getCurrentInstance, onMounted, onUnmounted, ref } from "vue";

let isFullscreen = ref(false);
const instance = getCurrentInstance();

const click = () => {
    if (!screenfull.isEnabled) {
        //@ts-ignore
        instance?.proxy.$message({
            message: "您的浏览器无法进入全屏模式",
            type: "warning",
        });
        return false;
    }
    screenfull.toggle();
};

const change = () => {
    isFullscreen.value = (screenfull as any).isFullscreen;
};

const init = () => {
    if (screenfull.isEnabled) {
        screenfull.on("change", change);
    }
};

onUnmounted(() => {
    if (screenfull.isEnabled) {
        screenfull.off("change", change);
    }
});

onMounted(() => {
    init();
});
</script>
<template>
    <a href="javascript:void(0)" @click="click"
        ><i class="fa fa-arrows-alt" />
        <span v-html="isFullscreen ? '取消全屏' : '全屏显示'"></span
    ></a>
</template>

<style scoped lang="scss">
a {
    i {
        margin-right: 3px;
    }
}
</style>
