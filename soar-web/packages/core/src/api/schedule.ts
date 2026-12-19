import http from "@soar/http";
import type {ApiResult} from "@soar/shared";

export interface ScheduleCalendarQuery {
    yearMonth: string;
}

export interface SchedulePayload {
    id?: number | string;
    taskId?: string;
    title?: string;
    content?: string;
    state?: string;
    url?: string;
    priority?: string;
    startDate?: string;
    endDate?: string;
    createByName?: string;
    updateByName?: string;
    checked?: boolean;
    [key: string]: unknown;
}

export type ScheduleCalendarResult = Record<string, SchedulePayload[]>;

export function getCalendarTaskInfo(params: ScheduleCalendarQuery) {
    return http.get<ApiResult<ScheduleCalendarResult>>("/system/schedule/getCalendar", {
        params,
    });
}

export function getTaskInfoById(id: number | string) {
    return http.get<ApiResult<SchedulePayload>>("/system/schedule/byid", {id});
}

export function createTaskInfo(data: SchedulePayload) {
    return http.post<ApiResult<null>>("/system/schedule/add", data);
}

export function updateTaskInfo(data: SchedulePayload) {
    return http.put<ApiResult<null>>("/system/schedule/edit", data);
}

export function finishTaskInfo(ids: Array<number | string>) {
    return http.put<ApiResult<null>>("/system/schedule/finish", {ids});
}

export function deleteTaskInfo(ids: Array<number | string>) {
    return http.delete<ApiResult<null>>("/system/schedule/remove", {ids});
}
