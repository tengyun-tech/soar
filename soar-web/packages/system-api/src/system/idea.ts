import http from "@soar/http";
import type {ApiResult, PageQuery, PageResult} from "@soar/shared";

export interface IdeaQueryParams extends PageQuery {
    type?: string;
    content?: string;
    contact?: string;
    status?: number;
}

export interface IdeaRecord {
    id?: number | null;
    type?: string;
    content?: string;
    contact?: string;
    img?: string;
    status?: number | boolean;
    remark?: string;
    createdAt?: string;
    [key: string]: unknown;
}

export interface ReplyIdeaPayload {
    ideaId: number | null;
    content: string;
    replyTo: number | string;
}

export interface IdeaReplyRecord {
    createdBy: string;
    createByName: string;
    createdAt: string;
    content: string;
    replyTo?: string;
    [key: string]: unknown;
}

/**
 * 获取系统意见建议列表
 * @returns {*|Promise<any>}
 * @param query
 */
export function getIdeaList(query?: IdeaQueryParams) {
    return http.get<ApiResult<PageResult<IdeaRecord>>>('system/idea/list', {params: query});
}

/**
 * 根据ID获取系统意见建议
 * @param id
 * @returns {*|Promise<any>}
 */
export function byidIdea(id: number | string) {
    return http.get<ApiResult<IdeaRecord>>('system/idea/byid', {params: {id}});
}

/**
 * 删除系统意见建议
 * @param ids
 * @returns {*|Promise<any>}
 */
export function removeIdea(ids: Array<number | string>) {
    return http.delete<ApiResult<null>>('system/idea/remove', {params: {ids}});
}

/**
 * 修改系统意见建议
 * @returns {*|Promise<any>}
 * @param idea
 */
export function updateIdea(idea: IdeaRecord) {
    return http.put<ApiResult<null>>('system/idea/edit', idea);
}

/**
 * 新增系统意见建议
 * @returns {*|Promise<any>}
 * @param idea
 */
export function addIdea(idea: IdeaRecord) {
    return http.post<ApiResult<null>>("system/idea/add", idea);
}

/**
 * 回复
 * @param reply
 */
export function replyIdea(reply: ReplyIdeaPayload){
    return http.post<ApiResult<null>>("system/idea/reply", reply);
}

/**
 * 获取回复列表
 * @param ideaId
 */
export function getReplylist(ideaId: number | string){
    return http.get<ApiResult<IdeaReplyRecord[]>>("system/idea/replylist", {params: {ideaId}});
}
