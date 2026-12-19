<script setup lang="ts">
import {nextTick, onBeforeUnmount, onMounted, onUpdated, ref} from "vue";

defineOptions({
    inheritAttrs: false,
});

const toolbarRef = ref<HTMLElement | { $el?: HTMLElement } | null>(null);
const visible = ref(false);
let observer: MutationObserver | null = null;
let pending = false;

function getToolbarElement() {
    const el = toolbarRef.value;
    if (el instanceof HTMLElement) return el;
    return el?.$el instanceof HTMLElement ? el.$el : null;
}

function hasContent(el: HTMLElement) {
    return el.children.length > 0;
}

function updateVisible() {
    const el = getToolbarElement();
    visible.value = !!el && hasContent(el);
}

function scheduleUpdate() {
    if (pending) return;
    pending = true;
    nextTick(() => {
        pending = false;
        updateVisible();
    });
}

onMounted(() => {
    scheduleUpdate();
    const el = getToolbarElement();
    if (el) {
        observer = new MutationObserver(scheduleUpdate);
        observer.observe(el, {
            childList: true,
            subtree: true,
            attributes: true,
            attributeFilter: ["style", "class"],
        });
    }
});

onUpdated(scheduleUpdate);

onBeforeUnmount(() => {
    observer?.disconnect();
    observer = null;
});
</script>

<template>
    <el-row ref="toolbarRef" v-show="visible" class="toolbar" v-bind="$attrs">
        <slot/>
    </el-row>
</template>
