import Axios, {
    type AxiosRequestConfig,
    type AxiosResponse,
    type InternalAxiosRequestConfig,
} from "axios";
import Qs from "qs";
import {toInt} from "./number";

export type {AxiosRequestConfig, AxiosResponse};

export interface HttpClient {
    <T = any>(config: AxiosRequestConfig): Promise<T>;
    baseUrl(): string;
    get<T = any>(url: string, data?: any, config?: any): Promise<T>;
    delete<T = any>(url: string, data?: any, config?: any): Promise<T>;
    post<T = any>(url: string, data?: any, config?: AxiosRequestConfig<any>): Promise<T>;
    postJson<T = any>(url: string, data?: any, config?: any): Promise<T>;
    put<T = any>(url: string, data?: any, config?: AxiosRequestConfig<any>): Promise<T>;
    download(url: string, data?: any, config?: any): Promise<Blob>;
    defaults: typeof service.defaults;
    interceptors: typeof service.interceptors;
    getUri(config?: AxiosRequestConfig<any>): string;
    request<T = any>(config: AxiosRequestConfig<any>): Promise<T>;
    head<T = any>(url: string, config?: AxiosRequestConfig<any>): Promise<T>;
    options<T = any>(url: string, config?: AxiosRequestConfig<any>): Promise<T>;
    patch<T = any>(url: string, data?: any, config?: AxiosRequestConfig<any>): Promise<T>;
    postForm<T = any>(url: string, data?: any, config?: AxiosRequestConfig<any>): Promise<T>;
    putForm<T = any>(url: string, data?: any, config?: AxiosRequestConfig<any>): Promise<T>;
    patchForm<T = any>(url: string, data?: any, config?: AxiosRequestConfig<any>): Promise<T>;
}

type HttpRequestMethod =
    | "get"
    | "delete"
    | "post"
    | "put"
    | "patch"
    | "head"
    | "options"
    | "postForm"
    | "putForm"
    | "patchForm"
    | "postJson";

export type LoadingInstance = {
    close?: () => void;
} | void;

export type HttpNotifier = {
    error?: (msg: string) => void;
    warning?: (msg: string) => void;
    success?: (msg: string) => void;
    info?: (msg: string) => void;
    confirm?: (msg: string, title?: string, options?: any) => Promise<unknown>;
    notice?: (msg: string, title?: string, duration?: number) => void;
};

export type HttpUiAdapter = {
    notifier?: HttpNotifier;
    openLoading?: () => LoadingInstance;
    shouldOpenLoading?: (config: InternalAxiosRequestConfig<any>) => boolean;
};

export type HttpRuntimeAdapter = {
    getToken?: () => string;
} & HttpUiAdapter;

type HttpSingletonState = {
    appid: string;
    baseUrl: string;
    loadingCnt: number;
    loadingInstance: LoadingInstance;
    service: ReturnType<typeof Axios.create>;
    interceptorsBound: boolean;
};

const HTTP_SINGLETON_KEY = "__AMI_HTTP_SINGLETON__";
const globalScope = globalThis as typeof globalThis & {
    [HTTP_SINGLETON_KEY]?: HttpSingletonState;
};

const runtimeAdapter: Required<HttpRuntimeAdapter> = {
    getToken: () => "",
    notifier: {},
    openLoading: () => undefined,
    shouldOpenLoading: (config) => {
        return (
            !window.isTableLoading &&
            (!config.params ||
                config.params.loading === undefined ||
                config.params.loading === true)
        );
    },
};

function createService(appid: string, baseUrl: string) {
    return Axios.create({
        headers: {"Content-Type": "application/x-www-form-urlencoded", appid},
        baseURL: baseUrl,
        timeout: 20000,
        paramsSerializer: {
            serialize: (params: Record<string, unknown>) =>
                Qs.stringify(params, {arrayFormat: "repeat"}),
        },
        params: {},
        transformRequest: [
            function (this: {headers: Record<string, string>}, params: any) {
                if (params instanceof FormData) {
                    return params;
                }
                if (params && params.json) {
                    delete params.json;
                    return JSON.stringify(params);
                }
                if (this.headers["Content-Type"] === "application/json") {
                    return JSON.stringify(params);
                }
                return Qs.stringify(params, {arrayFormat: "repeat"});
            },
        ],
    });
}

const state =
    globalScope[HTTP_SINGLETON_KEY] ||
    (globalScope[HTTP_SINGLETON_KEY] = {
        appid: "",
        baseUrl: "",
        loadingCnt: 0,
        loadingInstance: undefined,
        service: createService("", ""),
        interceptorsBound: false,
    });

