import {init as initHttp} from "@soar/http";
import type {FrontendObservabilityConfig} from "@soar/shared/protocols";

export interface ProjectInfoConfig {
    version: string;
    name: string;
    copyrightYear: string;
    copyrightCompany: string;
    default: boolean;
    icp: string;
    showIcp: boolean;
    skin: string;
    contactPhone?: string;
    contactName?: string;
}

export interface RuntimeConfig {
    mode: string;
    app: {
        showAI: boolean;
        websocket: string;
        server: string;
        ureport: string;
    };
    api: {
        apiServer: string;
    };
    http: {
        json: {headers: {"Content-Type": string}};
        formData: {headers: {"Content-Type": string}};
    };
    themes: Array<{name: string; color: string; label: string}>;
    themeTemplate: string;
    appid: string;
    appkey: string;
    sm4key: string;
    pubkey: string;
    projectInfo: ProjectInfoConfig;
    observability: FrontendObservabilityConfig;
}

export interface RuntimeConfigInput
    extends Partial<
        Omit<RuntimeConfig, "app" | "api" | "http" | "projectInfo" | "observability">
    > {
    app?: Partial<RuntimeConfig["app"]>;
    api?: Partial<RuntimeConfig["api"]>;
    http?: {
        json?: Partial<RuntimeConfig["http"]["json"]> & {
            headers?: Partial<RuntimeConfig["http"]["json"]["headers"]>;
        };
        formData?: Partial<RuntimeConfig["http"]["formData"]> & {
            headers?: Partial<RuntimeConfig["http"]["formData"]["headers"]>;
        };
    };
    projectInfo?: Partial<ProjectInfoConfig>;
    observability?: Partial<FrontendObservabilityConfig>;
}

export interface RuntimeConfigValidationIssue {
    path: string;
    expected: string;
    received: string;
}

export const DEFAULT_PROJECT_INFO: ProjectInfoConfig = {
    version: "1.0.0",
    name: "Application",
    copyrightYear: "",
    copyrightCompany: "",
    default: true,
    icp: "",
    showIcp: false,
    skin: "blue",
    contactPhone: "",
    contactName: "",
};

export const DEFAULT_FRONTEND_OBSERVABILITY_CONFIG: FrontendObservabilityConfig = {
    enabled: true,
    endpoint: "",
    appName: DEFAULT_PROJECT_INFO.name,
    capturePageViews: true,
    captureErrors: true,
    capturePerformance: true,
    consoleFallback: true,
};

const CONFIG_DATA: RuntimeConfig = {
    mode: "production",
    app: {
        showAI: false,
        websocket: "",
        server: "",
        ureport: "",
    },
    api: {
        apiServer: "/api",
    },
    http: {
        json: {headers: {"Content-Type": "application/json"}},
        formData: {
            headers: {"Content-Type": "application/x-www-form-urlencoded"},
        },
    },
    themes: [
        {name: "red", color: "#c04654", label: "中国红"},
        {name: "green", color: "#0f6950", label: "草原绿"},
        {name: "blue", color: "#276ad6", label: "天空蓝"},
        {name: "dark", color: "#0e1a18", label: "星空黑"},
    ],
    themeTemplate:
        "[data-theme='custom'] {\n" +
        "  --header-bkcolor: radial-gradient(circle, #46c09f, #0f6950);\n" +
        "  --header-fgcolor: white;\n" +
        "  --header-bkcolor-active: #0c765c;\n" +
        "  --el-menu-text-color: #acd2c5 !important;\n" +
        "  --el-menu-hover-text-color: #acd2c5 !important;\n" +
        "  --el-menu-bg-color: #314354 !important;\n" +
        "  --el-menu-hover-bg-color: rgb(39, 54, 67) !important;\n" +
        "  --el-menu-active-color: #ffffff !important;\n" +
        "  --el-menu-level: 1;\n" +
        "  --el-aside-width: 220px;\n" +
        "  --el-aside-border: 1px solid #314354;\n" +
        "}\n" +
        "\n" +
        "[data-theme='custom'] .aside-collapse {\n" +
        "  --el-aside-width: 64px;\n" +
        "}",
    appid: "",
    appkey: "",
    sm4key: "",
    pubkey: "",
    projectInfo: DEFAULT_PROJECT_INFO,
    observability: DEFAULT_FRONTEND_OBSERVABILITY_CONFIG,
};

function describeValue(value: unknown) {
    if (Array.isArray(value)) {
        return "array";
    }
    if (value === null) {
        return "null";
    }
    return typeof value;
}

function isPlainObject(value: unknown): value is Record<string, unknown> {
    return typeof value === "object" && value !== null && !Array.isArray(value);
}

