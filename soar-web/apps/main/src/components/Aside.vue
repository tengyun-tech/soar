<script setup lang="ts">
import {computed, onBeforeUnmount, onMounted, ref, watch} from "vue";
import {useNavStore, useUserStore} from "@soar/core/stores";
import {StoreGeneric, storeToRefs} from "pinia";
import {useRoute, useRouter} from "vue-router";
import {isUrl, resolve} from "@soar/shared/utils/path";
import {Connection, DeleteFilled, Share, Star} from "@element-plus/icons-vue";
import {favMenu, oftenMenu, unfavorite} from "@soar/core/api/menu";
import toast from "@soar/core/common/toast";
import EventBus from "@soar/core/event/eventBus";
import EventName from "@soar/core/event/eventName";
import AsideMenuItem from "./AsideMenuItem.vue";

const userStore = useUserStore();
const navStore = useNavStore();
const router = useRouter();
const route = useRoute();

defineProps({
    isCollapse: {type: Boolean, default: false}
});

const emit = defineEmits(["select"]);

let {routers} = storeToRefs(<StoreGeneric>userStore);
const oftenMenus = ref<any[]>([]);
const favMenus = ref<any[]>([]);

onMounted(() => {
    loadFavMenus();
    loadOftenMenus();
    EventBus.on(EventName.FAVORITE_SUCCESS, (_param: unknown) => {
        loadFavMenus();
    });
});
onBeforeUnmount(() => {
    EventBus.off(EventName.FAVORITE_SUCCESS);
});
const loadFavMenus = function () {
    favMenu().then(ret => {
        favMenus.value = ret.data;
    });
};

const loadOftenMenus = function () {
    oftenMenu(10).then(ret => {
        oftenMenus.value = ret.data;
    });
};

const initTags = function () {
    const affixTags = filterAffixTags(routers);
    for (const tag of affixTags) {
        if (tag.name) {
            addTab(tag);
        }
    }
};

const filterAffixTags = function (routes: any, basePath = "/") {
    let tags: any = [];
    routes.forEach((route: any) => {
        if (route.meta && route.meta.affix) {
            const tagPath = resolve(basePath, route.path);
            tags.push({
                fullPath: tagPath,
                path: tagPath,
                name: route.name,
                meta: {...route.meta}
            });
        }
        if (route.children) {
            const tempTags = filterAffixTags(route.children, route.path);
            if (tempTags.length >= 1) {
                tags = [...tags, ...tempTags];
            }
        }
    });
    return tags;
};

const handleMenuClick = function (pItem: any, item: any) {
    window.event?.preventDefault();
    if (item.target == "_blank") {
        if (isUrl(item.component)) {
            //当成普通url地址处理
            window.open(item.component);
        } else {
            let path = item.path;
            if (!path.startsWith('/')) {
                path = "/" + path;
            }
            window.open(`/#/${path}`);
        }
    } else {
        navStore.navTo(router, item)
    }
};

const hasChild = function (children = []) {
    if (children) {
        let child = children.filter((item: any) => (item.visible == true));
        return child.length > 0;
    }
    return false;
};
/**
 * 返回是否是一个或者0个子菜单需要显示
 * @param children
 */
const hasOneShowingChild = function (children = []) {
    const showingChildren = childrenFilter(children);
    return showingChildren.length === 1 || showingChildren.length === 0;
};

const hasShowingChild = function (children = []) {
    const showingChildren = childrenFilter(children);
    return showingChildren.length > 0;
};

const resolvePath = function (basePath: string, routePath: string) {
    return resolve(basePath, routePath);
};

const childrenFilter = function (children = []): any[] {
    return children.filter((item: any) => (typeof (item.visible) == "undefined" || !!item.visible));
};

const addTab = function (tab: any) {
    navStore.addTab(tab);
};

const select = function () {
    emit("select");
};

const isVisible = function (item: any) {
    return typeof (item.visible) == "undefined" || item.visible == null
        || item.visible == true;

};
const isNavVisible = function (item: any) {
    if (!!item.id && (typeof (item.visible) == "undefined" || item.visible == null
        || item.visible == true)) {
        return true;
    }
    return false;
};
const handleFavRemove = function (evt: any, item: any) {
    unfavorite(item.id, item.name).then((ret: any) => {
        if (ret.code == 0) {
            toast.success(ret.msg || "取消收藏成功");
            loadFavMenus();
        }
    });
    evt.stopPropagation();
    evt.preventDefault();

};
const activeName = ref("first");
const {topNavActive} = storeToRefs(<StoreGeneric>navStore);
watch(topNavActive, (val, preVal) => {
    activeName.value = "first";
});

