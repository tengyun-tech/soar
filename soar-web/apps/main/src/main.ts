import {createApp} from "vue"
import App from "./App.vue"
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css';
import {setupPinia} from "@soar/core/stores";
import {setupRouter} from "@/router";
import {setupDirective} from "@soar/core/directive";
import zhCn from "element-plus/es/locale/lang/zh-cn";
import VueCropper from 'vue-cropper';
import EIcon from "@soar/component/eIcon/index";
import EIconPicker from "@soar/component/eIconPicker/index";
import 'vue-cropper/next/dist/index.css'
import "@/assets/scss/index.scss";
import "font-awesome/css/font-awesome.min.css";
import dayjs from "dayjs";
import "dayjs/locale/zh-cn";
import {setupHttp} from "@/setup/request";
import i18n from "@soar/core/lang/i18n";
import "@soar/assets/icons/icon.css";
import setupEnv from "@/setup/env";
import {setupFederation} from "@/federation";
import {setupFrontendObservability} from "@soar/core/observability";
dayjs.locale("zh-cn");
const app:any = createApp(App)

setupEnv();
const router = setupRouter(app);
setupFrontendObservability({router});
setupDirective(app);
setupPinia(app, router);
app.use(ElementPlus, {
    locale: zhCn,
    zIndex: 3000,
})
app.use(VueCropper);
//@ts-ignore
app.use(EIcon);
//@ts-ignore
app.use(EIconPicker);
app.use(i18n);
setupHttp();
setupFederation().catch((err) => {
    console.error("setupFederation failed:", err);
});
app.mount("#app")