function pushIssue(
    issues: RuntimeConfigValidationIssue[],
    path: string,
    expected: string,
    received: unknown
) {
    issues.push({
        path,
        expected,
        received: describeValue(received),
    });
}

function assertOptionalString(
    issues: RuntimeConfigValidationIssue[],
    path: string,
    value: unknown
) {
    if (value !== undefined && typeof value !== "string") {
        pushIssue(issues, path, "string", value);
    }
}

function assertOptionalBoolean(
    issues: RuntimeConfigValidationIssue[],
    path: string,
    value: unknown
) {
    if (value !== undefined && typeof value !== "boolean") {
        pushIssue(issues, path, "boolean", value);
    }
}

function validateProjectInfo(
    issues: RuntimeConfigValidationIssue[],
    value: unknown,
    path = "projectInfo"
) {
    if (value === undefined) {
        return;
    }
    if (!isPlainObject(value)) {
        pushIssue(issues, path, "object", value);
        return;
    }

    assertOptionalString(issues, `${path}.version`, value.version);
    assertOptionalString(issues, `${path}.name`, value.name);
    assertOptionalString(issues, `${path}.copyrightYear`, value.copyrightYear);
    assertOptionalString(issues, `${path}.copyrightCompany`, value.copyrightCompany);
    assertOptionalBoolean(issues, `${path}.default`, value.default);
    assertOptionalString(issues, `${path}.icp`, value.icp);
    assertOptionalBoolean(issues, `${path}.showIcp`, value.showIcp);
    assertOptionalString(issues, `${path}.skin`, value.skin);
    assertOptionalString(issues, `${path}.contactPhone`, value.contactPhone);
    assertOptionalString(issues, `${path}.contactName`, value.contactName);
}

function validateThemes(
    issues: RuntimeConfigValidationIssue[],
    value: unknown,
    path = "themes"
) {
    if (value === undefined) {
        return;
    }
    if (!Array.isArray(value)) {
        pushIssue(issues, path, "array", value);
        return;
    }

    value.forEach((theme, index) => {
        const themePath = `${path}[${index}]`;
        if (!isPlainObject(theme)) {
            pushIssue(issues, themePath, "object", theme);
            return;
        }
        assertOptionalString(issues, `${themePath}.name`, theme.name);
        assertOptionalString(issues, `${themePath}.color`, theme.color);
        assertOptionalString(issues, `${themePath}.label`, theme.label);
    });
}

function validateObservability(
    issues: RuntimeConfigValidationIssue[],
    value: unknown,
    path = "observability"
) {
    if (value === undefined) {
        return;
    }
    if (!isPlainObject(value)) {
        pushIssue(issues, path, "object", value);
        return;
    }

    assertOptionalBoolean(issues, `${path}.enabled`, value.enabled);
    assertOptionalString(issues, `${path}.endpoint`, value.endpoint);
    assertOptionalString(issues, `${path}.appName`, value.appName);
    assertOptionalBoolean(issues, `${path}.capturePageViews`, value.capturePageViews);
    assertOptionalBoolean(issues, `${path}.captureErrors`, value.captureErrors);
    assertOptionalBoolean(issues, `${path}.capturePerformance`, value.capturePerformance);
    assertOptionalBoolean(issues, `${path}.consoleFallback`, value.consoleFallback);
}

