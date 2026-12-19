<script setup lang="ts">
import { ref, onMounted } from "vue";

const props = defineProps<{
    menus: { label: string; icon: string; onClick: () => void }[];
}>();
const menus = ref(props.menus);
const isShow = ref(false);
const refMenu = ref(null);

function show(e: MouseEvent) {
    isShow.value = true;
    let dom: any = refMenu.value;
    if (dom) {
        dom.style.left = e.clientX + "px";
        dom.style.top = e.clientY + "px";
    }
}

onMounted(() => {
    document.addEventListener("click", (e) => {
        isShow.value = false;
    });
});
defineExpose({ show });
</script>

<template>
    <div class="context-menu" ref="refMenu" v-show="isShow">
        <ul>
            <li v-for="(menu, index) in menus" v-bind:key="index">
                <a href="javascript:void(0)" @click="menu.onClick"
                    ><img :src="menu.icon" alt="icon" />{{ menu.label }}</a
                >
            </li>
        </ul>
    </div>
</template>

<style scoped lang="scss">
.context-menu {
    position: fixed;
    background: #fff;
    border: 1px solid #ccc;
    box-shadow: 2px 2px 5px rgba(0, 0, 0, 0.2);
    z-index: 999999;
    padding: 0;
    ul {
        list-style: none;
        margin: 0;
        padding: 0;
        li {
            list-style: none;
            margin: 0;
            padding: 0;

            a {
                padding: 8px 15px;
                cursor: pointer;
                display: inline-block;

                img {
                    width: 20px;
                    margin-right: 5px;
                }

                &:hover {
                    background: #f0f0f0;
                }
            }
        }
    }
}
</style>
