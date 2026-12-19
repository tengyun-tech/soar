import http from "@soar/http";
import type {ApiResult, PageQuery, PageResult} from "@soar/shared";

export interface NewsRecord {
    id?: number;
    cover?: string;
    title?: string;
    description?: string;
    content?: string;
    viewCnt?: number | string;
    author?: string;
    createdAt?: string;
    updatedAt?: string;
    createByName?: string;
    updateByName?: string;
    [key: string]: unknown;
}

export interface NewsQueryParams extends PageQuery {
    title?: string;
    description?: string;
    author?: string;
}

export interface RemoveNewsParams {
    ids: Array<number | string>;
}

/**
 * 获取系统新闻列表
 * @param params
 * @returns {*|Promise<any>}
 */
export function getNewsList(params?: NewsQueryParams) {
    return http.post<ApiResult<PageResult<NewsRecord>>>('system/news/list', {params});
}

/**
 * 根据ID查询新闻详情
 * @param id
 */
export function getNewsById(id: number | string){
    return http.get<ApiResult<NewsRecord>>('system/news/byid', {params: {id}});
}

export function getNewest(size?: number){
    return http.get<ApiResult<NewsRecord[]>>('system/news/newest', {params: {num: size}});
}

/**
 * 删除系统新闻
 * @param params
 * @returns {*|Promise<any>}
 */
export function removeNews(params: RemoveNewsParams) {
    return http.delete<ApiResult<null>>('system/news/remove', {params});
}

/**
 * 修改系统新闻
 * @param params
 * @returns {*|Promise<any>}
 */
export function updateNews(params: NewsRecord) {
    return http.put<ApiResult<null>>('system/news/edit', params);
}

/**
 * 新增系统新闻
 * @param params
 * @returns {*|Promise<any>}
 */
export function addNews(params: NewsRecord) {
    return http.post<ApiResult<null>>("system/news/add", params);
}

export function readNews(id: number | string) {
    return http.post<ApiResult<NewsRecord>>("system/news/read", {id});
}
