import http from "@soar/http";
import type {
    ApiResult,
    PageQuery,
    SoarPageResult,
    SortDirection,
} from "@soar/shared/protocols";

export type FrameworkCapabilityKind = "starter" | "module";

export interface FrameworkCapabilityQueryParams extends PageQuery {
    type?: "all" | FrameworkCapabilityKind;
    sortBy?: "id" | "name" | "kind";
    sortOrder?: SortDirection;
}

export interface FrameworkCapabilityRecord {
    id: string;
    name: string;
    kind: FrameworkCapabilityKind;
    source: string;
    description?: string | null;
}

export interface FrameworkAuditQueryParams extends PageQuery {
    method?: "GET" | "POST" | "PUT" | "PATCH" | "DELETE" | "HEAD" | "OPTIONS";
    status?: number;
    sortBy?: "occurredAt" | "status" | "durationMs" | "path" | "method";
    sortOrder?: SortDirection;
}

export interface FrameworkAuditRecord {
    traceId: string;
    method: string;
    path: string;
    status: number;
    durationMs: number;
    clientIp: string;
    occurredAt: string;
}

export interface FrameworkTelemetryQueryParams extends PageQuery {
    kind?: "page_view" | "error" | "performance";
    appName?: string;
    sortBy?: "timestamp" | "kind" | "appName" | "path";
    sortOrder?: SortDirection;
}

export interface FrameworkTelemetryPageContext {
    path: string;
    href?: string;
    title?: string;
    routeName?: string;
}

export interface FrameworkTelemetryRecord {
    kind: "page_view" | "error" | "performance";
    appName: string;
    timestamp: string;
    page: FrameworkTelemetryPageContext;
    payload: Record<string, unknown>;
}

export function getFrameworkCapabilities(
    appBasePath: string,
    params?: FrameworkCapabilityQueryParams,
) {
    const normalizedBasePath = appBasePath.replace(/\/$/, "");
    return http.get<ApiResult<SoarPageResult<FrameworkCapabilityRecord>>>(
        `${normalizedBasePath}/capabilities`,
        {params},
    );
}

export function getFrameworkAudits(
    appBasePath: string,
    params?: FrameworkAuditQueryParams,
) {
    const normalizedBasePath = appBasePath.replace(/\/$/, "");
    return http.get<ApiResult<SoarPageResult<FrameworkAuditRecord>>>(
        `${normalizedBasePath}/audits`,
        {params},
    );
}

export function getFrameworkTelemetry(
    appBasePath: string,
    params?: FrameworkTelemetryQueryParams,
) {
    const normalizedBasePath = appBasePath.replace(/\/$/, "");
    return http.get<ApiResult<SoarPageResult<FrameworkTelemetryRecord>>>(
        `${normalizedBasePath}/telemetry`,
        {params},
    );
}
