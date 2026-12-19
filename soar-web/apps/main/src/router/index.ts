import { App } from "vue";

import { getStorageS, StorageKeys } from "@soar/auth/storage";
import { buildApiUrl } from "@soar/core/api/common";
import {
  HostIframeView as IframeView,
  buildStaticRouters,
  createHostRouter,
  createHostViewLoader,
  setupHostRouter,
} from "@soar/host-core";
import { loadRemoteView } from "@soar/shared/utils/loadRemote";
import { isUrl } from "@soar/shared/utils/path";

import Layout from "@/layout/Layout.vue";
import PassForgot from "@/views/user/PassForgot.vue";
import Login from "@/views/user/Login.vue";
import Logon from "@/views/user/Logon.vue";
import { setupPermission } from "@/router/permission";
import fallbackMenus from "./menus.json";

const useStaticMenus = import.meta.env.VITE_APP_USE_STATIC_MENUS === "true";
const modules = import.meta.glob("@/views/**/*.vue");
const loadView = createHostViewLoader({
  modules,
  remoteLoader: loadRemoteView,
});

const staticRouters = buildStaticRouters({
  menus: useStaticMenus ? fallbackMenus : [],
  loadView,
});

const hostRouter = createHostRouter({
  Layout,
  Login,
  Logon,
  PassForgot,
  IframeView,
  DesktopHome: () => import("@/views/desktop/index.vue"),
  UserProfile: () => import("@/views/user/UserProfile.vue"),
  NotFound: () => import("@/views/error/404.vue"),
  baseUrl: import.meta.env.BASE_URL,
  staticRouters,
  loadView,
  buildApiUrl,
  isUrl,
  getStorageS,
  storageAddRoutesKey: StorageKeys.addRoutes,
});

export const constantRoutes = hostRouter.constantRoutes;
export const filterAsyncRouter = hostRouter.filterAsyncRouter;
export const routeFullPath = hostRouter.routeFullPath;

const router = hostRouter.router;

export function setupRouter(app: App) {
  return setupHostRouter({
    app,
    router,
    setupPermission,
  });
}

export default router;
