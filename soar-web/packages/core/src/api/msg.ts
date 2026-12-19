import http from "@soar/http";
import type {ApiResult, PageQuery, PageResult} from "@soar/shared";

export interface MsgListQueryParams extends PageQuery {
    msgId?: string;
    groupId?: number | string;
    type?: string;
    sender?: string;
    receiver?: string;
    content?: string;
    readed?: number | string;
}

export interface MsgRecord {
    id?: number | string;
    msgId?: string;
    groupId?: number | string;
    type?: string;
    sender?: string | number | null;
    senderName?: string;
    receiver?: string;
    receiverName?: string;
    content?: string;
    replyTo?: string | number | null;
    atUser?: string | number | null;
    readed?: number | string;
    createdAt?: string;
    [key: string]: unknown;
}

export interface RemoveMsgParams {
    ids: Array<number | string>;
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
    id: number | string;
}

/**
 * 获取系统消息列表
 * @param params
 * @returns {*|Promise<any>}
 */
export function getMsgList(params?: MsgListQueryParams) {
    return http.get<ApiResult<PageResult<MsgRecord>>>('system/msg/list', {params});
}

/**
 * 查询未读消息
 */
export function getUnreadMsg() {
    return http.get<ApiResult<PageResult<MsgRecord>>>('system/msg/unread');
}

/**
 * 根据ID获取系统消息
 * @param id
 * @returns {*|Promise<any>}
 */
export function byidMsg(id: number | string) {
    return http.get<ApiResult<MsgRecord>>('system/msg/byid', {id});
}

/**
 * 删除系统消息
 * @param ids
 * @returns {*|Promise<any>}
 */
export function removeMsg(ids: RemoveMsgParams["ids"]) {
    return http.delete<ApiResult<null>>('system/msg/remove', {ids});
}

/**
 * 发送系统消息
 * @param data
 * @returns {*|Promise<any>}
 */
export function sendMsg(data: SendMsgPayload) {
    return http.post<ApiResult<null>>("system/msg/send", data);
}

/**
 * 阅读消息
 * @param data
 */
export function readMsg(data: ReadMsgPayload){
    return http.post<ApiResult<null>>("system/msg/read", data);
}

/**
 * 阅读全部消息
 */
export function readAllMsg(){
    return http.post<ApiResult<null>>("system/msg/readall");
}
