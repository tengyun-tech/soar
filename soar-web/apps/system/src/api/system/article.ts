import http from "@soar/http";
import type {ApiResult, PageQuery} from "@soar/shared";

export interface ArticleQueryParams extends PageQuery {
    type?: number;
    topic?: string;
    topicTitle?: string;
    title?: string;
}

export interface ArticleRecord {
    id?: number | null;
    topic?: string;
    pid?: number | null;
    topicTitle?: string;
    type?: number | string;
    title?: string;
    content?: string;
    children?: ArticleRecord[];
    remark?: string;
    createdAt?: string;
    [key: string]: unknown;
}

export interface ArticleTopicOption {
    value?: string | number;
    label: string;
    [key: string]: unknown;
}

/**
 * 获取文章发布列表
 * @returns {*|Promise<any>}
 * @param query
 */
export function getArticleList(query?: ArticleQueryParams) {
    return http.get<ApiResult<ArticleRecord[]>>('system/article/list', {params: query});
}

/**
 * 获取文章发布列表树形结构
 * @param query
 */
export function getArticleTree(query?: ArticleQueryParams) {
    return http.get<ApiResult<ArticleRecord[]>>('system/article/tree', {params: query});
}

/**
 * 获取目录树
 */
export function getCatalog(){
    return http.get<ApiResult<ArticleRecord[]>>("system/article/catalog");
}

/**
 * 获取主题列表
 */
export function getTopics(){
    return http.get<ApiResult<ArticleTopicOption[]>>("system/article/topics");
}

/**
 * 根据ID获取文章发布
 * @param id
 * @returns {*|Promise<any>}
 */
export function byidArticle(id: number | string) {
    return http.get<ApiResult<ArticleRecord>>('system/article/byid', {params: {id}});
}

/**
 * 删除文章发布
 * @param ids
 * @returns {*|Promise<any>}
 */
export function removeArticle(ids: Array<number | string>) {
    return http.delete<ApiResult<null>>('system/article/remove', {params: {ids}});
}

/**
 * 修改文章发布
 * @returns {*|Promise<any>}
 * @param article
 */
export function updateArticle(article: ArticleRecord) {
    const payload = {...article};
    delete payload.children;
    if (payload.content) {
        payload.content = encodeURIComponent(payload.content);
    }
    return http.put<ApiResult<null>>('system/article/edit', payload);
}

/**
 * 新增文章发布
 * @returns {*|Promise<any>}
 * @param article
 */
export function addArticle(article: ArticleRecord) {
    const payload = {...article};
    delete payload.children;
    if (payload.content) {
        payload.content = encodeURIComponent(payload.content);
    }
    return http.post<ApiResult<null>>("system/article/add", payload);
}