function needShowMsg(response: AxiosResponse<any>) {
    return (
        !response.config.params ||
        (response.config.params &&
            (response.config.params.isShowMsg === undefined ||
                response.config.params.isShowMsg === true))
    );
}

export function configureHttpClient(adapter: HttpRuntimeAdapter) {
    if (adapter.getToken) {
        runtimeAdapter.getToken = adapter.getToken;
    }
    if (adapter.notifier) {
        runtimeAdapter.notifier = adapter.notifier;
    }
    if (adapter.openLoading) {
        runtimeAdapter.openLoading = adapter.openLoading;
    }
    if (adapter.shouldOpenLoading) {
        runtimeAdapter.shouldOpenLoading = adapter.shouldOpenLoading;
    }
}

export function init(appid: string, baseUrl: string) {
    state.appid = appid;
    state.baseUrl = baseUrl;
    state.service.defaults.headers.appid = appid;
    state.service.defaults.baseURL = baseUrl;
}

const service = state.service;

if (!state.interceptorsBound) {
    service.interceptors.request.use(
        (config: InternalAxiosRequestConfig<any>) => {
            if (runtimeAdapter.shouldOpenLoading(config)) {
                state.loadingInstance = runtimeAdapter.openLoading();
            }
            state.loadingCnt++;
            if (config.method === "post" && config.data && !!config.data.params) {
                config.data = config.data.params;
            }
            const requestPath = config.url?.split("?")[0] || "";
            const isLoginRequest = requestPath === "/login" || requestPath.endsWith("/api/login");
            const token = runtimeAdapter.getToken();
            if (isLoginRequest) {
                // A stale bearer token must never prevent a fresh login attempt.
                delete config.headers.Authorization;
            } else if (token) {
                config.headers.Authorization = `Bearer ${token}`;
            }
            return config;
        },
        (err: any) => {
            state.loadingCnt--;
            return Promise.reject(err);
        },
    );

    service.interceptors.response.use(
        (response: AxiosResponse) => {
            state.loadingCnt--;
            if (state.loadingInstance && state.loadingCnt <= 0) {
                state.loadingInstance.close?.();
                state.loadingCnt = 0;
            }
            const _needShowMsg = needShowMsg(response);
            if (response.status === 200) {
                if (response.data) {
                    const data = response.data;
                    if (typeof data.code !== "undefined") {
                        if (toInt(data.code) === 0) {
                            return Promise.resolve(data);
                        }
                        if (toInt(data.code) === 401) {
                            return process401();
                        }
                        if (toInt(data.code) === 403) {
                            if (_needShowMsg) {
                                runtimeAdapter.notifier.error?.("拒绝访问");
                            }
                        } else {
                            if (_needShowMsg) {
                                runtimeAdapter.notifier.error?.(
                                    data.msg || `未知异常，异常代码：${data.code}`,
                                );
                            }
                        }
                        if (_needShowMsg) {
                            data.done = true;
                        }
                        return Promise.reject(data);
                    }
                    return Promise.resolve(response);
                }
                return Promise.resolve(response);
            }
            if (_needShowMsg && response.data && response.data.msg) {
                runtimeAdapter.notifier.error?.(response.data.msg);
            }
            return Promise.reject(response);
        },
        (err: any) => {
            state.loadingCnt--;
            if (state.loadingInstance && state.loadingCnt <= 0) {
                state.loadingInstance.close?.();
                state.loadingCnt = 0;
            }

            let errMsg = "";
            if (err && err.response && err.response.status) {
                switch (err.response.status) {
                    case 400:
                        if (err.response.data && err.response.data.msg === "参数错误") {
                            const msg: string[] = [];
                            if (err.response.data.data) {
                                for (let i = 0; i < err.response.data.data.length; i++) {
                                    msg.push(err.response.data.data[i].message);
                                }
                            }
                            errMsg = msg.join(",");
                            break;
                        }
                        return Promise.reject(err.response);
                    case 401:
                        return process401(err.response);
                    case 403:
                        errMsg = "拒绝访问";
                        break;
                    case 404:
                        errMsg = `访问地址不存在[${err.request.responseURL}]`;
                        break;
                    case 408:
                        errMsg = "请求超时";
                        break;
                    case 500:
                        errMsg = err.response.data?.msg || "服务器内部错误";
                        break;
                    case 501:
                        errMsg = "服务未实现";
                        break;
                    case 502:
                        errMsg = "网关错误";
                        break;
                    case 503:
                        errMsg = "服务不可用";
                        break;
                    case 504:
                        errMsg = "网关超时";
                        break;
                    case 505:
                        errMsg = "HTTP版本不受支持";
                        break;
                    default:
                        errMsg = err.response.data.msg;
                        break;
                }
            } else {
                errMsg = err.code === "ECONNABORTED" ? "请求超时" : err.message;
            }
            if (
                (err &&
                    err.response &&
                    err.response.config &&
                    (!err.response.config.params ||
                        err.response.config.params.isShowErrorMsg !== false)) ||
                err.code === "ECONNABORTED"
            ) {
                runtimeAdapter.notifier.error?.(errMsg);
                if (!err.response) {
                    err.response = {};
                }
                err.response.done = true;
            }
            return Promise.reject(err);
        },
    );

    state.interceptorsBound = true;
}

