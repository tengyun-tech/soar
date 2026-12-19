import http from "@soar/http";
import type {ApiResult, FlexiblePageResult, PageQuery} from "@soar/shared/protocols";

export interface OnlineQueryParams extends PageQuery {
    ipaddr?: string;
    userName?: string;
}

export interface OnlineUserRecord {
    sessionId: string;
    loginName: string;
    deptName?: string;
    ipaddr?: string;
    loginLocation?: string;
    browser?: string;
    os?: string;
    lastAccessTime?: string;
    userId?: number | string;
    [key: string]: unknown;
}

/**
 * 获取在线用户列表
 * @returns {*|Promise<any>}
 * @param query
 */
export function getOnlineList(query?: OnlineQueryParams) {
    return http.get<ApiResult<FlexiblePageResult<OnlineUserRecord>>>('monitor/online/list', {params: query});
}

/**
 * 强制退出用户
 * @param sessionId
 */
export function forceLogout(sessionId: string) {
    return http.delete<ApiResult<null>>('monitor/online/' + sessionId);
}
