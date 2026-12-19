import http from "@soar/http";
import type {ApiResult, PageQuery, PageResult} from "@soar/shared";

const formConfig = {headers: {"Content-Type": "application/x-www-form-urlencoded"}};

export interface DictItem {
    id?: number;
    dictCode: string;
    dictName: string;
    status: string | number;
    [key: string]: unknown;
}

export interface DictListQuery extends PageQuery {
    dictCode?: string;
    dictName?: string;
    status?: string | number;
}

/**
 * 获取字典分类列表
 * @param params
 * @returns {*|Promise<any>}
 */
export function getDictList(params?: DictListQuery): Promise<ApiResult<PageResult<DictItem>>> {
    return http.get<ApiResult<PageResult<DictItem>>>('system/dict/list', params);
}

/**
 * 根据ID获取字典分类
 * @param id
 * @returns {*|Promise<any>}
 */
export function byidDict(id: number | string): Promise<ApiResult<DictItem>> {
    return http.get<ApiResult<DictItem>>('system/dict/byid', {id});
}

/**
 * 删除字典分类
 * @param ids
 * @returns {*|Promise<any>}
 */
export function removeDict(ids: Array<number | string>): Promise<ApiResult<null>> {
    return http.delete<ApiResult<null>>('system/dict/remove', {ids});
}

/**
 * 修改字典分类
 * @param data
 * @returns {*|Promise<any>}
 */
export function updateDict(data: DictItem): Promise<ApiResult<null>> {
    return http.put<ApiResult<null>>('system/dict/edit', data, formConfig);
}

/**
 * 新增字典分类
 * @param data
 * @returns {*|Promise<any>}
 */
export function addDict(data: DictItem): Promise<ApiResult<null>> {
    return http.post<ApiResult<null>>("system/dict/add", data, formConfig);
}
