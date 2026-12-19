import type {DirectiveBinding} from "vue";
import { useUserStore } from "@soar/core/stores/index";

const check_owner=function(value: any) {
    const userStore = useUserStore();
    return value == userStore.userId;

}

const ownerDirective = {
    mounted(el:HTMLElement, binding: DirectiveBinding) {
        if (!check_owner(binding.value)) {
            try{
                el.remove();
            }catch (e) {
                el.style.display = 'none';
            }
        }
    }
}

export default ownerDirective
