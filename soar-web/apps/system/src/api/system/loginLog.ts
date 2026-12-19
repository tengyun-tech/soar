import http from "@soar/http";
import type {ApiResult, PageQuery, PageResult} from "@soar/shared";

export interface LoginLogRecord {
    id?: number;
    userName?: string;
    ipaddr?: string;
    loginLocation?: string;
    browser?: string;
    os?: string;
    status?: string;
    msg?: string;
    loginTime?: string;
    [key: string]: unknown;
}

export interface LoginLogQueryParams extends PageQuery {
    ipaddr?: string;
    userName?: string;
    status?: string;
    orderByColumn?: string;
    isAsc?: string;
}

export interface RemoveLoginLogParams {
    ids: number[];
}

/**
 * 获取系统用户登录日志列表
 * @returns {*|Promise<any>}
 * @param query
 */
export function getLoginLogList(query?: LoginLogQueryParams): Promise<ApiResult<PageResult<LoginLogRecord>>> {
    return http.get<ApiResult<PageResult<LoginLogRecord>>>('system/loginLog/list', {params: query});
}

/**
 * 清空所有登录日志
 * @returns {*|Promise<any>}
 */
export function cleanLoginLog(): Promise<ApiResult<null>> {
    return http.delete<ApiResult<null>>('system/loginLog/clean');
}

/**
 * 删除登录日志
 * @returns {*|Promise<any>}
 * @param query
 */
export function removeLoginLog(query: RemoveLoginLogParams) {
    return http.delete<ApiResult<null>>('system/loginLog/remove', {params: query});
}

/**
 * 导出登录日志
 * @returns {*|Promise<any>}
 * @param query
 */
export function exportLoginLog(query?: LoginLogQueryParams): Promise<ApiResult<{fileName?: string}>> {
    return http.get<ApiResult<{fileName?: string}>>('system/loginLog/export', {params: query ?? {}});
}
