<template>
    <el-dialog
        v-model="dialog.dialogFormVisible"
        :title="dialog.title"
        :show-close="false"
        class="quick-search"
        destroy-on-close
        width="480px"
        top="180px"
        :close-on-click-modal="false"
    >
        <el-autocomplete
            v-model="state"
            ref="quickSearchRef"
            :fetch-suggestions="querySearch"
            placeholder="请输入关键字.."
            @select="handleChoose"
        >
            <template #suffix>
                <el-icon class="el-input__icon">
                    <Search />
                </el-icon>
            </template>
            <template #default="{ item }">
                <div class="value">
                    <el-tag :type="item.component=='Layout'?'info':'success'">
                        {{ item.component == "Layout" ? "目录" : "菜单" }}
                    </el-tag>
                    {{ item.meta.title }}
                </div>
            </template>
        </el-autocomplete>
    </el-dialog>
</template>
<script lang="ts" setup>
import { ref, reactive } from "vue";
import {StoreGeneric, storeToRefs} from "pinia";
import { useUserStore, useNavStore } from "@soar/core/stores";
import { useRouter } from "vue-router";
import { Search } from "@element-plus/icons-vue";
import {convertToPinyinString,getShortPinyin} from "@soar/shared/utils/pinyin";

const navStore = useNavStore();
const userStore = useUserStore();
const router = useRouter();
const { routers } = storeToRefs(<StoreGeneric>userStore);

const state = ref("");
const quickSearchRef = ref();
const menus = ref<any[]>([]);
const menuMap: any = {};
const querySearch = (queryString: string, cb: (arg0: any[]) => void) => {
    const results = queryString
        ? menus.value.filter(createFilter(queryString,
            convertToPinyinString(queryString),
            getShortPinyin(queryString)))
        : menus.value;
    cb(results);
};
const createFilter = (queryString: string, pinyin: string, pinyin_short: string) => {
    return (restaurant: { meta: { title: string; }; pinyin: string | string[]; pinyin_short: string | string[]; }) => {
        return (
            restaurant.meta.title
                .toLowerCase()
                .indexOf(queryString.toLowerCase()) > -1 ||
            restaurant.pinyin.indexOf(pinyin) > -1 ||
            restaurant.pinyin_short.indexOf(pinyin_short) > -1
        );
    };
};

const parentMenu = (menu: any) => {
    if (!menu.parentId) {
        return null;
    }
    return menuMap[menu.parentId];
};

const handleNavClick = (item: { path: any; }) => {
    navStore.updateTopNavActive(item);
    //todo 显示首页
};
const handleChoose = (item: any) => {
    dialog.dialogFormVisible = false;
    state.value = "";
    if (!item.parentId) {
        //一级导航
        handleNavClick(item);
        return;
    }
    //非一级菜单，需要找到顶级菜单，并切换
    let parent = parentMenu(item);
    while (parent.parentId) {
        parent = parentMenu(parent);
    }
    if (parent) {
        handleNavClick(parent);
        if (item.component == "Layout" || item.component == "Single") {
            return;
        }
    }
    navStore.navTo(router, item);
};

const buildMenus = (menu: any) => {
    const arr: any[] = [];
    for (const value of menu) {
        if (value.path && value.visible && !value.meta.index) {
            value.pinyin = convertToPinyinString(value.meta.title);
            value.pinyin_short = getShortPinyin(value.meta.title);
            arr.push(value);
        }
        if (value.children && value.children.length > 0) {
            arr.push(...buildMenus(value.children));
        }
    }
    return arr;
};

const loadAll = () => {
    menus.value = buildMenus(routers.value);
    menus.value.forEach((value) => {
        menuMap[value.id] = value;
    });
};

const dialog = reactive<{
    dialogFormVisible: boolean;
    title: string;
}>({
    dialogFormVisible: false,
    title: "快捷检索"
});

function show() {
    loadAll();
    dialog.dialogFormVisible = true;
    setTimeout(() => {
        quickSearchRef.value.focus();
    }, 200);
}

defineExpose({ show });
</script>
