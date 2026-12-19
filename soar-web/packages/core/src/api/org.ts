import http from "@soar/http";
import config from "@soar/config";
import type {ApiResult, FlexiblePageResult, PageQuery} from "@soar/shared/protocols";

export interface OrgQueryParams extends PageQuery {
    orgCode?: string;
    orgName?: string;
    parentId?: string | number;
    level?: string | number;
    status?: string | number;
}

export interface OrgRecord {
    id?: number | string;
    orgCode?: string;
    orgName?: string;
    parentId?: number | string | null;
    parentName?: string;
    level?: number | string;
    status?: number | string;
    children?: OrgRecord[];
    [key: string]: unknown;
}

/**
 * 获取系统机构列表
 * @param params
 * @returns {*|Promise<any>}
 */
export function getOrgList(params?: OrgQueryParams) {
    return http.get<ApiResult<FlexiblePageResult<OrgRecord>>>('system/org/list', {params});
}

/**
 * 根据ID获取系统机构
 * @param id
 * @returns {*|Promise<any>}
 */
export function byidOrg(id:number | string) {
    return http.get<ApiResult<OrgRecord>>('system/org/byid', {id});
}

/**
 * 删除系统机构
 * @param ids
 * @returns {*|Promise<any>}
 */
export function removeOrg(ids:number[]) {
    return http.delete<ApiResult<null>>('system/org/remove', {ids});
}

/**
 * 修改系统机构
 * @param data
 * @returns {*|Promise<any>}
 */
export function updateOrg(data: OrgRecord) {
    return http.put<ApiResult<null>>('system/org/edit', data, config.http.formData);
}

/**
 * 新增系统机构
 * @param data
 * @returns {*|Promise<any>}
 */
export function addOrg(data: OrgRecord) {
    return http.post<ApiResult<null>>("system/org/add", data, config.http.formData);
}
