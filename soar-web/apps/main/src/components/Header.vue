<script setup lang="ts">
import {useAppStore, useNavStore, useUserStore} from "@soar/core/stores";
import {StoreGeneric, storeToRefs} from "pinia";
import {useRouter} from "vue-router";
import {onMounted, provide, reactive, ref,} from "vue";
import { HostLogo as Logo } from "@soar/host-core";
import defAvatar from "@soar/assets/image/man.jpg";
import {Bell, CircleClose, EditPen, FullScreen, IceTea, Plus, Promotion, Search, User,} from "@element-plus/icons-vue";
import screenfull from "screenfull";
import {getTheme, saveTheme, saveUserSetting} from "@soar/core/api/userSetting";
import {getUnreadMsg, readAllMsg, readMsg} from "@soar/core/api/msg";
import toast from "@soar/core/common/toast";
import {setSkin} from "@soar/core/common/setting";
import config from "@soar/config";
import CodeMirror from "@soar/component/CodeMirror.vue";
import {isNavVisible} from "@/router/permission";
import ModifyPwd from "@/views/user/PassModify.vue";
import ScheduleCalendar from "@/views/schedule/ScheduleCalendar.vue";
import dayjs from "dayjs";
import "dayjs/locale/zh-cn";
import QuickSearch from "@/views/search/QuickSearch.vue";
import {convertToPinyinString, getShortPinyin} from "@soar/shared/utils/pinyin";

const appStore = useAppStore();
const userStore = useUserStore();
const navStore = useNavStore();
const {collapse} = storeToRefs(<StoreGeneric>appStore);
const {avatar, userInfo, name, username, token, roles, routers} = storeToRefs(<StoreGeneric>userStore);

dayjs.locale("zh-cn");
const strongLevelLow = !userInfo.value.passwordLevel;

let roleName = "";
if (userInfo.value.admin) {
    roleName = "超级管理员";
} else {
    if (roles.value && roles.value.roleNames) {
        roleName = roles.value.roleNames.join(",");
    }
}

const router = useRouter();

const headerDiv = ref(null);
let isFullscreen = ref(false);
const modifyPwdDlg = ref(null);
const calendarDlg = ref(null);
const searchDlg = ref(null);

defineProps({
    logoSrc: {type: String, default: ""},
    title: {type: String, default: ""},
});

const dialog = reactive({
    title: "",
    skinVisible: false,
    skinNewVisible: false,
});
const apiDoc = config.app.server + "/doc.html";
const report = config.app.ureport;

provide("dialog", dialog);
provide("apiDoc", apiDoc);
provide("report", report);

const collapseChange = function () {
    setCollapse(!collapse.value);
};

const handleCommand = function (command: string) {
    if (command === "logout") {
        toast.confirm("确定退出登录?", "退出登录", {
            confirmButtonText: "确定",
            cancelButtonText: "取消",
            type: "warning",
        })
            .then(() => {
                return userStore.logout().then((flag: unknown) => {
                    if (flag) {
                        router.push("/login");
                    }
                });
            })
            .catch((e: any) => {
                console.error(e);
            });
    } else if (command === "profile") {
        router.push("/user/profile").catch((e) => {
            console.error(e);
        });
    } else if (command === "task") {
        handleShowCalendar();
    } else if (command === "skin") {
        showSkinDialog();
    } else if (command === "modifyPassword") {
        modifyPwdDlg.value && (modifyPwdDlg.value as any).show();
    } else if (command === "fullscreen") {
        fullscreenToggle();
    }
};

const handleShowCalendar = () => {
    (calendarDlg.value as any).show();
};

const handleShowSearch = () => {
    (searchDlg.value as any).show();
};

const fullscreenToggle = () => {
    if (!screenfull.isEnabled) {
        toast.warning("您的浏览器无法进入全屏模式");
        return false;
    }
    screenfull.toggle();
};

const fullscreenChange = () => {
    isFullscreen.value = (screenfull as any).isFullscreen;
};

const init = function () {
    if (screenfull.isEnabled) {
        screenfull.on("change", fullscreenChange);
    }
    initWebSocketClient();
};

