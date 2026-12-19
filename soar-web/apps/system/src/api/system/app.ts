import http from "@soar/http";
import type {ApiResult, PageQuery, PageResult} from "@soar/shared";

export interface SysAppQueryParams extends PageQuery {
    id?: number;
    name?: string;
    appid?: string;
    appkey?: string;
    prikey?: string;
    pubkey?: string;
    platprikey?: string;
    platpubkey?: string;
    validCode?: number;
    type?: string;
    contactUser?: string;
    qrcode?: string;
    aboutUs?: string;
    registerProtocol?: string;
    privacyProtocol?: string;
    contactPhone?: string;
    desp?: string;
    version?: string;
    orderByColumn?: string;
    isAsc?: string;
}

export interface SysAppRecord extends SysAppQueryParams {
    name: string;
    createdAt?: string;
    [key: string]: unknown;
}

export interface RemoveSysAppParams {
    ids: number[];
}

/**
 * 获取应用程序列表
 * @returns {*|Promise<any>}
 * @param query
 */
export function getSysAppList(query?: SysAppQueryParams) {
    return http.get<ApiResult<PageResult<SysAppRecord>>>('system/app/list', {params: query});
}


/**
 * 删除应用程序
 * @returns {*|Promise<any>}
 * @param query
 */
export function removeSysApp(query: RemoveSysAppParams) {
    return http.delete<ApiResult<null>>('system/app/remove', {params: query});
}

/**
 * 修改应用程序
 * @returns {*|Promise<any>}
 * @param app
 */
export function updateSysApp(app: SysAppRecord) {
    return http.put<ApiResult<null>>('system/app/edit', app);
}

/**
 * 新增应用程序
 * @returns {*|Promise<any>}
 * @param app
 */
export function addSysApp(app: SysAppRecord) {
    return http.post<ApiResult<null>>("system/app/add", app);
}
