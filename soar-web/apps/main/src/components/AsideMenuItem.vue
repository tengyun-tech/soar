<script setup lang="ts">
import {computed} from "vue";

defineOptions({
    name: "AsideMenuItem"
});

const props = defineProps({
    menu: {type: Object, required: true},
    parentMenu: {type: Object, default: null},
    isCollapse: {type: Boolean, default: false}
});

const emit = defineEmits(["menu-click"]);

const isVisible = function (item: any) {
    return typeof item?.visible === "undefined" || item?.visible == null || item.visible === true;
};

const childrenFilter = function (children = [] as any[]): any[] {
    return children.filter((item: any) => isVisible(item));
};

const visibleChildren = computed(() => childrenFilter(props.menu?.children || []));
const hasVisibleChildren = computed(() => visibleChildren.value.length > 0);
const shouldFlattenChildren = computed(() => !isVisible(props.menu) && visibleChildren.value.length <= 1);

const getMenuIcon = function (item: any, fallback = "fa fa-wpforms") {
    if (!item?.meta?.icon || item.meta.icon === "#") {
        return fallback;
    }
    return item.meta.icon;
};

const handleClick = function (item: any) {
    emit("menu-click", props.parentMenu || props.menu, item);
};
</script>

<template>
    <template v-if="shouldFlattenChildren">
        <AsideMenuItem
            v-for="child in visibleChildren"
            :key="child.path || child.id"
            :menu="child"
            :parent-menu="parentMenu || menu"
            :is-collapse="isCollapse"
            @menu-click="(...args:any[]) => emit('menu-click', ...args)"
        />
    </template>
    <el-sub-menu v-else-if="hasVisibleChildren" :index="menu.path || String(menu.id)">
        <template #title>
            <e-icon v-if="menu.meta" :icon-name="getMenuIcon(menu)"/>
            <span v-if="menu.meta && !isCollapse">{{ menu.meta.title }}</span>
        </template>
        <AsideMenuItem
            v-for="child in visibleChildren"
            :key="child.path || child.id"
            :menu="child"
            :parent-menu="menu"
            :is-collapse="isCollapse"
            @menu-click="(...args:any[]) => emit('menu-click', ...args)"
        />
    </el-sub-menu>
    <el-menu-item
        v-else-if="isVisible(menu)"
        :index="menu.path"
        @click="handleClick(menu)"
    >
        <e-icon v-if="menu.meta" :icon-name="getMenuIcon(menu)"/>
        <template v-if="menu.meta" #title>
            <span>{{ menu.meta.title }}</span>
        </template>
    </el-menu-item>
</template>
