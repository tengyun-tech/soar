import {defineStore} from "pinia";
import {getStorageS, setStorageS, StorageKeys} from "@soar/auth/storage";
import {DEFAULT_PROJECT_INFO} from "@soar/config";
import {getProjectInfo} from "@soar/core/api/common";
import {addMenuAccess} from "@soar/core/api/access";
import {setSkin} from "@soar/core/common/setting";
import type {DictStoreMap} from "@soar/shared";

interface IAppStoreState {
    logoSrc: any;
    logoTitle: string;
    desktopView: string;
    browserHeaderTitle: string;
    collapse: boolean;
    projectInfo: {
        version: string;
        name: string;
        copyrightYear: string;
        copyrightCompany: string;
        default: boolean;
        icp: string;
        showIcp: boolean;
        skin: string;
        contactPhone: string;
        contactName: string;
    };
    visitedViews: any[];
    cachedViews: any[];
    device: string;
    dictData: DictStoreMap;
}

const defInfo = DEFAULT_PROJECT_INFO;
export const useAppStore = defineStore("appStore", {
    state: (): IAppStoreState => ({
        logoSrc: getStorageS(StorageKeys.logoSrc),
        logoTitle: getStorageS(StorageKeys.logoTitle) || "",
        desktopView: getStorageS(StorageKeys.desktopView) || "",
        browserHeaderTitle: defInfo.name,
        collapse: "true" == getStorageS(StorageKeys.collapse),
        projectInfo: getStorageS(StorageKeys.projectInfo) || defInfo,
        visitedViews: [],
        cachedViews: [],
        device: "desktop",
        dictData: {}
    }),
    actions: {
        setLogo(src: any, title: string) {
            this.logoSrc = src;
            this.logoTitle = title;
            setStorageS(StorageKeys.logoSrc, src);
            setStorageS(StorageKeys.logoTitle, title);
        },
        setDesktopView(view: string) {
            this.desktopView = view || "";
            setStorageS(StorageKeys.desktopView, this.desktopView);
        },
        setDictData(data: DictStoreMap) {
            this.dictData = Object.assign({}, this.dictData, data);
        },
        setCollapse(collapse: boolean) {
            this.collapse = collapse;
            setStorageS(StorageKeys.collapse, collapse);
        },
        setProjectInfo(projectInfo: any) {
            if (typeof projectInfo == "string") {
                projectInfo = JSON.parse(projectInfo);
                if (!projectInfo) {
                    return;
                }
            }
            this.projectInfo = projectInfo || defInfo;
            setStorageS(StorageKeys.projectInfo, projectInfo);
            if (!window.skin && this.projectInfo.skin) {
                setSkin(this.projectInfo.skin);
            }
        },
        setAppSkin(skin: string) {
            this.projectInfo.skin = skin;
            setStorageS(StorageKeys.projectInfo, this.projectInfo);
            setSkin(skin);
        },
        loadProjectInfo() {
            return getProjectInfo()
                .then((response: any) => {
                    const info = (response && response.data) || defInfo;
                    this.setProjectInfo(info);
                    return this.projectInfo;
                })
                .catch(() => {
                    this.setProjectInfo(defInfo);
                    return this.projectInfo;
                });
        },

        setBrowserHeaderTitle(title: any) {
            this.browserHeaderTitle = title || this.projectInfo.name;
        },

        addVisitedView(view: any) {
            if (this.visitedViews.some((v: any) => v.path === view.path)) {
                return;
            }

            const _view = Object.assign({}, view, {
                title: view.meta.title || "no-name",
            });
            if (view.meta.index) {
                //如果是首页，只能显示一个，需要把之前首页的移除掉
                for (let i = 0; i < this.visitedViews.length; i++) {
                    const item = this.visitedViews[i];
                    if (item.meta.index) {
                        this.visitedViews.splice(i, 1);
                    }
                }
                //在数组头部加入
                this.visitedViews.unshift(_view);
            } else {
                this.visitedViews.push(_view);
            }
        },
        addCachedView(view: any) {
            if (this.cachedViews.includes(view.name)) {
                return;
            }
            if (view.meta.cache) {
                this.cachedViews.push(view.name);
            }
        },
        addView(view: any) {
            if (view.meta && view.meta.menuId) {
                //记录访问记录
                addMenuAccess(view.meta.menuId);
            }
            this.addVisitedView(view);
            this.addCachedView(view);
        },
        updateVisitedView(view: any) {
            for (let v of this.visitedViews) {
                if (v.path === view.path) {
                    v = Object.assign(v, view);
                    break;
                }
            }
        },
        delCachedView(view: any) {
            return new Promise((resolve) => {
                for (const i of this.cachedViews) {
                    if (i === view.name) {
                        const index = this.cachedViews.indexOf(i);
                        this.cachedViews.splice(index, 1);
                        break;
                    }
                }
                resolve([...this.cachedViews]);
            });
        },

        delView(view: any) {
            return new Promise((resolve) => {
                this.delVisitedView(view);
                this.delCachedView(view);
                resolve({
                    visitedViews: [...this.visitedViews],
                    cachedViews: [...this.cachedViews],
                });
            });
        },
        delVisitedView(view: any) {
            return new Promise((resolve) => {
                for (const [i, v] of this.visitedViews.entries()) {
                    if (v.path === view.path) {
                        this.visitedViews.splice(i, 1);
                        break;
                    }
                }
                resolve([...this.visitedViews]);
            });
        },

        delOthersViews(view: any) {
            return new Promise((resolve) => {
                this.delOthersVisitedViews(view);
                this.delOthersCachedViews(view);
                resolve({
                    visitedViews: [...this.visitedViews],
                    cachedViews: [...this.cachedViews],
                });
            });
        },
        delOthersVisitedViews(view: any) {
            return new Promise((resolve) => {
                this.visitedViews = this.visitedViews.filter((v: any) => {
                    return v.meta.affix || v.path === view.path;
                });
                resolve([...this.visitedViews]);
            });
        },
        delOthersCachedViews(view: any) {
            return new Promise((resolve) => {
                for (const i of this.cachedViews) {
                    if (i === view.name) {
                        const index = this.cachedViews.indexOf(i);
                        this.cachedViews = this.cachedViews.slice(
                            index,
                            index + 1
                        );
                        break;
                    }
                }
                resolve([...this.cachedViews]);
            });
        },
        delAllViews() {
            return new Promise((resolve) => {
                this.delAllVisitedViews();
                this.delAllCachedViews();
                resolve({
                    visitedViews: [...this.visitedViews],
                    cachedViews: [...this.cachedViews],
                });
            });
        },
        delAllVisitedViews() {
            return new Promise((resolve) => {
                // keep affix tags
                this.visitedViews = this.visitedViews.filter(
                    (tag: any) => tag.meta.affix
                );
                resolve([...this.visitedViews]);
            });
        },
        delAllCachedViews() {
            return new Promise((resolve) => {
                this.cachedViews = [];
                resolve([...this.cachedViews]);
            });
        },
        toggleDevice(device: any) {
            this.device = device;
        },
        clear() {
            this.visitedViews.length = 0;
        },
    },
});
