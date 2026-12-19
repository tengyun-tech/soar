import type { App, Component } from "vue";
import type { RouteRecordRaw, Router } from "vue-router";

export type HostMenuItem = {
  name: string;
  title: string;
  path: string;
  visible?: boolean;
  index?: boolean;
  component: string;
};

export type HostViewLoader = (view: string) => any;

export type CreateHostViewLoaderOptions = {
  modules: Record<string, any>;
  remoteLoader: (view: string) => Promise<any>;
};

export type BuildStaticRoutersOptions = {
  menus: HostMenuItem[];
  loadView: HostViewLoader;
};

export type HostRouteComponents = {
  Layout: Component;
  Login: Component;
  Logon: Component;
  PassForgot: Component;
  IframeView: Component;
  DesktopHome: () => Promise<any>;
  UserProfile: () => Promise<any>;
  NotFound: () => Promise<any>;
};

export type CreateHostRouterOptions = HostRouteComponents & {
  baseUrl: string;
  staticRouters: RouteRecordRaw[];
  loadView: HostViewLoader;
  buildApiUrl: (url: string) => string;
  isUrl: (value: string) => boolean;
  getStorageS: (key: string) => any;
  storageAddRoutesKey: string;
};

export type SetupHostRouterOptions = {
  app: App;
  router: Router;
  setupPermission: () => void;
};
