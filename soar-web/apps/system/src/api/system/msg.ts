import http from "@soar/http";
import type {ApiResult, PageQuery, PageResult} from "@soar/shared";

export interface MsgQueryParams extends PageQuery {
    msgId?: string;
    groupId?: number;
    type?: string;
    sender?: string;
    receiver?: string;
    content?: string;
    readed?: number;
}

export interface MsgRecord {
    id?: number;
    msgId?: string;
    groupId?: number;
    type?: string;
    sender?: string | number | null;
    senderName?: string;
    receiver?: string;
    receiverName?: string;
    content?: string;
    replyTo?: string | number | null;
    atUser?: string | number | null;
    readed?: string | number;
    [key: string]: unknown;
}

export interface SendMsgPayload {
    receiver: string[] | string;
    content: string;
    msgId?: string;
    groupId?: string | number;
    type?: string;
    sender?: string | number | null;
    replyTo?: string | number | null;
    atUser?: string | number | null;
    readed?: string | number;
}

export interface ReadMsgPayload {
    id: number;
}

/**
 * 获取系统消息列表
 * @returns {*|Promise<any>}
 * @param query
 */
export function getMsgList(query?: MsgQueryParams) {
    return http.get<ApiResult<PageResult<MsgRecord>>>('system/msg/list', {params: query});
}

/**
 * 查询未读消息
 * @param params
 */
export function getUnreadMsg() {
    return http.get<ApiResult<number>>('system/msg/unread');
}

/**
 * 根据ID获取系统消息
 * @param id
 * @returns {*|Promise<any>}
 */
export function byidMsg(id: number) {
    return http.get<ApiResult<MsgRecord>>('system/msg/byid', {id});
}

/**
 * 删除系统消息
 * @param ids
 * @returns {*|Promise<any>}
 */
export function removeMsg(ids: number[]) {
    return http.delete<ApiResult<null>>('system/msg/remove', {ids});
}

/**
 * 发送系统消息
 * @returns {*|Promise<any>}
 * @param message
 */
export function sendMsg(message: SendMsgPayload) {
    return http.post<ApiResult<null>>("system/msg/send", message);
}

/**
 * 阅读消息
 * @param message
 */
export function readMsg(message: ReadMsgPayload) {
    return http.post<ApiResult<null>>("system/msg/read", message);
}

/**
 * 阅读全部消息
 */
export function readAllMsg() {
    return http.post<ApiResult<null>>("system/msg/readall");
}
