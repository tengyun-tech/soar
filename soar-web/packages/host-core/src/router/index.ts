import { defineComponent, h } from "vue";
import {
  createRouter,
  createWebHashHistory,
  type RouteRecordRaw,
} from "vue-router";
import { waitForHostRemote } from "../federation/index";

import type {
  BuildStaticRoutersOptions,
  CreateHostRouterOptions,
  CreateHostViewLoaderOptions,
  HostViewLoader,
  SetupHostRouterOptions,
} from "./types";

type RouteParseOptions = Pick<
  CreateHostRouterOptions,
  "Layout" | "IframeView" | "loadView" | "isUrl"
>;

const RemoteViewUnavailable = defineComponent({
  setup: () => () =>
    h("section", { role: "alert" }, [
      h("p", "远程页面加载失败，请刷新后重试。"),
      h(
        "button",
        { type: "button", onClick: () => window.location.reload() },
        "刷新页面",
      ),
    ]),
});

export function createHostViewLoader({
  modules,
  remoteLoader,
}: CreateHostViewLoaderOptions): HostViewLoader {
  return function loadView(view: string) {
    let normalizedView = view;
    if (normalizedView.startsWith("@/views/")) {
      normalizedView = normalizedView.substring("@/views/".length);
    }
    if (normalizedView.endsWith(".vue")) {
      normalizedView = normalizedView.substring(
        0,
        normalizedView.length - ".vue".length,
      );
    }

    const key = `/src/views/${normalizedView}.vue`;
    if (modules[key]) {
      return modules[key];
    }

    return async () => {
      try {
        await waitForHostRemote(normalizedView);
        const component = await remoteLoader(normalizedView);
        if (!component) throw new Error("Remote view is empty");
        return component;
      } catch (error) {
        console.error(`远程页面 ${normalizedView} 加载失败:`, error);
        return RemoteViewUnavailable;
      }
    };
  };
}

export function buildStaticRouters({
  menus,
  loadView,
}: BuildStaticRoutersOptions): RouteRecordRaw[] {
  return menus.map((item) => ({
    path: item.path,
    component: loadView(item.component),
    name: item.name,
    visible: item.visible,
    meta: {
      title: item.title,
      index: !!item.index,
    },
  }));
}

export function routeFullPath(
  buildApiUrl: (url: string) => string,
  url: string,
) {
  if (/https?:\/\/.*/.test(url)) {
    return url;
  }
  return buildApiUrl(url);
}

export function routeParse(
  route: Record<string, any>,
  { Layout, IframeView, loadView, isUrl }: RouteParseOptions,
) {
  if (typeof route.meta === "undefined") {
    route.meta = {};
  }
  if (route && typeof route.visible === "undefined") {
    route.visible = true;
  }
  if (route.path && !route.path.startsWith("/")) {
    route.path = `/${route.path}`;
  }
  route.meta.menuId = route.id;
  if (route.component && typeof route.component === "string") {
    if (isUrl(route.component)) {
      route.meta.cache = true;
      route.meta.url = route.component;
      route.component = IframeView;
    } else if (route.component === "Layout" || route.component === "Single") {
      route.component = Layout;
    } else {
      route.meta.cache = true;
      route.component = loadView(route.component);
    }
  }
}

export function filterAsyncRouter(
  asyncRouterMap: any[],
  options: RouteParseOptions,
): any[] {
  const routers = asyncRouterMap.filter((route: any) => {
    routeParse(route, options);
    if (route.children != null && route.children && route.children.length) {
      route.children = filterAsyncRouter(route.children, options);
    }
    return true;
  });

  for (let i = 0; i < routers.length; i += 1) {
    const item = routers[i];
    if (
      item.component &&
      (item.component.__name === "Layout" || item.component.__name === "Single")
    ) {
      if (!item.children) {
        continue;
      }
      for (let j = 0; j < item.children.length; j += 1) {
        const node = item.children[j];
        if (node.children && node.children.length > 0) {
          item.children.push(...node.children);
          node.children = [];
        }
      }
    }
  }

  return routers;
}

export function createHostRouter({
  Layout,
  Login,
  Logon,
  PassForgot,
  IframeView,
  DesktopHome,
  UserProfile,
  NotFound,
  baseUrl,
  staticRouters,
  loadView,
  buildApiUrl,
  isUrl,
  getStorageS,
  storageAddRoutesKey,
}: CreateHostRouterOptions) {
  const constantRoutes = [
    {
      path: "",
      component: Layout,
      visible: false,
      redirect: "/desktop",
      children: [
        {
          path: "/desktop",
          component: DesktopHome,
          name: "首页",
          visible: false,
          meta: {
            title: "首页",
            icon: "fa fa-desktop",
            cache: true,
            affix: true,
            index: true,
            full: false,
          },
        },
        {
          path: "/user/profile",
          visible: false,
          name: "profile",
          component: UserProfile,
          meta: { title: "个人信息", icon: "", cache: false },
        },
        ...staticRouters,
      ],
    },
    { path: "/login", name: "login", visible: false, component: Login },
    { path: "/logon", name: "logon", visible: false, component: Logon },
    { path: "/forgot", name: "forgot", visible: false, component: PassForgot },
    {
      path: "/:pathMatch(.*)",
      name: "404",
      visible: false,
      meta: { title: "404", cache: false },
      component: NotFound,
    },
  ] as any[];

  function createFilterOptions() {
    return {
      Layout,
      IframeView,
      loadView,
      isUrl,
    };
  }

  function getCachedRoutes() {
    const cachedRoutes = (getStorageS(storageAddRoutesKey) || []) as any[];
    let routers = constantRoutes.concat(cachedRoutes);
    routers = filterAsyncRouter(routers, createFilterOptions());
    return routers;
  }

  const router = createRouter({
    history: createWebHashHistory(baseUrl),
    routes: getCachedRoutes(),
  });

  return {
    router,
    constantRoutes,
    filterAsyncRouter: (asyncRouterMap: any[]) =>
      filterAsyncRouter(asyncRouterMap, createFilterOptions()),
    routeFullPath: (url: string) => routeFullPath(buildApiUrl, url),
  };
}

export function setupHostRouter({
  app,
  router,
  setupPermission,
}: SetupHostRouterOptions) {
  app.use(router);
  app.provide("router", router);
  setupPermission();
  return router;
}