const setCollapse = function (collapse: boolean) {
    appStore.setCollapse(collapse);
};
const handleNavClick = (item: any) => {
    navStore.updateTopNavActive(item);
    //todo 显示首页
};
const showSkinDialog = function () {
    dialog.skinVisible = true;
};
const handleSkinChoose = function (evt: any) {
    const e = evt || event;
    const skin = e.currentTarget.dataset["skin"];
    setSkin(skin);
    const els = document.getElementsByClassName("skin-active");
    if (els && els.length > 0) {
        els[0].classList.remove("skin-active");
    }
    e.currentTarget.parentElement.classList.add("skin-active");
};
const saveSkin = function () {
    saveUserSetting({userId: userInfo.value.id, skin: window.skin}).then(
        (ret: any) => {
            if (ret.code == 0) {
                appStore.setAppSkin(window.skin);
                dialog.skinVisible = false;
                toast.success("保存设置成功");
            } else {
                toast.error("保存设置失败");
            }
        }
    );
};
const cssCode = ref("");
const handleSkinNew = function (evt: any) {
    dialog.skinNewVisible = true;

    getTheme().then((theme: any) => {
        if (!theme) {
            cssCode.value = config.themeTemplate;
            //需要保存
            saveTheme(cssCode.value).then(() => {
                console.debug("初始化自定义样式成功");
            });
        } else {
            cssCode.value = theme.data;
        }
    })
    evt.stopPropagation();
    evt.cancelBubble = true;
};
const saveSkinNew = function () {
    saveTheme(cssCode.value).then((ret: any) => {
        if (ret.code == 0) {
            toast.success("保存成功");
            dialog.skinNewVisible = false;
        } else {
            toast.error("保存失败");
        }
    });
};
const menus = ref<any[]>([]);
const menuMap: any = {};

const loadAll = () => {
    menus.value = buildMenus(routers.value);
    menus.value.forEach((value) => {
        menuMap[value.id] = value;
    });
};
const buildMenus = (menu: any) => {
    const arr: any[] = [];
    menu.forEach((value: any) => {
        if (value.path && value.visible && !value.meta.index) {
            value.pinyin = convertToPinyinString(value.name);
            value.pinyin_short = getShortPinyin(value.name);
            arr.push(value);
        }
        if (value.children && value.children.length > 0) {
            arr.push(...buildMenus(value.children));
        }
    });
    return arr;
};

const checkPasswordExpire = () => {
    //判断密码是否快要到期
    let diff = dayjs(userInfo.value.passwordExpireTime).diff(new Date());
    if (diff <= 0) {
        //已经过期
        toast
            .confirm(
                "密码已经过期，请立即修改密码，否则无法访问受限API",
                "系统提示",
                {
                    confirmButtonText: "修改密码",
                    type: "warning",
                    showClose: false,
                    showCancelButton: false,
                    closeOnClickModal: false,
                    closeOnPressEscape: false,
                }
            )
            .then(() => {
                modifyPwdDlg.value &&
                (modifyPwdDlg.value as any).show(
                    true,
                    "密码已经过期，需要立即修改密码，否则受限API无法访问！！！"
                );
            });
        return;
    }
    let days = diff / (1000 * 60 * 60 * 24);
    if (days < 7) {
        toast
            .confirm(
                "密码即将在【" +
                userInfo.value.passwordExpireTime +
                "】过期，请及时修改密码",
                "系统提示",
                {
                    confirmButtonText: "修改密码",
                    cancelButtonText: "取消",
                    type: "warning",
                    closeOnClickModal: false,
                    closeOnPressEscape: false,
                }
            )
            .then(() => {
                modifyPwdDlg.value && (modifyPwdDlg.value as any).show();
            });
    }
};
const newMsgs: any[] = reactive([]);
let socket: any = null;
const initWebSocketClient = () => {
    if (typeof WebSocket === "undefined") {
        toast.warning("您的浏览器不支持socket");
    } else {
        // 实例化socket
        socket = new WebSocket(
            config.app.websocket +
            "/" +
            userInfo.value.id +
            "?token=" +
            token.value
        );
        // 监听socket连接
        socket.onopen = () => {
            console.debug("websocket connected");
        };
        // 监听socket错误信息
        socket.onerror = (event: any) => {
            console.error("websocket error", event);
        };
        // 监听socket消息
        socket.onmessage = (event: any) => {
            if (event.data) {
                let data = JSON.parse(event.data);
                toast.notice(data.msg, "系统消息", 4500);
                if (data.type == "msg") {
                    newMsgs.push(data.data);
                }
            }
        };
    }
};
const loadMsg = () => {
    newMsgs.length = 0;
    getUnreadMsg().then((ret: any) => {
        if (ret.code == 0 && ret.data.rows) {
            for (let i = 0; i < ret.data.rows.length; i++) {
                newMsgs.push(ret.data.rows[i]);
            }
        }
    });
};
const setMsgReaded = (id: any) => {
    readMsg({id: id}).then((ret: any) => {
        if (ret.code == 0) {
            for (let i = 0; i < newMsgs.length; i++) {
                if (id == newMsgs[i].id) {
                    newMsgs.splice(i, 1);
                    break;
                }
            }
        }
    });
};
const setAllMsgReaded = () => {
    readAllMsg().then((ret: any) => {
        if (ret.code == 0) {
            newMsgs.length = 0;
        }
    });
};
const handleMsgClick = () => {
    router.push("/msg/list").catch((e) => {
        console.error(e);
    });
};

