import http from "@soar/http";
import type {ApiResult, PageQuery, PageResult} from "@soar/shared";

export interface JobQueryParams extends PageQuery {
    id?: number | string | null;
    jobName?: string;
    jobGroup?: string;
    invokeTarget?: string;
    cronExpression?: string;
    misfirePolicy?: string;
    concurrent?: string;
    status?: string;
    orderByColumn?: string;
    isAsc?: string;
}

export interface JobRecord {
    id?: number | string | null;
    jobName?: string;
    jobGroup?: string;
    invokeTarget: string;
    cronExpression: string;
    misfirePolicy?: string;
    concurrent?: string;
    status?: string;
    remark?: string;
    createdAt?: string;
    [key: string]: unknown;
}

export interface JobIdParams {
    id: number | string | null;
    jobGroup?: string;
}

export interface RemoveJobParams {
    ids: number[];
}

export interface CheckCronExpressionParams {
    cronExpression: string;
}


/**
 * 获取调度任务列表
 * @returns {*|Promise<any>}
 * @param query
 */
export function getJobList(query?: JobQueryParams) {
    return http.get<ApiResult<PageResult<JobRecord>>>('monitor/job/list', {params: query});
}


/**
 * 删除任务调度信息
 * @returns {*|Promise<any>}
 * @param query
 */
export function removeJob(query: RemoveJobParams) {
    return http.delete<ApiResult<null>>('monitor/job/remove', {params: query});
}


/**
 * 保存任务调度信息
 * @returns {*|Promise<any>}
 * @param job
 */
export function addJob(job: JobRecord) {
    return http.post<ApiResult<null>>('monitor/job/add', job);
}


/**
 * 保存修改用户信息
 * @returns {*|Promise<any>}
 * @param job
 */
export function updateJob(job: JobRecord) {
    return http.put<ApiResult<null>>('monitor/job/edit', job);
}


/**
 * 任务调度状态修改
 * @returns {*|Promise<any>}
 * @param job
 */
export function changeStatusJob(job: Pick<JobRecord, 'id' | 'status'>) {
    return http.put<ApiResult<null>>('monitor/job/changeStatus', job);
}


/**
 * 任务调度立即执行一次
 * @returns {*|Promise<any>}
 * @param job
 */
export function runJob(job: JobIdParams) {
    return http.post<ApiResult<null>>('monitor/job/run', job);
}

/**
 * 校验cron表达式是否有效
 * @param params
 * @returns {*|Promise<any>}
 */
export function checkCronExpressionIsValid(params: CheckCronExpressionParams) {
    return http.get<ApiResult<boolean>>('monitor/job/checkCronExpressionIsValid', {params: {...params, loading: false}});
}

/**
 * 导出任务调度信息
 * @returns {*|Promise<any>}
 * @param query
 */
export function exportJob(query?: JobQueryParams) {
    return http.get<ApiResult<{fileName?: string}>>('monitor/job/export', {params: query ?? {}});
}
