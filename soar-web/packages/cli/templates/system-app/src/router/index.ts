import { createRouter, createWebHashHistory } from "vue-router";

const routes = [
  {
    path: "/",
    redirect: "/system/index",
  },
  {
    path: "/system/index",
    component: () => import("../views/Home.vue"),
  },
  {
    path: "/system/user",
    component: () => import("../views/system/User.vue"),
  },
  {
    path: "/system/role",
    component: () => import("../views/system/Role.vue"),
  },
  {
    path: "/system/dept",
    component: () => import("../views/system/Dept.vue"),
  },
  {
    path: "/system/org",
    component: () => import("../views/system/Org.vue"),
  },
  {
    path: "/system/post",
    component: () => import("../views/system/Post.vue"),
  },
  {
    path: "/system/menu",
    component: () => import("../views/system/Menu.vue"),
  },
  {
    path: "/system/dict",
    component: () => import("../views/system/Dict.vue"),
  },
  {
    path: "/system/param",
    component: () => import("../views/system/Param.vue"),
  },
  {
    path: "/system/config",
    component: () => import("../views/system/Config.vue"),
  },
  {
    path: "/system/notice",
    component: () => import("../views/system/Notice.vue"),
  },
  {
    path: "/system/logs",
    component: () => import("../views/system/Logs.vue"),
  },
  {
    path: "/system/login-log",
    component: () => import("../views/system/LoginLog.vue"),
  },
];

export default createRouter({
  history: createWebHashHistory(),
  routes,
});