onMounted(() => {
    loadAll();
    if (strongLevelLow) {
        modifyPwdDlg.value && (modifyPwdDlg.value as any).show();
        return;
    }
    checkPasswordExpire();
    loadMsg();

    let activeMenu = document.querySelector(".top-menu.active")
    if (!activeMenu) {
        //触发默认菜单
        let item:any = document.querySelector(".top-menu:first-child");
        item && item.click();
    }
});

const themes = config.themes;
const themeSpan = Math.max(24 / (themes.length + 1), 6);
const curSkin = window.skin;

init();
</script>
<template>
    <div class="header" ref="headerDiv">
        <logo :src="logoSrc" :title="title"/>
        <div class="hide-menu" @click="collapseChange">
            <i class="el-icon-s-fold"/>
        </div>
        <div class="header-body">
            <template v-for="(item, index) in routers" v-bind:key="index">
                <a
                    :class="
                        'header-item top-menu ' +
                        (navStore.topNavActive.id == item.id ? 'active' : '')
                    "
                    v-if="isNavVisible(item)"
                    href="javascript:void(0)"
                    @click="handleNavClick(item)"
                >
                    <e-icon v-if="item.meta" :icon-name="item.meta.icon"/>
                    {{ item.meta.title }}
                </a>
            </template>
        </div>
        <div class="header-right">
            <el-popover
                :disabled="newMsgs.length == 0"
                placement="top"
                title="未读消息"
                :width="500"
                trigger="hover"
                popper-class="unread-msg"
            >
                <template #reference>
                    <div>
                        <el-tooltip
                            effect="light"
                            content="我的消息"
                            placement="bottom"
                        >
                            <el-badge
                                :value="newMsgs.length"
                                @click="handleMsgClick"
                                :show-zero="false"
                                class="item"
                            >
                                <el-icon
                                    size="16px"
                                    style="display: flex; align-items: center"
                                >
                                    <Bell/>
                                </el-icon>
                            </el-badge>
                        </el-tooltip>
                    </div>
                </template>
                <a
                    class="sys-msg-readall"
                    href="javascript:void(0)"
                    @click="setAllMsgReaded"
                >全部已读</a
                >
                <table class="sys-msg-list">
                    <tr
                        class="sys-msg-item"
                        v-for="(item, index) in newMsgs"
                        v-bind:key="index"
                    >
                        <td style="width: 100px; vertical-align: top">
                            <span style="color: #1bb2c2">{{
                                    dayjs(item.createdAt).format("MM-DD HH:mm")
                                }}</span>
                        </td>
                        <td>
                            <span v-html="item.content" class="sys-msg-item"/>
                        </td>
                        <td style="width: 20px">
                            <el-icon
                                class="sys-msg-close"
                                @click="setMsgReaded(item.id)"
                            >
                                <CircleClose/>
                            </el-icon>
                        </td>
                    </tr>
                </table>
            </el-popover>
            <div class="quick-query">
                <el-tooltip
                    effect="light"
                    content="快捷检索"
                    placement="bottom"
                >
                    <a
                        style="display: flex; align-items: center"
                        @click="handleShowSearch()"
                    >
                        <el-icon size="16px">
                            <Search/>
                        </el-icon>
                    </a>
                </el-tooltip>
            </div>
            <!--右侧下拉框-->
            <el-dropdown @command="handleCommand">
                <div class="avatar user">
                    <el-avatar
                        :size="32"
                        :src="avatar"
                        alt="用户头像"
                        :key="avatar"
                    >
                        <img
                            :src="defAvatar"
                            alt="失败头像"
                            style="width: 32px; height: 32px"
                        />
                    </el-avatar>
                    <div>
                        <span class="user-name">{{ name }}({{username}})</span>
                    </div>
                </div>
                <template #dropdown>
                    <el-dropdown-menu>
                        <el-dropdown-item command="profile" :icon="User"
                        >{{ roleName || "个人中心" }}
                        </el-dropdown-item>
                        <el-dropdown-item
                            command="modifyPassword"
                            :icon="EditPen"
                            divided
                        >修改密码
                        </el-dropdown-item>
                        <el-dropdown-item
                            command="fullscreen"
                            :icon="FullScreen"
                        ><span
                            v-html="isFullscreen ? '取消全屏' : '全屏显示'"
                        /></el-dropdown-item>
                        <el-dropdown-item command="task" :icon="EditPen" divided
                        >个人待办
                        </el-dropdown-item>
                        <el-dropdown-item command="skin" :icon="IceTea"
                        >皮肤设置
                        </el-dropdown-item>
                        <el-dropdown-item
                            command="logout"
                            :icon="Promotion"
                            divided
                        >退出登录
                        </el-dropdown-item>
                    </el-dropdown-menu>
                </template>
            </el-dropdown>
        </div>
        <ModifyPwd ref="modifyPwdDlg"/>
        <el-dialog
            v-model="dialog.skinVisible"
            title="皮肤设置"
            width="400px"
            align-center
            center
            :modal="false"
            :close-on-click-modal="false"
        >
            <div class="skin-list">
                <el-row>
                    <el-col
                        :span="themeSpan"
                        v-for="(theme, index) in themes"
                        v-bind:key="index"
                    >
                        <div
                            :class="
                                'skin-item ' +
                                (curSkin == theme.name ? 'skin-active' : '')
                            "
                        >
                            <div
                                class="color-block"
                                :style="'background-color:' + theme.color"
                                :data-skin="theme.name"
                                @click="handleSkinChoose"
                            ></div>
                            {{ theme.label }}
                        </div>
                    </el-col>
                    <el-col :span="themeSpan">
                        <div
                            :class="
                                'skin-item skin-new ' +
                                (curSkin == 'custom' ? 'skin-active' : '')
                            "
                        >
                            <div
                                class="color-block"
                                data-skin="custom"
                                @click="handleSkinChoose"
                            >
                                <el-icon size="32px">
                                    <Plus/>
                                </el-icon>
                            </div>
                            自定义
                            <div class="icon-custom-edit">
                                <el-icon size="16px" @click="handleSkinNew">
                                    <EditPen/>
                                </el-icon>
                            </div>
                        </div>
                    </el-col>
                </el-row>
            </div>
            <template #footer>
                <div class="dialog-footer">
                    <el-button @click="dialog.skinVisible = false">
                        临时使用
                    </el-button>
                    <el-button type="primary" @click="saveSkin">
                        永久保存
                    </el-button>
                </div>
            </template>
        </el-dialog>
        <el-dialog
            v-model="dialog.skinNewVisible"
            title="自定义皮肤"
            fullscreen
            align-center
            center
            :destroy-on-close="true"
            :close-on-click-modal="false"
            :show-close="false"
        >
            <div class="css-code-mirror">
                <CodeMirror v-model="cssCode"/>
            </div>
            <template #header>
                <div class="custom-header">
                    <div class="title">自定义样式编辑</div>
                    <div class="btn-area">
                        <el-button @click="dialog.skinNewVisible = false">
                            取消
                        </el-button>
                        <el-button type="primary" @click="saveSkinNew">
                            保存
                        </el-button>
                    </div>
                </div>
            </template>
        </el-dialog>
    </div>

    <ScheduleCalendar ref="calendarDlg"/>
    <QuickSearch ref="searchDlg"/>
