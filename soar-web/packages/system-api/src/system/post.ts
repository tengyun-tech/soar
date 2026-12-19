import http from "@soar/http";
import type {ApiResult, PageQuery, PageResult} from "@soar/shared";

const formConfig = {headers: {"Content-Type": "application/x-www-form-urlencoded"}};

export interface PostQueryParams extends PageQuery {
    postCode?: string;
    postName?: string;
    postSort?: string;
    status?: string | number;
    orderByColumn?: string;
    isAsc?: string;
}

export interface PostRecord {
    id?: number;
    postCode: string;
    postName: string;
    postSort: string;
    status: string | number;
    remark?: string;
    createdAt?: string;
    [key: string]: unknown;
}

export interface RemovePostParams {
    ids: string | number[];
}

export interface CheckPostNameUniqueParams {
    id?: number | null;
    postName: string;
}

export interface CheckPostCodeUniqueParams {
    id?: number | null;
    postCode: string;
}

/**
 * 获取系统岗位列表
 * @returns {*|Promise<any>}
 * @param query
 */
export function getPostList(query: PostQueryParams) {
    return http.get<ApiResult<PageResult<PostRecord>>>('system/post/list', {params: query});
}

/**
 * 删除岗位信息
 * @returns {*|Promise<any>}
 * @param query
 */
export function removePost(query: RemovePostParams) {
    return http.delete<ApiResult<null>>('system/post/remove', {params: query});
}


/**
 * 保存新增岗位信息
 * @returns {*|Promise<any>}
 * @param post
 */
export function addPost(post: PostRecord) {
    return http.post<ApiResult<null>>('system/post/add', post, formConfig);
}

/**
 * 保存修改岗位信息
 * @returns {*|Promise<any>}
 * @param post
 */
export function updatePost(post: PostRecord) {
    return http.put<ApiResult<null>>('system/post/edit', post, formConfig);
}

/**
 * 导出岗位信息
 * @returns {*|Promise<any>}
 * @param query
 */
export function exportPost(query?: PostQueryParams) {
    return http.get<ApiResult<{fileName?: string}>>('system/post/export', {params: query});
}


/**
 * 验证岗位名称是否唯一
 * @param params
 * @returns {*|Promise<any>}
 */
export function checkPostNameUnique(params: CheckPostNameUniqueParams) {
    return http.post<ApiResult<boolean>>('system/post/checkPostNameUnique', {...params, loading: false});
}

/**
 * 验证岗位编码是否唯一
 * @param params
 * @returns {*|Promise<any>}
 */
export function checkPostCodeUnique(params: CheckPostCodeUniqueParams) {
    return http.post<ApiResult<boolean>>('system/post/checkPostCodeUnique', {...params, loading: false});
}
