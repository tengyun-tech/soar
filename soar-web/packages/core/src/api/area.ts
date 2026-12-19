import http from "@soar/http";
import type {ApiResult, PageQuery, PageResult} from "@soar/shared";

export interface AreaQueryParams extends PageQuery {
    code?: number | string;
    name?: string;
    level?: number | string;
    ancestors?: string;
    ancestorsName?: string;
    parentId?: number | string;
}

export interface AreaRecord {
    id?: number | string | null;
    code?: number | string;
    name?: string;
    level?: number | string;
    ancestors?: string;
    ancestorsName?: string;
    parentId?: number | string | null;
    remark?: string;
    [key: string]: unknown;
}

/**
 * 获取地区列表
 * @param params
 */
export function getAreaList(params?: AreaQueryParams) {
    return http.get<ApiResult<PageResult<AreaRecord>>>('system/area/list', {params});
}

/**
 * 根据ID获取地区
 * @param id
 */
export function byidArea(id: number) {
    return http.get<ApiResult<AreaRecord>>('system/area/byid', {id});
}

/**
 * 删除地区
 * @param ids
 */
export function removeArea(ids: number[]) {
    return http.delete<ApiResult<null>>('system/area/remove', {ids});
}

/**
 * 修改地区
 * @param data
 */
export function updateArea(data: AreaRecord) {
    return http.put<ApiResult<null>>('system/area/edit', data);
}

/**
 * 新增地区
 * @param data
 */
export function addArea(data: AreaRecord) {
    return http.post<ApiResult<null>>("system/area/add", data);
}
