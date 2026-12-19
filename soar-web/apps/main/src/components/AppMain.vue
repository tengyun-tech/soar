<script setup lang="ts">
import { nextTick, ref } from "vue";
import { ElConfigProvider } from "element-plus";
import zhCn from "element-plus/es/locale/lang/zh-cn";

const props = defineProps<{ height: string }>();
const isRouterAlive = ref(true);
const reload = () => {
    isRouterAlive.value = false;
    nextTick(() => {
        isRouterAlive.value = true;
    });
};
defineExpose({ reload });
</script>
<template>
    <el-config-provider :locale="zhCn" :z-index="3000">
        <div class="app-main"  :style="'height: '+props.height">
            <el-scrollbar :native="false" tag="section" class="main-scroll" style="height: 100%" :noresize="false">
                <router-view v-slot="{ Component }" v-if="isRouterAlive">
                    <keep-alive>
                        <div class="app-main-inner" style="padding: 8px">
                            <component :is="Component"></component>
                        </div>
                    </keep-alive>
                </router-view>
            </el-scrollbar>
        </div>
    </el-config-provider>
</template>
<style>
.main-scroll {
    & > .is-horizontal {
        display: none;
    }
}
</style>
<style scoped lang="scss">
.app-main {
    position: relative;
    overflow: hidden;

    /*解决横向滑动条*/
    //会导致无法使用双指滑动滚动条
    //.el-scrollbar {
    //    :deep(.el-scrollbar__wrap) {
    //        overflow-x: hidden;
    //    }
    //}

    .box-card {
        margin: 5px;
        min-height: calc(100vh - 110px);
        display: flex;
    }
}

.fixed-header + .app-main {
    padding-top: 50px;
}

.hasTagsView {
    .app-main {
        .box-card {
            margin: 5px;
            min-height: calc(100vh - 145px);
            display: flex;
        }
    }

    .fixed-header + .app-main {
        padding-top: 84px;
    }
}

</style>
