import http from "@soar/http";
import type {ApiResult, PageQuery, PageResult} from "@soar/shared";

const formConfig = {headers: {"Content-Type": "application/x-www-form-urlencoded"}};

export interface RoleQueryParams extends PageQuery {
    roleName?: string;
    roleKey?: string;
    status?: string | number;
    orderByColumn?: string;
    isAsc?: string;
}

export interface RolePermissionTreeParams {
    id?: string | number;
}

export interface RoleRecord {
    id?: number;
    roleName: string;
    roleKey: string;
    roleSort: number;
    status: number | string;
    delFlag?: number;
    menuIds?: number[];
    remark?: string;
    createdAt?: string;
    createdBy?: string;
    updatedAt?: string;
    updatedBy?: string;
    [key: string]: unknown;
}

export interface RolePermissionTreeNode {
    id: number | string;
    label: string;
    children?: RolePermissionTreeNode[];
    [key: string]: unknown;
}

export interface RolePermissionTreeResponse {
    treeData: RolePermissionTreeNode[];
    checked?: Array<number | string>;
}

export interface RemoveRoleParams {
    ids: number[];
}

export interface CheckRoleNameUniqueParams {
    id?: number;
    roleName: string;
}

export interface CheckRoleKeyUniqueParams {
    id?: number;
    roleKey: string;
}

/**
 * 获取系统角色列表
 * @returns {*|Promise<any>}
 * @param query
 */
export function getRoleList(query?: RoleQueryParams) {
    return http.get<ApiResult<PageResult<RoleRecord>>>('system/role/list', {params: query});
}

/**
 * 获取角色权限树
 * @returns {*|Promise<any>}
 * @param query
 */
export function getRolePermissionTree(query?: RolePermissionTreeParams) {
    return http.get<ApiResult<RolePermissionTreeResponse>>('system/role/roleMenuTreeData', {params: query});
}


/**
 * 删除角色信息
 * @returns {*|Promise<any>}
 * @param query
 */
export function removeRole(query: RemoveRoleParams) {
    return http.delete<ApiResult<null>>('system/role/remove', {params: query});
}

/**
 * 保存修改角色信息
 * @returns {*|Promise<any>}
 * @param role
 */
export function updateRole(role: RoleRecord) {
    return http.put<ApiResult<null>>('system/role/edit', role, formConfig);
}

/**
 * 保存新增角色信息
 * @returns {*|Promise<any>}
 * @param role
 */
export function addRole(role: RoleRecord) {
    return http.post<ApiResult<null>>('system/role/add', role, formConfig);
}

/**
 * 导出角色信息
 * @returns {*|Promise<any>}
 * @param query
 */
export function exportRole(query?: RoleQueryParams) {
    return http.get<ApiResult<{fileName?: string}>>('system/role/export', {params: query});
}


/**
 * 验证角色名称是否唯一
 * @param params
 * @returns {*|Promise<any>}
 */
export function checkRoleNameUnique(params: CheckRoleNameUniqueParams) {
    return http.post<ApiResult<boolean>>('system/role/checkRoleNameUnique', {...params, loading: false});
}


/**
 * 验证角色权限是否唯一
 * @param params
 * @returns {*|Promise<any>}
 */
export function checkRoleKeyUnique(params: CheckRoleKeyUniqueParams) {
    return http.post<ApiResult<boolean>>('system/role/checkRoleKeyUnique', {...params, loading: false});
}
