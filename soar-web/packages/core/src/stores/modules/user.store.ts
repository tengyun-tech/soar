import {defineStore} from "pinia";
import {clearStore, getStorageS, setStorageS, StorageKeys} from "@soar/auth/storage";
import {getLoginUserInfo, login as apiLogin, logout as apiLogout} from "@soar/core/api/login";
import {setSkin} from "../../common/setting";

interface UserStoreInterface {
    addRoutes: any[];
    permission: any[];
    userInfo: any;
    name: string;
    userId: string;
    username: string;
    avatar: string;
    token: string;
    roles: any;
    business: any;
    sex: string;
}

const match = function (permission: string, needPerm: string): boolean {
    if (permission == "*:*:*") {
        //超级管理员
        return true;
    }
    permission = permission.replace("*", ".*");
    return new RegExp("^" + permission + "$").test(needPerm);
};
export const useUserStore = defineStore("userStore", {
    state: (): UserStoreInterface => ({
        addRoutes: getStorageS(StorageKeys.addRoutes) || [],
        permission: getStorageS(StorageKeys.permission) || [],
        userInfo: getStorageS(StorageKeys.userInfo) || {},
        avatar: getStorageS(StorageKeys.avatar) || "",
        name: getStorageS(StorageKeys.name) || "游客",
        userId: getStorageS(StorageKeys.userId) || "",
        username: getStorageS(StorageKeys.username) || "",
        token: getStorageS(StorageKeys.token) || "",
        roles: {},
        business: getStorageS(StorageKeys.business) || {},
        sex: getStorageS(StorageKeys.sex) || "",
    }),
    getters: {
        routers: (state) => {
            return state.addRoutes;
        },
        menus: (): any => {
            return []
        }
    },
    actions: {
        setRouters(routers: any) {
            this.addRoutes = routers;
            setStorageS(StorageKeys.addRoutes, routers);
        },
        isLogin() {
            return !!this.token;

        },
        setToken(token: any) {
            this.token = token;
            setStorageS(StorageKeys.token, token);
        },
        setPermission(permission: any) {
            this.permission = permission;
            setStorageS(StorageKeys.permission, permission);
        },
        hasPermission(value: any) {
            if (!value) {
                return true;
            }
            let isExist = false;
            const userStore = useUserStore();
            const permission = this.permission;
            // 权限列表
            for (let i = 0; i < permission.length; i++) {
                if (match(permission[i], value)) {
                    isExist = true;
                    break;
                }
            }
            return isExist;
        },
        setUserInfo(userInfo: any) {
            this.userInfo = Object.assign(this.userInfo, userInfo);
            setStorageS(StorageKeys.userInfo, this.userInfo);
            if (userInfo) {
                this.setUserId(String(userInfo.id || ""));
                this.setUsername(userInfo.userName || "");
                this.setName(userInfo.name || "");
                this.setAvatar(userInfo.avatar);
            } else {
                this.setUserId("");
                this.setUsername("");
                this.setName("");
                this.setAvatar("");
            }
        },
        setRoles(roles: any) {
            this.roles = roles;
            setStorageS(StorageKeys.roles, this.roles);
        },
        setUserId(userId: string) {
            this.userId = userId;
            setStorageS(StorageKeys.userId, this.userId);
        },
        setUsername(username: string) {
            this.username = username;
            setStorageS(StorageKeys.username, this.username);
        },
        setName(name: string) {
            this.name = name;
            setStorageS(StorageKeys.name, name);
        },
        setAvatar(avatar: string) {
            this.avatar = avatar;
            setStorageS(StorageKeys.avatar, avatar);
        },
        setBusiness(business: any) {
            this.business = business;
            setStorageS(StorageKeys.business, business);
        },
        // 获取用户信息
        loadUserInfo() {
            return getLoginUserInfo(this.username).then((response: any) => {
                if (response && response.code == "0" && response.data) {
                    this.setRouters(response.data.menu);
                    this.setPermission(response.data.permission);
                    this.setRoles(response.data.roles);
                    this.setUserInfo(response.data.user);
                    if (response.data.setting && response.data.setting.skin) {
                        setSkin(response.data.setting.skin);
                    }
                    return !(!response.data.menu || response.data.menu.length == 0);
                }
                return false;
            });
        },
        // 登录
        login(userInfo: {
            userName: string, password: string,
            userType: string, code: string, key: string, rememberMe: boolean
        }) {
            return apiLogin(
                userInfo.userType,
                userInfo.userName,
                userInfo.password,
                userInfo.key,
                userInfo.code,
                userInfo.rememberMe
            ).then((res: any) => {
                if (res.code == 0) {
                    this.setToken(res.data.token);
                    this.setUserInfo(res.data.user);
                    return this.loadUserInfo().then((flag: boolean) => {
                        return flag ? res : {code: 1, msg: "加载用户信息失败"};
                    });
                }
                return res;
            });
        },
        // 前端 登出
        fedLogout(): Promise<boolean> {
            return new Promise<boolean>((resolve) => {
                this.setToken("");
                this.setUserInfo(null);
                this.setPermission([]);
                this.setRouters([]);
                this.setBusiness({});
                clearStore();
                resolve(true);
            });
        },
        // 退出系统
        logout(): Promise<boolean> {
            if (!this.token) {
                return this.fedLogout();
            }
            return apiLogout().then(() => {
                return this.fedLogout();
            });
        },
    },
});
