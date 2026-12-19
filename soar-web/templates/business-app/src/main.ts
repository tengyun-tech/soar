import {createApp} from "vue";
import {initConfig} from "@soar/config";
import {setupFrontendObservability} from "@soar/core/observability";
import App from "./App.vue";
import {router} from "./router";
import "./style.css";

const appName = "Soar Business App Template";

initConfig({
    mode: import.meta.env.MODE,
    api: {
        apiServer: import.meta.env.VITE_APP_API_SERVER || "/api",
    },
    projectInfo: {
        name: appName,
        default: false,
        copyrightYear: "2026",
        copyrightCompany: "Your Company",
        skin: "blue",
    },
    observability: {
        enabled: import.meta.env.VITE_APP_OBSERVABILITY !== "false",
        endpoint: import.meta.env.VITE_APP_TELEMETRY_ENDPOINT || "",
        appName,
        consoleFallback: true,
    },
});

setupFrontendObservability({router});

createApp(App).use(router).mount("#app");
