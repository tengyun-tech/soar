import {createRouter, createWebHistory} from "vue-router";

const frameworkBasePath =
    import.meta.env.VITE_APP_FRAMEWORK_BASE_PATH || "/framework/example";

export const router = createRouter({
    history: createWebHistory(),
    routes: [
        {
            path: "/",
            name: "framework-capabilities",
            component: () => import("../views/FrameworkCapabilitiesView.vue"),
            meta: {
                title: "框架能力",
            },
            props: {
                frameworkBasePath,
            },
        },
        {
            path: "/about",
            name: "template-about",
            component: () => import("../views/TemplateGuideView.vue"),
            meta: {
                title: "接入说明",
            },
        },
        {
            path: "/audits",
            name: "framework-audits",
            component: () => import("../views/FrameworkAuditsView.vue"),
            meta: {
                title: "审计轨迹",
            },
            props: {
                frameworkBasePath,
            },
        },
        {
            path: "/telemetry",
            name: "framework-telemetry",
            component: () => import("../views/FrameworkTelemetryView.vue"),
            meta: {
                title: "前端观测",
            },
            props: {
                frameworkBasePath,
            },
        },
    ],
});

router.afterEach((to) => {
    if (typeof document !== "undefined" && typeof to.meta.title === "string") {
        document.title = `${to.meta.title} | Soar Business App Template`;
    }
});
