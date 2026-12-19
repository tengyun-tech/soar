import type {DirectiveBinding} from "vue";
import {useUserStore} from "@soar/core/stores/index";

const check_permission = (val: string) => {
    const userStore = useUserStore();
    return userStore.hasPermission(val);
}
const permissionDirective = {
    mounted(el: HTMLElement, binding: DirectiveBinding) {
        if (!check_permission(binding.value)) {
            try {
                if (el.classList.contains("el-tab-pane")) {
                    el.style.display = "none";
                    const arr = el.id.split("-");
                    const tabId = "tab-" + arr[1];
                    const tabEl: any = document.querySelector("#" + tabId);
                    if (tabEl) {
                        tabEl.style.display = "none";
                    }
                } else {
                    el.remove();
                }
            } catch (e) {
                el.style.display = "none";
            }
        }
    },
};
export default permissionDirective;
