export type DictCode = string | number;

export type DictLabel = string;

export type DictEntryMap = Record<string, DictLabel>;

export type DictStoreMap = Record<string, DictEntryMap>;

export interface DictOption<T = DictCode> {
    value: T;
    label: string;
}

export interface PageQuery {
    pageNum?: number | null;
    pageSize?: number | null;
    keyword?: string | null;
    sortBy?: string | null;
    sortOrder?: SortDirection | null;
    filters?: FilterFields | null;
}

export interface PageResult<T> {
    rows: T[];
    total: number;
}

export interface SoarPageResult<T> {
    items: T[];
    total: number;
    pageNum: number;
    pageSize: number;
}

export type FlexiblePageResult<T> = PageResult<T> | SoarPageResult<T> | T[];

export interface ApiResult<T = unknown> {
    code: number;
    msg: string;
    data: T;
}

export type SortDirection = "asc" | "desc";

export interface SortField {
    field: string;
    direction: SortDirection;
}

export type FilterValue = string | number | boolean | null | undefined;

export type FilterFields = Record<string, FilterValue | FilterValue[]>;

export type FrontendTelemetryKind = "page_view" | "error" | "performance";

export interface FrontendTelemetryPageContext {
    path: string;
    href?: string;
    title?: string;
    routeName?: string;
}

export interface FrontendTelemetryBaseEvent<
    TKind extends FrontendTelemetryKind,
    TPayload
> {
    kind: TKind;
    appName: string;
    timestamp: string;
    page: FrontendTelemetryPageContext;
    payload: TPayload;
}

export interface FrontendPageViewPayload {
    source: "load" | "navigation";
    referrer?: string;
}

export interface FrontendErrorPayload {
    source: "error" | "unhandledrejection";
    message: string;
    stack?: string;
    filename?: string;
    lineno?: number;
    colno?: number;
}

export interface FrontendPerformancePayload {
    metric: string;
    value: number;
    unit: "ms";
    navigationType?: string;
}

export type FrontendPageViewEvent = FrontendTelemetryBaseEvent<
    "page_view",
    FrontendPageViewPayload
>;

export type FrontendErrorEvent = FrontendTelemetryBaseEvent<
    "error",
    FrontendErrorPayload
>;

export type FrontendPerformanceEvent = FrontendTelemetryBaseEvent<
    "performance",
    FrontendPerformancePayload
>;

export type FrontendTelemetryEvent =
    | FrontendPageViewEvent
    | FrontendErrorEvent
    | FrontendPerformanceEvent;

export interface FrontendObservabilityConfig {
    enabled: boolean;
    endpoint: string;
    appName: string;
    capturePageViews: boolean;
    captureErrors: boolean;
    capturePerformance: boolean;
    consoleFallback: boolean;
}

export interface FederationRemoteDefinition {
    name: string;
    port: number;
    entry: string;
}

export interface FederationRuntimeRemote {
    name: string;
    entry: string;
    type: "module";
}
