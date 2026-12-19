import {describe, expect, it} from "vitest";

import {buildRuntimeConfigInput} from "./env";

describe("apps/main runtime env setup", () => {
    it("builds default app and observability runtime config from browser location", () => {
        const runtimeConfig = buildRuntimeConfigInput(
            {
                MODE: "development",
                VITE_APP_BASE_API: "/gateway",
            },
            {
                origin: "https://main.example.test",
                host: "main.example.test",
                protocol: "https:",
            }
        );

        expect(runtimeConfig).toMatchObject({
            mode: "development",
            api: {
                apiServer: "/gateway",
            },
            app: {
                showAI: false,
                server: "https://main.example.test/gateway",
                websocket: "wss://main.example.test/ws",
                ureport: "https://main.example.test/ureport/designer",
            },
            observability: {
                enabled: true,
                endpoint: "",
                appName: "Soar Main App",
                consoleFallback: true,
            },
        });
    });

    it("keeps explicit observability endpoint, app name and absolute service urls", () => {
        const runtimeConfig = buildRuntimeConfigInput(
            {
                MODE: "production",
                VITE_APP_SERVER: "https://api.example.test",
                VITE_APP_WEBSOCKET: "wss://socket.example.test/live",
                VITE_APP_UREPORT: "https://report.example.test/designer",
                VITE_APP_OBSERVABILITY: "false",
                VITE_APP_TELEMETRY_ENDPOINT: "/telemetry/events",
                VITE_APP_OBSERVABILITY_APP_NAME: "Soar Control Center",
            },
            {
                origin: "https://main.example.test",
                host: "main.example.test",
                protocol: "https:",
            }
        );

        expect(runtimeConfig).toMatchObject({
            mode: "production",
            app: {
                server: "https://api.example.test",
                websocket: "wss://socket.example.test/live",
                ureport: "https://report.example.test/designer",
            },
            observability: {
                enabled: false,
                endpoint: "/telemetry/events",
                appName: "Soar Control Center",
                consoleFallback: true,
            },
        });
    });

    it("maps app credential env vars into runtime config", () => {
        const runtimeConfig = buildRuntimeConfigInput(
            {
                VITE_APP_APPID: "main-app",
                VITE_APP_APPKEY: "secret-key",
                VITE_APP_SM4KEY: "sm4-secret",
                VITE_APP_PUBKEY: `04${"a".repeat(128)}`,
            },
            {
                origin: "https://main.example.test",
                host: "main.example.test",
                protocol: "https:",
            }
        );

        expect(runtimeConfig).toMatchObject({
            appid: "main-app",
            appkey: "secret-key",
            sm4key: "sm4-secret",
            pubkey: `04${"a".repeat(128)}`,
        });
    });
});
