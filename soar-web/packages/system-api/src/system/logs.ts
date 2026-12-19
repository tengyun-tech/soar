import http from "@soar/http";
import type {ApiResult, PageQuery, PageResult} from "@soar/shared";

export interface LogsRecord {
    id?: number;
    title?: string;
    businessType?: number | string;
    method?: string;
    requestMethod?: string;
    operatorType?: number | string;
    operName?: string;
    deptName?: string;
    operUrl?: string;
    operIp?: string;
    operLocation?: string;
    status?: number | string;
    operTime?: string;
    operParam?: string;
    jsonResult?: string;
    errorMsg?: string;
    processingTime?: number;
    [key: string]: unknown;
}

export interface LogsQueryParams extends PageQuery {
    title?: string;
    businessType?: number | string;
    method?: string;
    requestMethod?: string;
    operatorType?: number | string;
    operName?: string;
    deptName?: string;
    operUrl?: string;
    operIp?: string;
    operLocation?: string;
    status?: number | string;
    orderByColumn?: string;
    isAsc?: string;
}

/**
 * 获取系统用户操作日志列表
 * @returns {*|Promise<any>}
 * @param query
 */
export function getLogsList(query?: LogsQueryParams): Promise<ApiResult<PageResult<LogsRecord>>> {
    return http.get<ApiResult<PageResult<LogsRecord>>>('system/logs/list', {params: query});
}

/**
 * 清空所有操作日志
 * @returns {*|Promise<any>}
 */
export function cleanLogs(): Promise<ApiResult<null>> {
    return http.delete<ApiResult<null>>('system/logs/clean');
}

/**
 * 删除操作日志
 * @returns {*|Promise<any>}
 * @param ids
 */
export function removeLogs(ids: number[]): Promise<ApiResult<null>> {
    return http.delete<ApiResult<null>>('system/logs/remove', {params:{ids}});
}

/**
 * 导出操作日志
 * @returns {*|Promise<any>}
 * @param query
 */
export function exportLogs(query?: LogsQueryParams): Promise<ApiResult<{fileName?: string}>> {
    return http.get<ApiResult<{fileName?: string}>>('system/logs/export', {params: query ?? {}});
}
