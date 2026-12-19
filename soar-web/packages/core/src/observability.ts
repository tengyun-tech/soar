import {getRuntimeConfig, type RuntimeConfig} from "@soar/config";
import type {
    FrontendErrorEvent,
    FrontendObservabilityConfig,
    FrontendPerformanceEvent,
    FrontendTelemetryEvent,
    FrontendTelemetryPageContext,
    FrontendPageViewEvent,
} from "@soar/shared/protocols";

type RouteLike = {
    fullPath?: string;
    name?: string | symbol | null;
};

type RouterLike = {
    afterEach?: (
        guard: (to: RouteLike, from: RouteLike, failure?: unknown) => void
    ) => (() => void) | void;
    currentRoute?: {
        value?: RouteLike;
    };
};

type ErrorEventLike = {
    message?: string;
    error?: unknown;
    filename?: string;
    lineno?: number;
    colno?: number;
};

type PromiseRejectionEventLike = {
    reason?: unknown;
};

type EventTargetLike = {
    addEventListener?: (type: string, listener: (event: unknown) => void) => void;
    removeEventListener?: (type: string, listener: (event: unknown) => void) => void;
};

type LocationLike = {
    href?: string;
    pathname?: string;
    search?: string;
    hash?: string;
};

type DocumentLike = {
    title?: string;
    referrer?: string;
};

type PerformanceNavigationEntryLike = {
    duration?: number;
    type?: string;
};

type PerformanceLike = {
    getEntriesByType?: (type: string) => PerformanceNavigationEntryLike[];
};

export type FrontendTelemetryTransport = (
    event: FrontendTelemetryEvent
) => void | Promise<void>;

export interface FrontendObservabilityOptions {
    appName: string;
    transport: FrontendTelemetryTransport;
    config?: Partial<FrontendObservabilityConfig>;
    router?: RouterLike;
    location?: LocationLike;
    document?: DocumentLike;
    eventTarget?: EventTargetLike;
    performance?: PerformanceLike;
    now?: () => string;
}

export interface RuntimeObservabilityOptions
    extends Omit<FrontendObservabilityOptions, "appName" | "transport" | "config"> {
    runtimeConfig?: RuntimeConfig;
    transport?: FrontendTelemetryTransport;
}

const noop = () => undefined;
const noopTransport: FrontendTelemetryTransport = () => undefined;

function resolveLocation(location?: LocationLike) {
    if (location) {
        return location;
    }
    if (typeof window !== "undefined") {
        return window.location;
    }
    return undefined;
}

function resolveDocument(document?: DocumentLike) {
    if (document) {
        return document;
    }
    if (typeof window !== "undefined") {
        return window.document;
    }
    return undefined;
}

function resolveEventTarget(eventTarget?: EventTargetLike) {
    if (eventTarget) {
        return eventTarget;
    }
    if (typeof window !== "undefined") {
        return window;
    }
    return undefined;
}

function resolvePerformance(performanceInstance?: PerformanceLike) {
    if (performanceInstance) {
        return performanceInstance;
    }
    if (typeof window !== "undefined") {
        return window.performance;
    }
    return undefined;
}

function currentPageContext(
    router?: RouterLike,
    location?: LocationLike,
    document?: DocumentLike
): FrontendTelemetryPageContext {
    const route = router?.currentRoute?.value;
    const resolvedLocation = resolveLocation(location);
    const path =
        route?.fullPath ||
        [
            resolvedLocation?.pathname || "",
            resolvedLocation?.search || "",
            resolvedLocation?.hash || "",
        ].join("") ||
        "/";
    const routeName =
        typeof route?.name === "symbol"
            ? route.name.description
            : route?.name?.toString();

    return {
        path,
        href: resolvedLocation?.href,
        title: resolveDocument(document)?.title,
        routeName,
    };
}

function normalizeError(reason: unknown) {
    if (reason instanceof Error) {
        return {
            message: reason.message,
            stack: reason.stack,
        };
    }
    if (typeof reason === "string") {
        return {message: reason};
    }
    return {message: JSON.stringify(reason ?? "Unknown error")};
}

export function createConsoleTelemetryTransport(
    logger: Pick<Console, "info"> = console
): FrontendTelemetryTransport {
    return (event) => {
        logger.info("[frontend-observability]", event);
    };
}

export function createFetchTelemetryTransport(
    endpoint: string,
    fetchImpl: typeof fetch = fetch
): FrontendTelemetryTransport {
    return (event) => {
        if (!endpoint) {
            return;
        }
        return fetchImpl(endpoint, {
            method: "POST",
            headers: {"Content-Type": "application/json"},
            body: JSON.stringify(event),
            keepalive: true,
        }).then(() => undefined);
    };
}

