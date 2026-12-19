import http from "@soar/http";
import type {ApiResult, PageQuery, PageResult} from "@soar/shared";

export interface JobLogRecord {
    id?: number;
    jobName?: string;
    jobGroup?: string;
    invokeTarget?: string;
    jobMessage?: string;
    status?: string;
    createdAt?: string;
    [key: string]: unknown;
}

export interface JobLogQueryParams extends PageQuery {
    id?: number;
    jobName?: string;
    jobGroup?: string;
    invokeTarget?: string;
    jobMessage?: string;
    status?: string;
    orderByColumn?: string;
    isAsc?: string;
}

export interface RemoveJobLogParams {
    ids: number[];
}

/**
 * 获取调度日志列表
 * @returns {*|Promise<any>}
 * @param query
 */
export function getJobLogList(query?: JobLogQueryParams): Promise<ApiResult<PageResult<JobLogRecord>>> {
    return http.get<ApiResult<PageResult<JobLogRecord>>>('monitor/jobLog/list', {params: query});
}


/**
 * 删除任务调度日志
 * @returns {*|Promise<any>}
 * @param query
 */
export function removeJobLog(query: RemoveJobLogParams) {
    return http.delete<ApiResult<null>>('monitor/jobLog/remove', {params: query});
}

/**
 * 清空所有任务日志
 * @returns {*|Promise<any>}
 */
export function cleanJobLogs(): Promise<ApiResult<null>> {
    return http.delete<ApiResult<null>>('monitor/jobLog/clean');
}

/**
 * 导出任务调度日志信息
 * @returns {*|Promise<any>}
 * @param query
 */
export function exportJobLog(query?: JobLogQueryParams): Promise<ApiResult<{fileName?: string}>> {
    return http.get<ApiResult<{fileName?: string}>>('monitor/jobLog/export', {params: query ?? {}});
}
