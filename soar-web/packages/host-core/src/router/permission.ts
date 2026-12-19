import NProgress from "nprogress";
import "nprogress/nprogress.css";
import { match } from "path-to-regexp";
import type { Router } from "vue-router";

import { clearStore } from "@soar/auth/storage";
import toast from "@soar/core/common/toast";
import { useAppStore, useNavStore, useUserStore } from "@soar/core/stores";

NProgress.configure({ showSpinner: false });

let isMenuLoaded = false;
let menuLoadPromise: Promise<boolean> | null = null;
let menuLoadFailed = false;
const whiteList = ["/login", "/logon", "/forgot"];

export function isInWhiteList(url: string) {
  for (let i = 0; i < whiteList.length; i += 1) {
    const item = whiteList[i];
    const isMatch = match(item, { decode: decodeURIComponent });
    if (isMatch(url)) {
      return true;
    }
  }
  return false;
}

export function isNavVisible(item: { name: any; visible: number | boolean | null }) {
  return (
    !!item.name &&
    (typeof item.visible === "undefined" ||
      item.visible == null ||
      item.visible === true ||
      item.visible === 1)
  );
}

function setTitle(title: string): void {
  const appStore = useAppStore();
  if (appStore.projectInfo.name && appStore.projectInfo.name.startsWith("nuwa")) {
    return;
  }
  if (title === "用户登录" || title === appStore.projectInfo.name) {
    title = "";
  }
  title = title ? `${appStore.projectInfo.name}  ${title}` : appStore.projectInfo.name;
  window.document.title = title;
}

function registerRoute(
  router: Router,
  filterRoutes: (routes: any[]) => any[],
) {
  const userStore = useUserStore();
  const navStore = useNavStore();
  isMenuLoaded = true;
  const routers = JSON.parse(JSON.stringify(userStore.addRoutes));
  const resolvedRoutes = filterRoutes(routers);
  resolvedRoutes.forEach((item) => {
    router.addRoute(item);
  });

  let has = false;
  if (navStore.topNavActive && navStore.topNavActive.id) {
    for (let i = 0; i < routers.length; i += 1) {
      const item = routers[i];
      if (isNavVisible(item) && navStore.topNavActive.id === item.id) {
        has = true;
        break;
      }
    }
  }
  if (!has) {
    for (let i = 0; i < routers.length; i += 1) {
      const item = routers[i];
      if (isNavVisible(item)) {
        navStore.updateTopNavActive(item);
        break;
      }
    }
  }
}

function ensureMenuLoaded(
  router: Router,
  filterRoutes: (routes: any[]) => any[],
) {
  const userStore = useUserStore();

  if (isMenuLoaded) {
    return Promise.resolve(true);
  }

  if (userStore.addRoutes.length > 0) {
    registerRoute(router, filterRoutes);
    menuLoadFailed = false;
    return Promise.resolve(true);
  }

  if (menuLoadPromise) {
    return menuLoadPromise;
  }

  if (menuLoadFailed) {
    return Promise.resolve(false);
  }

  menuLoadPromise = userStore
    .loadUserInfo()
    .then((res: boolean) => {
      if (res) {
        registerRoute(router, filterRoutes);
        menuLoadFailed = false;
        return true;
      }
      menuLoadFailed = true;
      return false;
    })
    .catch((err: any) => {
      menuLoadFailed = true;
      throw err;
    })
    .finally(() => {
      menuLoadPromise = null;
    });

  return menuLoadPromise;
}

export function setupHostPermission(
  router: Router,
  filterRoutes: (routes: any[]) => any[],
) {
  router.beforeEach((to, _from, next) => {
    NProgress.start();
    const appStore = useAppStore();
    const userStore = useUserStore();
    const projectInfoReady =
      !appStore.projectInfo || appStore.projectInfo.default
        ? Promise.resolve(appStore.loadProjectInfo())
        : Promise.resolve();

    projectInfoReady
      .then(() => {
        appStore.setBrowserHeaderTitle(to.meta.title as string);
        setTitle(appStore.browserHeaderTitle);
        if (to.query.token) {
          userStore.setToken(to.query.token);
          delete to.query.token;
        }
        if (userStore.isLogin()) {
          if (to.path === "/login") {
            next({ path: "/" });
          } else if (!isMenuLoaded) {
            ensureMenuLoaded(router, filterRoutes)
              .then((res: boolean) => {
                if (!res) {
                  toast.error("加载菜单失败");
                  next(false);
                  return;
                }
                next({ path: to.path, replace: true });
              })
              .catch((err: any) => {
                console.error(err);
                if (err.data && err.data.code === 401) {
                  userStore.fedLogout().then(() => {
                    next({ path: "/" });
                  });
                } else {
                  menuLoadFailed = true;
                  next(false);
                }
              });
          } else {
            next();
          }
        } else if (isInWhiteList(to.path)) {
          next();
        } else {
          clearStore();
          next(`/login?redirect=${to.path}`);
          NProgress.done();
        }
      })
      .catch((err: any) => {
        console.error(err);
        next(false);
        NProgress.done();
      });
  });

  router.afterEach(() => {
    NProgress.done();
  });
}
