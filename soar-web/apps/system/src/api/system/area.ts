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
 * @returns {*|Promise<any>}
 * @param query
 */
export function getAreaList(query?: AreaQueryParams) {
    return http.get<ApiResult<PageResult<AreaRecord>>>('system/area/list', {params: query});
}

/**
 * 根据ID获取地区
 * @param id
 * @returns {*|Promise<any>}
 */
export function byidArea(id: number) {
    return http.get<ApiResult<AreaRecord>>('system/area/byid', {id});
}

/**
 * 删除地区
 * @param ids
 * @returns {*|Promise<any>}
 */
export function removeArea(ids: number[]) {
    return http.delete<ApiResult<null>>('system/area/remove', {ids});
}

/**
 * 修改地区
 * @returns {*|Promise<any>}
 * @param area
 */
export function updateArea(area: AreaRecord) {
    return http.put<ApiResult<null>>('system/area/edit', area);
}

/**
 * 新增地区
 * @returns {*|Promise<any>}
 * @param area
 */
export function addArea(area: AreaRecord) {
    return http.post<ApiResult<null>>("system/area/add", area);
}