function process401(response?: AxiosResponse) {
    return Promise.reject({
        ...response,
        status: 401,
        isAuthError: true,
        message: "未授权，请重新登录",
    });
}

function buildConfig(data: {[x: string]: any; params: any}, config: any) {
    if (!!data && !!data.params) {
        const {params, ...conf} = data;
        data = params;
        config = Object.assign(conf || {}, config || {});
    }
    return {...config, params: data};
}

function http<T = any>(config: AxiosRequestConfig): Promise<T> {
    const {method, url, params, ...options} = config as AxiosRequestConfig & {
        method: HttpRequestMethod;
        url: string;
        params?: any;
    };
    return (http as HttpClient)[method](url, params, options) as Promise<T>;
}

(http as HttpClient).baseUrl = function () {
    return state.baseUrl;
};
(http as HttpClient).get = function <T = any>(url: string, data?: any, config?: any): Promise<T> {
    return service.get(url, buildConfig(data, config)) as unknown as Promise<T>;
};
(http as HttpClient).delete = function <T = any>(url: string, data?: any, config?: any): Promise<T> {
    return service.delete(url, buildConfig(data, config)) as unknown as Promise<T>;
};
(http as HttpClient).post = function <T = any>(
    url: string,
    data?: any,
    config?: AxiosRequestConfig<any>
): Promise<T> {
    return service.post(url, data, config) as unknown as Promise<T>;
};
(http as HttpClient).postJson = function <T = any>(url: string, data?: any, config?: any): Promise<T> {
    let _config = {headers: {"Content-Type": "application/json"}};
    if (config) {
        _config = Object.assign(_config, config);
    }
    return service.post(url, data, _config) as unknown as Promise<T>;
};
(http as HttpClient).put = function <T = any>(
    url: string,
    data?: any,
    config?: AxiosRequestConfig<any>
): Promise<T> {
    return service.put(url, data, config) as unknown as Promise<T>;
};
(http as HttpClient).download = function (url: string, data?: any, config?: any): Promise<Blob> {
    return service.get(url, {
        ...buildConfig(data, config),
        responseType: "blob",
    }) as unknown as Promise<Blob>;
};
(http as HttpClient).defaults = service.defaults;
(http as HttpClient).interceptors = service.interceptors;
(http as HttpClient).getUri = function (config?: AxiosRequestConfig<any>) {
    return service.getUri(config);
};
(http as HttpClient).request = function <T = any>(config: AxiosRequestConfig<any>): Promise<T> {
    return service.request(config) as unknown as Promise<T>;
};
(http as HttpClient).head = function <T = any>(url: string, config?: AxiosRequestConfig<any>): Promise<T> {
    return service.head(url, config) as unknown as Promise<T>;
};
(http as HttpClient).options = function <T = any>(url: string, config?: AxiosRequestConfig<any>): Promise<T> {
    return service.options(url, config) as unknown as Promise<T>;
};
(http as HttpClient).patch = function <T = any>(
    url: string,
    data?: any,
    config?: AxiosRequestConfig<any>
): Promise<T> {
    return service.patch(url, data, config) as unknown as Promise<T>;
};
(http as HttpClient).postForm = function <T = any>(
    url: string,
    data?: any,
    config?: AxiosRequestConfig<any>
): Promise<T> {
    return service.postForm(url, data, config) as unknown as Promise<T>;
};
(http as HttpClient).putForm = function <T = any>(
    url: string,
    data?: any,
    config?: AxiosRequestConfig<any>
): Promise<T> {
    return service.putForm(url, data, config) as unknown as Promise<T>;
};
(http as HttpClient).patchForm = function <T = any>(
    url: string,
    data?: any,
    config?: AxiosRequestConfig<any>
): Promise<T> {
    return service.patchForm(url, data, config) as unknown as Promise<T>;
};
export default http as HttpClient;