export function validateRuntimeConfigInput(
    data: RuntimeConfigInput
): RuntimeConfigValidationIssue[] {
    const issues: RuntimeConfigValidationIssue[] = [];
    const candidate = data as unknown;

    if (!isPlainObject(candidate)) {
        pushIssue(issues, "root", "object", candidate);
        return issues;
    }

    assertOptionalString(issues, "mode", candidate.mode);
    assertOptionalString(issues, "themeTemplate", candidate.themeTemplate);
    assertOptionalString(issues, "appid", candidate.appid);
    assertOptionalString(issues, "appkey", candidate.appkey);
    assertOptionalString(issues, "sm4key", candidate.sm4key);
    assertOptionalString(issues, "pubkey", candidate.pubkey);

    if (candidate.app !== undefined) {
        if (!isPlainObject(candidate.app)) {
            pushIssue(issues, "app", "object", candidate.app);
        } else {
            assertOptionalBoolean(issues, "app.showAI", candidate.app.showAI);
            assertOptionalString(issues, "app.websocket", candidate.app.websocket);
            assertOptionalString(issues, "app.server", candidate.app.server);
            assertOptionalString(issues, "app.ureport", candidate.app.ureport);
        }
    }

    if (candidate.api !== undefined) {
        if (!isPlainObject(candidate.api)) {
            pushIssue(issues, "api", "object", candidate.api);
        } else {
            assertOptionalString(issues, "api.apiServer", candidate.api.apiServer);
        }
    }

    if (candidate.http !== undefined) {
        if (!isPlainObject(candidate.http)) {
            pushIssue(issues, "http", "object", candidate.http);
        } else {
            if (candidate.http.json !== undefined) {
                if (!isPlainObject(candidate.http.json)) {
                    pushIssue(issues, "http.json", "object", candidate.http.json);
                } else if (
                    candidate.http.json.headers !== undefined &&
                    !isPlainObject(candidate.http.json.headers)
                ) {
                    pushIssue(
                        issues,
                        "http.json.headers",
                        "object",
                        candidate.http.json.headers
                    );
                } else if (candidate.http.json.headers?.["Content-Type"] !== undefined) {
                    assertOptionalString(
                        issues,
                        "http.json.headers.Content-Type",
                        candidate.http.json.headers["Content-Type"]
                    );
                }
            }

            if (candidate.http.formData !== undefined) {
                if (!isPlainObject(candidate.http.formData)) {
                    pushIssue(issues, "http.formData", "object", candidate.http.formData);
                } else if (
                    candidate.http.formData.headers !== undefined &&
                    !isPlainObject(candidate.http.formData.headers)
                ) {
                    pushIssue(
                        issues,
                        "http.formData.headers",
                        "object",
                        candidate.http.formData.headers
                    );
                } else if (
                    candidate.http.formData.headers?.["Content-Type"] !== undefined
                ) {
                    assertOptionalString(
                        issues,
                        "http.formData.headers.Content-Type",
                        candidate.http.formData.headers["Content-Type"]
                    );
                }
            }
        }
    }

    validateThemes(issues, candidate.themes);
    validateProjectInfo(issues, candidate.projectInfo);
    validateObservability(issues, candidate.observability);

    return issues;
}

function mergeRuntimeConfig(data: RuntimeConfigInput) {
    CONFIG_DATA.mode = data.mode ?? CONFIG_DATA.mode;
    CONFIG_DATA.app = {
        ...CONFIG_DATA.app,
        ...data.app,
    };
    CONFIG_DATA.api = {
        ...CONFIG_DATA.api,
        ...data.api,
    };
    CONFIG_DATA.http = {
        json: {
            ...CONFIG_DATA.http.json,
            ...data.http?.json,
            headers: {
                ...CONFIG_DATA.http.json.headers,
                ...data.http?.json?.headers,
            },
        },
        formData: {
            ...CONFIG_DATA.http.formData,
            ...data.http?.formData,
            headers: {
                ...CONFIG_DATA.http.formData.headers,
                ...data.http?.formData?.headers,
            },
        },
    };
    CONFIG_DATA.themes = data.themes ?? CONFIG_DATA.themes;
    CONFIG_DATA.themeTemplate = data.themeTemplate ?? CONFIG_DATA.themeTemplate;
    CONFIG_DATA.appid = data.appid ?? CONFIG_DATA.appid;
    CONFIG_DATA.appkey = data.appkey ?? CONFIG_DATA.appkey;
    CONFIG_DATA.sm4key = data.sm4key ?? CONFIG_DATA.sm4key;
    CONFIG_DATA.pubkey = data.pubkey ?? CONFIG_DATA.pubkey;
    CONFIG_DATA.projectInfo = data.projectInfo
        ? {
              ...DEFAULT_PROJECT_INFO,
              ...CONFIG_DATA.projectInfo,
              ...data.projectInfo,
          }
        : {
              ...DEFAULT_PROJECT_INFO,
              ...CONFIG_DATA.projectInfo,
          };
    CONFIG_DATA.observability = {
        ...DEFAULT_FRONTEND_OBSERVABILITY_CONFIG,
        ...CONFIG_DATA.observability,
        ...data.observability,
        appName:
            data.observability?.appName ||
            data.projectInfo?.name ||
            CONFIG_DATA.observability.appName ||
            CONFIG_DATA.projectInfo.name ||
            DEFAULT_PROJECT_INFO.name,
    };
}

export function initConfig(data: RuntimeConfigInput) {
    const issues = validateRuntimeConfigInput(data);
    if (issues.length > 0) {
        const message = issues
            .map(
                (issue) =>
                    `${issue.path} expected ${issue.expected} but received ${issue.received}`
            )
            .join("; ");
        throw new Error(`Invalid runtime config: ${message}`);
    }
    mergeRuntimeConfig(data);
    initHttp(CONFIG_DATA.appid, CONFIG_DATA.api.apiServer);
}

export function isProduction() {
    return CONFIG_DATA.mode === "production";
}

export function getRuntimeConfig() {
    return CONFIG_DATA;
}

export default CONFIG_DATA;
