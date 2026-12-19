<script setup lang="ts">
import {onMounted, onUnmounted, reactive} from "vue";
import EventBus from "@soar/core/event/eventBus";
import EventName from "@soar/core/event/eventName";

const props = defineProps<{ event: string }>();
const progress = reactive({name: "", show: false, desp: "", percentage: 0});

function reset() {
    progress.show = false;
    progress.name = "";
    progress.desp = "";
    progress.percentage = 0;
}

/**
 * 更新进度
 * @param data { name: string; desp: string; total: number | string; current: number | string; }
 */
function handleProgress(data: any) {
    progress.name = data.name || "";
    progress.desp = data.desp || "";
    let total = Number(data.total || 0);
    let current = Number(data.current || 0);
    progress.percentage = total > 0 ? Math.round((current * 100) / total) : 0;

    progress.show = !!progress.percentage;
    if (progress.percentage >= 100) {
        setTimeout(() => {
            if (progress.percentage >= 100) {
                reset();
            }
        }, 2000);
    }
}

onMounted(() => {
    EventBus.on(props.event || EventName.WORK_PROGRESS, handleProgress);
});

onUnmounted(() => {
    EventBus.off(props.event || EventName.WORK_PROGRESS, handleProgress);
});
</script>

<template>
    <div v-if="progress.show" class="work-progress">
        <el-progress
            :text-inside="true"
            :stroke-width="24"
            :percentage="progress.percentage"
        >
            <template #default="item">{{
                    progress.name
                }}&nbsp;&nbsp;{{ progress.desp }}&nbsp;&nbsp;进度：{{ item.percentage }} %
            </template>
        </el-progress>
    </div>
</template>

<style scoped lang="scss">
.work-progress {
    position: absolute;
    bottom: 0;
    left: 0;
    z-index: 9999;
    width: 100%;
    display: flex;

    .el-progress {
        flex: 1;
    }

    :deep(.el-progress-bar__innerText) {
        color: #000000;
    }
}
</style>
