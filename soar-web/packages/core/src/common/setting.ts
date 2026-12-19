import {setStorageL} from "@soar/auth/storage";

/**
 * 设置皮肤
 * @param skin
 */
export function setSkin(skin: string) {
    if (!skin) {
        return;
    }
    window.skin = skin;
    setStorageL("skin", window.skin);
    document.documentElement.setAttribute("data-theme", skin);
    console.log("设置皮肤：" + window.skin);
    // toast.success('当前皮肤：' + window.skin)
}
