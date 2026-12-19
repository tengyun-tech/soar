import { beforeEach, describe, expect, it, vi } from "vitest";

const initHttp = vi.fn();

vi.mock("@soar/http", () => ({
    init: initHttp,
}));

describe("config runtime model", () => {
    beforeEach(() => {
        initHttp.mockClear();
        vi.resetModules();
    });

    it("merges project info with defaults and initializes http runtime", async () => {
        const {
            DEFAULT_FRONTEND_OBSERVABILITY_CONFIG,
            DEFAULT_PROJECT_INFO,
            getRuntimeConfig,
            initConfig,
        } = await import("./index");

        initConfig({
            appid: "app-1",
            api: { apiServer: "/gateway" },
            projectInfo: {
                name: "Acme Portal",
                version: "2.0.0",
                copyrightYear: "2027",
                copyrightCompany: "Acme",
                default: false,
                icp: "ICP-1",
                showIcp: true,
                skin: "green",
            },
        });

        const runtime = getRuntimeConfig();
        expect(initHttp).toHaveBeenCalledWith("app-1", "/gateway");
        expect(runtime.projectInfo).toMatchObject({
            name: "Acme Portal",
            version: "2.0.0",
            copyrightYear: "2027",
            copyrightCompany: "Acme",
            default: false,
            icp: "ICP-1",
            showIcp: true,
            skin: "green",
            contactName: DEFAULT_PROJECT_INFO.contactName,
            contactPhone: DEFAULT_PROJECT_INFO.contactPhone,
        });
        expect(runtime.observability).toMatchObject({
            appName: "Acme Portal",
            enabled: DEFAULT_FRONTEND_OBSERVABILITY_CONFIG.enabled,
            capturePageViews: DEFAULT_FRONTEND_OBSERVABILITY_CONFIG.capturePageViews,
        });
    });

    it("keeps framework fallbacks product-neutral before app injection", async () => {
        const {
            DEFAULT_FRONTEND_OBSERVABILITY_CONFIG,
            DEFAULT_PROJECT_INFO,
            getRuntimeConfig,
        } = await import("./index");

        expect(DEFAULT_PROJECT_INFO).toMatchObject({
            name: "Application",
            copyrightYear: "",
            copyrightCompany: "",
        });
        expect(DEFAULT_FRONTEND_OBSERVABILITY_CONFIG.appName).toBe("Application");
        expect(getRuntimeConfig().projectInfo.name).toBe("Application");
    });

    it("preserves nested defaults when partially overriding runtime config", async () => {
        const { getRuntimeConfig, initConfig } = await import("./index");

        initConfig({
            app: {
                server: "/shell",
            },
            http: {
                json: {
                    headers: {
                        "Content-Type": "application/vnd.api+json",
                    },
                },
            },
            observability: {
                endpoint: "/telemetry",
                capturePerformance: false,
            },
        });

        const runtime = getRuntimeConfig();
        expect(runtime.app).toMatchObject({
            showAI: false,
            websocket: "",
            server: "/shell",
            ureport: "",
        });
        expect(runtime.http).toMatchObject({
            json: {
                headers: {
                    "Content-Type": "application/vnd.api+json",
                },
            },
            formData: {
                headers: {
                    "Content-Type": "application/x-www-form-urlencoded",
                },
            },
        });
        expect(runtime.observability).toMatchObject({
            endpoint: "/telemetry",
            capturePerformance: false,
            captureErrors: true,
            consoleFallback: true,
        });
    });

    it("rejects invalid runtime config shapes before mutating runtime state", async () => {
        const { getRuntimeConfig, initConfig } = await import("./index");
        const before = structuredClone(getRuntimeConfig());

        expect(() =>
            initConfig({
                // @ts-expect-error validating runtime payloads is intentional here
                app: "invalid-app-shape",
                // @ts-expect-error validating runtime payloads is intentional here
                projectInfo: { default: "nope" },
                observability: {
                    enabled: "yes" as unknown as boolean,
                },
            }),
        ).toThrow(/Invalid runtime config/);

        expect(getRuntimeConfig()).toEqual(before);
        expect(initHttp).not.toHaveBeenCalled();
    });
});
