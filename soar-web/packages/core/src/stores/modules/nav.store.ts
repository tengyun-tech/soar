import {defineStore} from "pinia";
import {getStorageS, setStorageS} from "@soar/auth/storage";

interface INavStoreState {
    topNavActive: any,
    menuActiveName: string,
    mainTabs: any[],
    mainTabsActiveName: string,
}

export const useNavStore = defineStore("navStore", {
    state: (): INavStoreState => {
        //从store中初始化
        const topNavActive = getStorageS("NAV_topNavActive") || {};
        const menuActiveName = getStorageS("NAV_menuActiveName") || "";
        const mainTabs = getStorageS("NAV_mainTabs") || [];
        const mainTabsActiveName = getStorageS("NAV_mainTabsActiveName") || "";

        return {
            //顶部导航选中菜单
            topNavActive: topNavActive,
            //侧边栏选中的菜单
            menuActiveName: menuActiveName,
            //标签页数据
            mainTabs: mainTabs || [],
            //选中的标签页
            mainTabsActiveName: mainTabsActiveName,
        };
    },
    getters: {},
    actions: {
        updateTopNavActive(menu: any) {
            this.topNavActive = menu;
            setStorageS("NAV_topNavActive", menu);
        },
        updateMenuActiveName(name: string) {
            this.menuActiveName = name;
            setStorageS("NAV_menuActiveName", name);
        },
        updateMainTabs(tabs: any[]) {
            this.mainTabs = tabs;
            setStorageS("NAV_mainTabs", tabs);
        },
        updateMainTabsActiveName(name: string) {
            this.mainTabsActiveName = name;
            setStorageS("NAV_mainTabsActiveName", name);
        },
        navTo(router: any, item: any) {
            if (!item) return false;
            if (item.target == "_blank") {
                //外部打开
                window.open(item.component);
                return true;
            }
            router.push(item.path);
            return true;
        },
        addTab(tab: any) {
            const tabs = this.mainTabs;
            const _tab = tabs.filter((item) => item.name == tab.name)[0];
            if (!_tab) {
                tabs.push(tab);
                this.updateMainTabs(tabs);
            }
            this.updateMenuActiveName(tab.name);
            this.updateMainTabsActiveName(tab.name);
        },
        removeTab(name: string) {
            let tabs = this.mainTabs;
            for (let i = 0; i < tabs.length; i++) {
                if (tabs[i].name == name) {
                    tabs.splice(i, 1);
                    //选中下一个
                    if (i >= tabs.length) {
                        i = i - 1;
                    }
                    if (i >= 0 && i < tabs.length) {
                        const item = tabs[i];
                        this.updateMenuActiveName(item.name);
                        this.updateMainTabsActiveName(item.name);
                    }
                    break;
                }
            }
            this.updateMainTabs(tabs);
        },
        clear() {
            this.updateMainTabs([]);
            this.updateMainTabsActiveName("");
        }
    }
});
