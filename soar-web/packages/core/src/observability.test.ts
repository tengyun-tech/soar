import {describe, expect, it, vi} from "vitest";

import {
    createConsoleTelemetryTransport,
    installFrontendObservability,
    setupFrontendObservability,
    type FrontendTelemetryTransport,
} from "./observability";
import type {RuntimeConfig} from "@soar/config";

function createEventTarget() {
    const listeners = new Map<string, Set<(event: unknown) => void>>();

    return {
        addEventListener(type: string, listener: (event: unknown) => void) {
            const bucket = listeners.get(type) || new Set<(event: unknown) => void>();
            bucket.add(listener);
            listeners.set(type, bucket);
        },
        removeEventListener(type: string, listener: (event: unknown) => void) {
            listeners.get(type)?.delete(listener);
        },
        dispatch(type: string, event: unknown) {
            listeners.get(type)?.forEach((listener) => listener(event));
        },
    };
}

function createRouter() {
    let guard:
        | ((to: {fullPath?: string; name?: string}, from: {fullPath?: string; name?: string}) => void)
        | undefined;

    return {
        currentRoute: {
            value: {
                fullPath: "/initial",
                name: "initial",
            } as {fullPath?: string; name?: string},
        },
        afterEach(
            callback: (
                to: {fullPath?: string; name?: string},
                from: {fullPath?: string; name?: string}
            ) => void
        ) {
            guard = callback;
            return () => {
                guard = undefined;
            };
        },
        navigate(to: {fullPath?: string; name?: string}) {
            const from = this.currentRoute.value;
            this.currentRoute.value = to;
            guard?.(to, from);
        },
    };
}

describe("frontend observability", () => {
    it("captures initial and navigated page views plus navigation timing", () => {
        const transport = vi.fn() as FrontendTelemetryTransport;
        const router = createRouter();

        installFrontendObservability({
            appName: "Framework Shell",
            transport,
            router,
            location: {
                href: "https://example.test/initial",
                pathname: "/initial",
                search: "",
                hash: "",
            },
            document: {
                title: "Initial Page",
                referrer: "https://referrer.test/",
            },
            performance: {
                getEntriesByType: () => [{duration: 128.4, type: "navigate"}],
            },
            now: () => "2026-06-30T00:00:00.000Z",
        });

        router.navigate({fullPath: "/orders?tab=open", name: "orders"});

        expect(transport).toHaveBeenCalledTimes(3);
        expect(transport).toHaveBeenNthCalledWith(
            1,
            expect.objectContaining({
                kind: "page_view",
                page: expect.objectContaining({path: "/initial"}),
                payload: expect.objectContaining({source: "load"}),
            })
        );
        expect(transport).toHaveBeenNthCalledWith(
            2,
            expect.objectContaining({
                kind: "performance",
                payload: expect.objectContaining({
                    metric: "navigation.duration",
                    value: 128.4,
                }),
            })
        );
        expect(transport).toHaveBeenNthCalledWith(
            3,
            expect.objectContaining({
                kind: "page_view",
                page: expect.objectContaining({
                    path: "/orders?tab=open",
                    routeName: "orders",
                }),
                payload: expect.objectContaining({source: "navigation"}),
            })
        );
    });

    it("captures browser errors and unhandled rejections", () => {
        const transport = vi.fn() as FrontendTelemetryTransport;
        const eventTarget = createEventTarget();

        installFrontendObservability({
            appName: "Framework Shell",
            transport,
            eventTarget,
            location: {
                href: "https://example.test/error",
                pathname: "/error",
                search: "",
                hash: "",
            },
            document: {
                title: "Error Page",
                referrer: "",
            },
            performance: {
                getEntriesByType: () => [],
            },
            now: () => "2026-06-30T00:00:00.000Z",
        });

        eventTarget.dispatch("error", {
            message: "Boom",
            error: new Error("Boom"),
            filename: "/src/main.ts",
            lineno: 12,
            colno: 34,
        });
        eventTarget.dispatch("unhandledrejection", {
            reason: new Error("Promise failed"),
        });

        expect(transport).toHaveBeenCalledWith(
            expect.objectContaining({
                kind: "error",
                payload: expect.objectContaining({
                    source: "error",
                    message: "Boom",
                    filename: "/src/main.ts",
                    lineno: 12,
                    colno: 34,
                }),
            })
        );
        expect(transport).toHaveBeenCalledWith(
            expect.objectContaining({
                kind: "error",
                payload: expect.objectContaining({
                    source: "unhandledrejection",
                    message: "Promise failed",
                }),
            })
        );
    });

    it("uses runtime config transport fallback when no endpoint is configured", () => {
        const runtimeConfig = {
            ...({} as RuntimeConfig),
            projectInfo: {
                version: "1.0.0",
                name: "Template App",
                copyrightYear: "2026",
                copyrightCompany: "Example",
                default: false,
                icp: "",
                showIcp: false,
                skin: "blue",
            },
            observability: {
                enabled: true,
                endpoint: "",
                appName: "Template App",
                capturePageViews: true,
                captureErrors: false,
                capturePerformance: false,
                consoleFallback: true,
            },
        } satisfies Partial<RuntimeConfig> as RuntimeConfig;
        const info = vi.fn();

        setupFrontendObservability({
            runtimeConfig,
            location: {
                href: "https://example.test/template",
                pathname: "/template",
                search: "",
                hash: "",
            },
            document: {
                title: "Template Page",
                referrer: "",
            },
            transport: createConsoleTelemetryTransport({info}),
            performance: {
                getEntriesByType: () => [],
            },
            now: () => "2026-06-30T00:00:00.000Z",
        });

        expect(info).toHaveBeenCalledWith(
            "[frontend-observability]",
            expect.objectContaining({
                kind: "page_view",
                appName: "Template App",
            })
        );
    });
});
