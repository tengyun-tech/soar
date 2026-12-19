import { type AxiosRequestConfig, type AxiosResponse, type InternalAxiosRequestConfig } from "axios";
export type { AxiosRequestConfig, AxiosResponse };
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
export declare function configureHttpClient(adapter: HttpRuntimeAdapter): void;
export declare function init(appid: string, baseUrl: string): void;
declare function http(config: AxiosRequestConfig): any;
declare namespace http {
    export var baseUrl: () => string;
    export var get: (url: string, data?: any, config?: any) => Promise<AxiosResponse<any, any, {}>>;
    var _a: (url: string, data?: any, config?: any) => Promise<AxiosResponse<any, any, {}>>;
    export var post: (url: string, data?: any, config?: AxiosRequestConfig<any>) => Promise<AxiosResponse<any, any, {}>>;
    export var postJson: (url: string, data?: any, config?: any) => Promise<AxiosResponse<any, any, {}>>;
    export var put: (url: string, data?: any, config?: AxiosRequestConfig<any>) => Promise<AxiosResponse<any, any, {}>>;
    export var download: (url: string, data?: any, config?: any) => Promise<AxiosResponse<any, any, {}>>;
    export var defaults: Omit<import("axios").AxiosDefaults<any>, "headers"> & {
        headers: import("axios").HeadersDefaults & {
            [key: string]: import("axios").AxiosHeaderValue;
        };
    };
    export var interceptors: {
        request: import("axios").AxiosInterceptorManager<InternalAxiosRequestConfig>;
        response: import("axios").AxiosInterceptorManager<AxiosResponse>;
    };
    export var getUri: (config?: AxiosRequestConfig<any>) => string;
    export var request: (config: AxiosRequestConfig<any>) => Promise<AxiosResponse<any, any, {}>>;
    export var head: (url: string, config?: AxiosRequestConfig<any>) => Promise<AxiosResponse<any, any, {}>>;
    export var options: (url: string, config?: AxiosRequestConfig<any>) => Promise<AxiosResponse<any, any, {}>>;
    export var patch: (url: string, data?: any, config?: AxiosRequestConfig<any>) => Promise<AxiosResponse<any, any, {}>>;
    export var postForm: (url: string, data?: any, config?: AxiosRequestConfig<any>) => Promise<AxiosResponse<any, any, {}>>;
    export var putForm: (url: string, data?: any, config?: AxiosRequestConfig<any>) => Promise<AxiosResponse<any, any, {}>>;
    export var patchForm: (url: string, data?: any, config?: AxiosRequestConfig<any>) => Promise<AxiosResponse<any, any, {}>>;
    export { _a as delete };
}
export type HttpClient = typeof http;
declare const _default: HttpClient;
export default _default;
//# sourceMappingURL=index.d.ts.map