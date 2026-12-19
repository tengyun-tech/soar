import { createApp } from "vue";
import ElementPlus from "element-plus";
import zhCn from "element-plus/es/locale/lang/zh-cn";
import dayjs from "dayjs";
import "dayjs/locale/zh-cn";
import "element-plus/dist/index.css";
import "font-awesome/css/font-awesome.min.css";

import { setupPinia } from "@soar/core/stores";
import { setupDirective } from "@soar/core/directive";
import { setupFrontendObservability } from "@soar/core/observability";
import i18n from "@soar/core/lang/i18n";
import EIcon from "@soar/component/eIcon/index";
import "@soar/assets/icons/icon.css";

import App from "./App.vue";
import { setupFederation } from "@/federation";
import { setupRouter } from "@/router";
import { setupHttp } from "@/setup/request";
import setupEnv from "@/setup/env";

dayjs.locale("zh-cn");

const app: any = createApp(App);

setupEnv();
const router = setupRouter(app);
setupFrontendObservability({ router });
setupDirective(app);
setupPinia(app, router);
app.use(ElementPlus, {
  locale: zhCn,
  zIndex: 3000,
});
app.use(EIcon as any);
app.use(i18n);
setupHttp();
setupFederation().catch((err) => {
  console.error("setupFederation failed:", err);
});
app.mount("#app");