</template>
<style lang="scss">
.sys-msg-list {
    max-height: 600px;
    width: 100%;
    overflow: auto;

    .sys-msg-item {
        padding: 5px 15px 5px 5px;
        position: relative;

        &:hover {
            td {
                background-color: #c0f6fd;
            }
        }

        .sys-msg-close {
            color: #d7d7d7;

            &:hover {
                color: black;
            }
        }
    }
}

.el-popover.unread-msg {
    .el-popover__title {
        border-bottom: 1px solid #e6e6e6;
        padding-bottom: 10px;
    }
}
</style>
<style scoped lang="scss">
.sys-msg-readall {
    position: absolute;
    top: 10px;
    right: 10px;
}

.header {
    flex-direction: row;
    display: flex;
    height: var(--el-header-height);

    :deep(.sys-msg) {
        width: 1.5em;
        height: 1.5em;

        svg {
            width: 1.5em;
            height: 1.5em;
        }
    }

    .header-body {
        display: flex;
        width: 100%;
        justify-content: left;
        flex-direction: row;

        .header-item {
            display: flex;
            font-size: 16px;
            align-items: center;
            margin-right: 0;
            padding: 0 10px;
            color: white;

            i {
                margin-right: 5px;
            }

            &:hover {
                background-color: rgba(0, 0, 0, 0.1);
                color: #e3e3e3;
            }

            &.active {
                color: white;
                background-color: var(--header-bkcolor-active);
            }
        }
    }

    .hide-menu {
        color: white;
        float: left;
        cursor: pointer;
        padding-left: 20px;
        padding-right: 20px;
        line-height: var(--el-header-height);
    }

    .header-right {
        float: right;
        height: 100%;
        display: flex;
        justify-content: center;
        align-items: center;

        & > div {
            color: var(--header-fgcolor);
            font-size: 14px;
            text-align: center;
            cursor: pointer;
            margin-right: 10px;
            padding: 0 5px;
            word-break: keep-all;
            white-space: nowrap;

            &:hover {
                color: #f6e4c7;
            }

            img {
                vertical-align: top;
                width: 18px;
                margin-top: 1px;
                margin-right: 3px;
            }

            &:last-child {
                margin-right: 0;
            }
        }

        .quick-query,
        .query-score {
            a {
                color: var(--header-fgcolor);

                &:hover {
                    color: #f6e4c7;
                }
            }
        }

        .user {
            cursor: pointer;
        }

        .avatar {
            display: flex;
            justify-content: center;
            align-items: center;
            color: var(--header-fgcolor);
            margin: auto 16px;
            width: auto;
            outline: none;

            .user-name {
                margin-left: 10px;
                white-space: nowrap;
            }

            .user-role {
                margin-left: 5px;
            }
        }
    }

    .custom-header {
        display: flex;
        flex-direction: row;

        .title {
            color: var(--header-fgcolor);
            text-align: left;
            display: flex;
            align-items: center;
            flex: 1;
        }

        .btn-area {
            text-align: right;
            flex: 1;
        }
    }

    .skin-list {
        text-align: center;

        .skin-item {
            position: relative;

            .color-block {
                height: 60px;
                width: 60px;
                margin: 0 auto;
            }

            &.skin-active {
                & > div {
                    border: 2px solid green;
                }

                color: green;
            }
        }

        .skin-new {
            div {
                line-height: 60px;
                border: 1px gray dashed;
                display: flex;
                align-items: center;
                justify-content: center;
            }
        }
    }

    .css-code-mirror {
        height: calc(100vh - 52px);
        //width: 100%;
        margin: -10px -10px -10px -10px;
        background-color: black;
    }

    .icon-custom-edit {
        position: absolute;
        top: 0;
        right: 0;
        background: #1aaa1a;
        color: white;
        width: 24px;
        height: 24px;
        border-radius: 100%;

        &:hover {
            background: #0f850f;
        }
    }
}
</style>
