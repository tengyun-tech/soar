import {useUserStore} from "@soar/core/stores";

export default {
    isLogin: ()=>{
        const userStore = useUserStore();
        return !!userStore && userStore.isLogin();
    }
}
