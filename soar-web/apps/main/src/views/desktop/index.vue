<script setup lang="ts">
import {computed, defineAsyncComponent} from "vue";
import {StoreGeneric, storeToRefs} from "pinia";
import {useAppStore} from "@soar/core/stores";
import {loadRemoteView} from "@soar/shared/utils/loadRemote";
import DesktopDefault from "./DesktopDefault.vue";

const appStore = useAppStore();
const {desktopView} = storeToRefs(<StoreGeneric>appStore);

const desktopComponent = computed(() => {
    if (!desktopView.value) {
        return DesktopDefault;
    }
    return defineAsyncComponent({
        loader: async () => {
            try {
                return await loadRemoteView(desktopView.value);
            } catch (error) {
                console.error(`加载首页视图 ${desktopView.value} 失败，回退默认首页:`, error);
                return DesktopDefault;
            }
        },
    });
});
</script>

<template>
    <component :is="desktopComponent"/>
</template>
