import http from "@soar/http";
import type {ApiResult, FlexiblePageResult, PageQuery} from "@soar/shared/protocols";

export interface DictItemRecord {
    id?: number | string;
    dictId: number | string;
    itemCode: string;
    itemName: string;
    parentId?: number | string | null;
    sortNo?: number;
    status?: number | string;
    children?: DictItemRecord[];
    [key: string]: unknown;
}

export interface DictItemListQuery extends PageQuery {
    dictId?: number | string;
    itemCode?: string;
    itemName?: string;
    status?: number | string;
}

/**
 * 获取字典明细列表
 * @param params
 * @returns {*|Promise<any>}
 */
export function getDictItemList(
    params?: DictItemListQuery
): Promise<ApiResult<FlexiblePageResult<DictItemRecord>>> {
    return http.get<ApiResult<FlexiblePageResult<DictItemRecord>>>('system/dictitem/list', params);
}

/**
 * 根据ID获取字典明细
 * @param id
 * @returns {*|Promise<any>}
 */
export function byidDictItem(id: number | string): Promise<ApiResult<DictItemRecord>> {
    return http.get<ApiResult<DictItemRecord>>('system/dictitem/byid', {id});
}

/**
 * 删除字典明细
 * @param ids
 * @returns {*|Promise<any>}
 */
export function removeDictItem(ids: Array<number | string>): Promise<ApiResult<null>> {
    return http.delete<ApiResult<null>>('system/dictitem/remove', {ids});
}

/**
 * 修改字典明细
 * @param data
 * @returns {*|Promise<any>}
 */
export function updateDictItem(data: DictItemRecord): Promise<ApiResult<null>> {
    return http.put<ApiResult<null>>('system/dictitem/edit', data);
}

/**
 * 新增字典明细
 * @param data
 * @returns {*|Promise<any>}
 */
export function addDictItem(data: DictItemRecord): Promise<ApiResult<null>> {
    return http.post<ApiResult<null>>("system/dictitem/add", data);
}