const businessMenus = computed(() => {
    const activeTopMenu = routers.value.find((item: any) => item.id === topNavActive.value?.id);
    if (!activeTopMenu || !isNavVisible(activeTopMenu)) {
        return [];
    }
    return childrenFilter(activeTopMenu.children || []);
});
</script>
<template>
    <el-container class="aside-wrapper" direction="vertical">
        <el-scrollbar :native="false" tag="section" height="calc(100vh - var(--header-height))" class="menu-scroll"
                      :noresize="false">
            <el-tabs v-model="activeName" class="menu-tabs" type="card" stretch>
                <el-tab-pane label="业务" name="first">
                    <template #label>
                        <span class="custom-tabs-label">
                          <el-icon><Connection/></el-icon>
                          <span v-if="!isCollapse">业务</span>
                        </span>
                    </template>
                    <el-menu :default-active="route.path"
                             :collapse-transition="true"
                             @select="select"
                             unique-opened :collapse="isCollapse">
                        <AsideMenuItem
                            v-for="item in businessMenus"
                            :key="item.path || item.id"
                            :menu="item"
                            :is-collapse="isCollapse"
                            @menu-click="handleMenuClick"
                        />
                    </el-menu>
                </el-tab-pane>
                <el-tab-pane label="常用" name="second">
                    <template #label>
                        <span class="custom-tabs-label">
                          <el-icon><Share/></el-icon>
                          <span v-if="!isCollapse">常用</span>
                        </span>
                    </template>
                    <el-menu :default-active="route.path"
                             :collapse-transition="true"
                             @select="select"
                             unique-opened :collapse="isCollapse">
                        <template v-for="item in oftenMenus">
                            <el-menu-item v-if="isVisible(item)" :index="item.path" :key="item.path"
                                          @click="handleMenuClick(null, item)">
                                <e-icon v-if="item.meta"
                                        :icon-name="(!item.meta.icon || item.meta.icon=='#')?'fa fa-share-alt':item.meta.icon"/>
                                <template v-if="item.meta" #title>
                                    <span>{{ item.meta.title }}</span>
                                </template>
                            </el-menu-item>
                        </template>
                    </el-menu>
                </el-tab-pane>
                <el-tab-pane label="收藏" name="third">
                    <template #label>
                        <span class="custom-tabs-label">
                          <el-icon><Star/></el-icon>
                          <span v-if="!isCollapse">收藏</span>
                        </span>
                    </template>
                    <el-menu :default-active="route.path"
                             :collapse-transition="true"
                             @select="select"
                             unique-opened :collapse="isCollapse">
                        <template v-for="item in favMenus">
                            <el-menu-item v-if="isVisible(item)" :index="item.path" :key="item.path"
                                          @click="handleMenuClick(null, item)">
                                <e-icon v-if="item.meta"
                                        :icon-name="(!item.meta.icon || item.meta.icon=='#')?'fa fa-star':item.meta.icon"/>
                                <template v-if="item.meta" #title>
                                    <span>{{ item.meta.title }}</span>
                                    <el-icon class="fav-remove" size="12px" title="取消收藏"
                                             @click="(evt:any)=>handleFavRemove(evt, item)">
                                        <DeleteFilled/>
                                    </el-icon>
                                </template>
                            </el-menu-item>
                        </template>
                    </el-menu>
                </el-tab-pane>
            </el-tabs>
        </el-scrollbar>
    </el-container>
</template>

<style scoped lang="scss">
.aside-wrapper {
    height: 100%;
    overflow: hidden;
    background: var(--el-menu-bg-color);

    &:after {
        content: "";
        display: table;
        clear: both;
    }

    .el-header {
        color: #ffffff;
        line-height: 50px;
        text-align: center;
        height: 50px;
        padding: 0;
        margin: 0;
        width: auto;
    }

    .menu-tabs {
        .custom-tabs-label {
            display: flex;
            flex-direction: row;
            align-items: center;

            .el-icon {
                margin-right: 2px;
            }
        }

        :deep(.el-tabs__nav) {
            border: 0;
        }

        :deep(.el-tabs__header) {
            border: 0;
        }

        :deep(.el-tabs__item) {
            padding: 0 !important;
            border-left: 0;
            border-bottom: 1px solid var(--el-menu-header-border-color);
            border-left-color: var(--el-menu-text-color);
            font-weight: normal;
            color: var(--el-menu-text-color);

            &.is-active {
                background: var(--el-menu-header-bgcolor-active);
                color: var(--el-menu-header-fgcolor-active);
                border-bottom-color: var(--el-menu-header-border-color) !important;
            }
        }
    }

    .fav-remove {
        position: absolute;
        right: 0;

        &:hover {
            color: var(--header-bkcolor-primary);
        }
    }
}

</style>