export function installFrontendObservability(
    options: FrontendObservabilityOptions
) {
    const config: FrontendObservabilityConfig = {
        enabled: true,
        endpoint: "",
        appName: options.config?.appName || options.appName,
        capturePageViews: true,
        captureErrors: true,
        capturePerformance: true,
        consoleFallback: true,
        ...options.config,
    };

    if (!config.enabled) {
        return {track: noop, dispose: noop};
    }

    const emit = (event: FrontendTelemetryEvent) => options.transport(event);
    const resolvedDocument = resolveDocument(options.document);
    const resolvedTarget = resolveEventTarget(options.eventTarget);
    const resolvedPerformance = resolvePerformance(options.performance);
    const disposers: Array<() => void> = [];

    const track = (event: FrontendTelemetryEvent) => emit(event);

    if (config.capturePageViews) {
        const initialPageView: FrontendPageViewEvent = {
            kind: "page_view",
            appName: config.appName,
            timestamp: options.now?.() || new Date().toISOString(),
            page: currentPageContext(options.router, options.location, resolvedDocument),
            payload: {
                source: "load",
                referrer: resolvedDocument?.referrer,
            },
        };
        void emit(initialPageView);

        const removeRouteListener = options.router?.afterEach?.((to) => {
            const pageView: FrontendPageViewEvent = {
                kind: "page_view",
                appName: config.appName,
                timestamp: options.now?.() || new Date().toISOString(),
                page: {
                    ...currentPageContext(
                        {
                            currentRoute: {value: to},
                        },
                        options.location,
                        resolvedDocument
                    ),
                },
                payload: {
                    source: "navigation",
                    referrer: resolvedDocument?.referrer,
                },
            };
            void emit(pageView);
        });

        if (typeof removeRouteListener === "function") {
            disposers.push(removeRouteListener);
        }
    }

    if (config.capturePerformance) {
        const navigationEntry =
            resolvedPerformance?.getEntriesByType?.("navigation")?.[0] as
                | PerformanceNavigationEntryLike
                | undefined;
        if (navigationEntry?.duration !== undefined) {
            const performanceEvent: FrontendPerformanceEvent = {
                kind: "performance",
                appName: config.appName,
                timestamp: options.now?.() || new Date().toISOString(),
                page: currentPageContext(options.router, options.location, resolvedDocument),
                payload: {
                    metric: "navigation.duration",
                    value: navigationEntry.duration,
                    unit: "ms",
                    navigationType: navigationEntry.type,
                },
            };
            void emit(performanceEvent);
        }
    }

    if (config.captureErrors && resolvedTarget?.addEventListener) {
        const onError = (event: unknown) => {
            const errorEvent = event as ErrorEventLike;
            const normalizedError = normalizeError(errorEvent.error || errorEvent.message);
            const payload: FrontendErrorEvent = {
                kind: "error",
                appName: config.appName,
                timestamp: options.now?.() || new Date().toISOString(),
                page: currentPageContext(options.router, options.location, resolvedDocument),
                payload: {
                    source: "error",
                    message: normalizedError.message,
                    stack: normalizedError.stack,
                    filename: errorEvent.filename,
                    lineno: errorEvent.lineno,
                    colno: errorEvent.colno,
                },
            };
            void emit(payload);
        };

        const onUnhandledRejection = (event: unknown) => {
            const rejectionEvent = event as PromiseRejectionEventLike;
            const normalizedError = normalizeError(rejectionEvent.reason);
            const payload: FrontendErrorEvent = {
                kind: "error",
                appName: config.appName,
                timestamp: options.now?.() || new Date().toISOString(),
                page: currentPageContext(options.router, options.location, resolvedDocument),
                payload: {
                    source: "unhandledrejection",
                    message: normalizedError.message,
                    stack: normalizedError.stack,
                },
            };
            void emit(payload);
        };

        resolvedTarget.addEventListener("error", onError);
        resolvedTarget.addEventListener("unhandledrejection", onUnhandledRejection);
        disposers.push(() => resolvedTarget.removeEventListener?.("error", onError));
        disposers.push(() =>
            resolvedTarget.removeEventListener?.("unhandledrejection", onUnhandledRejection)
        );
    }

    return {
        track,
        dispose() {
            disposers.splice(0).forEach((dispose) => dispose());
        },
    };
}

export function setupFrontendObservability(
    options: RuntimeObservabilityOptions = {}
) {
    const runtimeConfig = options.runtimeConfig || getRuntimeConfig();
    const observabilityConfig = runtimeConfig.observability;
    const fallbackTransport = observabilityConfig.consoleFallback
        ? createConsoleTelemetryTransport()
        : noopTransport;
    const transport =
        options.transport ||
        (observabilityConfig.endpoint
            ? createFetchTelemetryTransport(observabilityConfig.endpoint)
            : fallbackTransport);

    return installFrontendObservability({
        ...options,
        appName: observabilityConfig.appName || runtimeConfig.projectInfo.name,
        config: observabilityConfig,
        transport,
    });
}
