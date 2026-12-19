import http from "@soar/http";
import type {ApiResult, PageQuery, PageResult} from "@soar/shared";

export interface FileQueryParams extends PageQuery {
    folder?: number;
    cate?: string;
    title?: string;
    fileName?: string;
    suffix?: string;
    code?: string;
    name?: string;
    type?: string;
    content?: string;
}

export interface FileRecord {
    id?: number | string | null;
    folder?: number | string | null;
    cate?: string;
    title?: string;
    fileName?: string;
    length?: number | string;
    suffix?: string;
    url?: string;
    code?: string;
    name?: string;
    showType?: string;
    type?: string;
    content?: string;
    target?: string;
    remark?: string;
    menuId?: number | string | null;
    parentMenuId?: number | string | null;
    reportFile?: unknown[] | unknown;
    updatedAt?: string;
    updateByName?: string;
    [key: string]: unknown;
}

/**
 * 获取报表内容列表
 * @returns {*|Promise<any>}
 * @param query
 */
export function getFileList(query?: FileQueryParams) {
    return http.get<ApiResult<PageResult<FileRecord>>>('report/file/list', {params: query});
}

/**
 * 根据ID获取报表内容
 * @param id
 * @returns {*|Promise<any>}
 */
export function byidFile(id: number) {
    return http.get<ApiResult<FileRecord>>('report/file/byid', {id});
}

/**
 * 删除报表内容
 * @param ids
 * @returns {*|Promise<any>}
 */
export function removeFile(ids: number[]) {
    return http.delete<ApiResult<null>>('report/file/remove', {ids});
}

/**
 * 修改报表内容
 * @returns {*|Promise<any>}
 * @param file
 */
export function updateFile(file: FileRecord) {
    return http.postJson<ApiResult<null>>('report/file/edit', file);
}

/**
 * 新增报表内容
 * @returns {*|Promise<any>}
 * @param file
 */
export function addFile(file: FileRecord) {
    return http.postJson<ApiResult<null>>("report/file/add", file);
}
