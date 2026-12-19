<template>
    <el-dialog
        :title="dialog.title"
        v-model="dialog.dialogFormVisible"
        @close="onClose"
        align-center
        center
        destroy-on-close
        width="1000px"
        :close-on-click-modal="false"
    >
        <div class="el-dialog-container">
            <el-row :gutter="8">
                <el-col :span="16">
                    <el-calendar
                        ref="calendar"
                        v-model="dateValue"
                    >
                        <template #header="{ date }">
                            <span>{{ date }}</span>
                            <el-button-group>
                                <el-button size="small" @click="selectDate('prev-month')">上一月</el-button>
                                <el-button size="small" @click="selectDate('today')">今天</el-button>
                                <el-button size="small" @click="selectDate('next-month')">下一月</el-button>
                            </el-button-group>
                        </template>
                        <template #date-cell="{ data }">
                            <div :class="data.isSelected ? 'is-selected' : ''">
                                {{ data.day.split('-').slice(1).join('-') }}
                            </div>
                            <div class="events">
                                <el-badge v-if="hasTask(data.day)">
                                    <el-icon>
                                        <Flag/>
                                    </el-icon>
                                </el-badge>
                            </div>
                        </template>
                    </el-calendar>
                </el-col>
                <el-col :span="8">
                    <div class="task-header">
                        <el-button type="success" size="small" :icon="Check" plain @click="handleFinish">完成
                        </el-button>
                        <el-button type="primary" size="small" :icon="Plus" plain @click="handleAdd">新增</el-button>
                        <el-button type="warning" size="small" :icon="Edit" plain @click="handleEdit">修改</el-button>
                        <el-button type="danger" size="small" :icon="Delete" plain @click="handleDelete">删除
                        </el-button>
                    </div>
                    <div class="task-content" v-if="dateTask.length > 0">
                        <div class="task-item" v-for="(item, index) in dateTask" v-bind:key="index">
              <span class="content">
                <el-checkbox v-model="item.checked"></el-checkbox>
                <span :class="{'finish': item.state === '2'}"> {{ item.title }} </span>
              </span>
                        </div>
                    </div>
                    <div v-else>
                        <el-empty description="暂无待办事项"/>
                    </div>
                </el-col>
            </el-row>
        </div>
    </el-dialog>
    <ScheduleEdit ref="scheduleEdit" @refresh="loadDateTask"></ScheduleEdit>
</template>
<script setup lang="ts">
import {Flag, Check, Edit, Plus, Delete} from '@element-plus/icons-vue';
import {nextTick, reactive, ref, watch} from "vue";
import {deleteTaskInfo, finishTaskInfo, getCalendarTaskInfo} from '@soar/core/api/schedule';
import type {CalendarDateType, CalendarInstance} from 'element-plus';
import dayjs from "dayjs";
import ScheduleEdit from "./ScheduleEdit.vue";
import toast from "@soar/core/common/toast";

const scheduleEdit = ref(null);
const dateValue = ref(new Date());

const dialog = reactive<{
    dialogFormVisible: boolean,
    title: string,
}
>({
    dialogFormVisible: false,
    title: "待办日历",
});

const todoTask = ref<any>({});
const dateTask = ref<any>([]);

const calendar = ref<CalendarInstance>();
const selectDate = (val: CalendarDateType) => {
    if (!calendar.value) return;
    calendar.value.selectDate(val);
}

const hasTask = (val: string) => {
    const taskList = todoTask.value[val] || [];
    return taskList.length > 0
}

watch(() => dateValue.value, (newVal, oldVal) => {
    if (dayjs(oldVal).month() != dayjs(newVal).month()) {
        loadDateTask();
    } else {
        const selectDay = dayjs(newVal).format('YYYY-MM-DD');
        dateTask.value = todoTask.value[selectDay] || [];
    }
}, {
    immediate: true
})

const loadDateTask = () => {
    const yearMonth = dayjs(dateValue.value).format('YYYY-MM');
    const selectDay = dayjs(dateValue.value).format('YYYY-MM-DD');
    dateTask.value.length = 0;
    getCalendarTaskInfo({yearMonth}).then(res => {
        todoTask.value = res.data;
        dateTask.value = todoTask.value[selectDay] || [];
    })
}

const handleFinish = () => {
    const ids = dateTask.value
        .filter((item: { checked: any; }) => item.checked)
        .map((item: { id: any; }) => item.id);
    if (ids.length === 0) {
        toast.warning('请选择要完成的待办');
        return;
    }
    finishTaskInfo(ids).then((res: any) => {
        toast.success(res.msg);
        loadDateTask();
    }).catch((e) => {
        console.error(e);
        if (!e.done) toast.error("请求失败");
    });
}

const handleAdd = () => {
    const startDate = dayjs(dateValue.value).format('YYYY-MM-DD');
    (scheduleEdit.value as any).show("新增待办事项", false, {startDate});
}

const handleEdit = () => {
    const tasks = dateTask.value
        .filter((item: { checked: any; }) => item.checked);
    if (tasks.length === 0) {
        toast.warning('请选择要修改的待办');
        return;
    }
    (scheduleEdit.value as any).show("修改待办事项", true, tasks[0]);
}

const handleDelete = () => {
    const ids = dateTask.value
        .filter((item: { checked: any; }) => item.checked)
        .map((item: { id: any; }) => item.id);
    if (ids.length === 0) {
        toast.warning('请选择要删除的待办');
        return;
    }
    deleteTaskInfo(ids).then((res: any) => {
        toast.success(res.msg);
        loadDateTask()
    }).catch((e) => {
        console.error(e);
        if (!e.done) toast.error("请求失败");
    });
}

function show() {
    loadDateTask();
    dialog.dialogFormVisible = true;
}

function onClose() {
    nextTick(() => {
        todoTask.value = {};
        dateTask.value.length = 0;
    });
}

defineExpose({show});
</script>
<style scoped lang='scss'>
.events {
    .item {
        text-wrap: avoid-orphans;
        overflow: hidden;
        text-overflow: ellipsis;
    }
}

.task-header {
    display: flex;
    justify-content: end;
    padding: 12px 16px;
    border-bottom: 1px solid #ebeef5;
}

.task-item {
    display: flex;
    align-items: center;
    justify-content: space-between;
    border-bottom: 1px solid #ebeef5;

    .content {
        padding: 8px;
        display: flex;
        align-items: center;
    }

    .finish {
        color: #969696;
    }
}
</style>
