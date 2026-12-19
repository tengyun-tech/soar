<script setup lang='ts'>
import EventBus from "@soar/core/event/eventBus";
import EventName from "@soar/core/event/eventName";
import { onMounted, onUnmounted, reactive } from 'vue'
import { Download } from '@element-plus/icons-vue'

const props = defineProps<{ event: string }>();
const progress = reactive({ show: false })
const workList = reactive<{ workId: string, name: string, percentage: number }[]>([])

function reset() {
    progress.show = false
    workList.length = 0
}

function handleProgress(data: any) {
    console.log(data)
    let workId = data.workId || ''
    let name = data.name || ''
    let percentage = parseFloat((data.progress || 100).toFixed(2))

    let item = workList.find(item => item.workId == workId)
    if (item) {
        if (percentage >= 100) {
            workList.splice(workList.indexOf(item), 1)
        } else {
            item.percentage = percentage
        }
    } else {
        if (percentage < 100) {
            workList.unshift({ workId, name, percentage })
        }
    }

    progress.show = workList.length > 0
    if (!progress.show) {
        setTimeout(() => {
            reset()
        }, 2000)
    }
}

onMounted(() => {
    EventBus.on(props.event || EventName.EXPORT_PROGRESS, handleProgress)
})
onUnmounted(() => {
    EventBus.off(props.event || EventName.EXPORT_PROGRESS, handleProgress)
})
</script>

<template>
    <el-popover
        :disabled='!progress.show'
        placement='top'
        title=''
        :width='300'>
        <template #reference>
            <div class='i-download'>
                <el-icon v-if='progress.show' size='20px' class="rotate">
                    <Download />
                </el-icon>
                <el-tooltip
                    v-else
                    effect='light'
                    content='导出完成的文件，可以去消息中下载'
                    placement='bottom'
                >
                    <el-icon size='20px'><Download /></el-icon>
                </el-tooltip>
            </div>
        </template>
        <div v-if='progress.show' class='export-progress'>
            <el-progress
                v-for='workItem in workList'
                :text-inside='true'
                :stroke-width='24'
                :percentage='workItem.percentage'
            >
                <template #default='item'>{{ item.percentage }} %&nbsp;&nbsp;{{ workItem.name }}
                </template>
            </el-progress>
        </div>
    </el-popover>
</template>

<style scoped lang='scss'>
.i-download {
    display: flex;
}

.export-progress {
    z-index: 9999;
    width: 100%;
    display: flex;
    flex-direction: column;

    .el-progress {
        flex: 1;
        margin-top: 5px;
    }

    :deep(.el-progress-bar__innerText) {
        color: #3e3e3e;
    }

    :deep(.el-progress-bar__outer) {
        border-radius: 3px;
    }

    :deep(.el-progress-bar__inner) {
        border-radius: 3px;
        text-align: left;
    }
}

/* 无限顺时针旋转 */
.rotate {
    animation: rotate360 2s linear infinite; /* 2s一圈，可改速度 */
    transform-origin: center; /* 旋转中心 */
    color: #53f345;
}

/* 逆时针旋转只需改方向 */
.rotate-reverse {
    animation: rotate360 2s linear infinite reverse;
}

@keyframes rotate360 {
    from {
        transform: rotate(0deg);
    }
    to {
        transform: rotate(360deg);
    }
}
</style>
