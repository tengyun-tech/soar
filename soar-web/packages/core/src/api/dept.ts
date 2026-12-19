import http from "@soar/http";
import config from "@soar/config";
import type {ApiResult} from "@soar/shared";

export interface DeptTreeNode {
    id?: number | null;
    value: string;
    label: string;
    parentId?: number | string | null;
    deptCode?: string;
    deptName?: string;
    orgId?: number | string | null;
    orgName?: string;
    status?: number | string;
    delFlag?: number | string;
    orderNum?: number;
    children?: DeptTreeNode[];
    [key: string]: unknown;
}

export interface DeptTreeSelectByUserParams {
    label?: string;
    value?: string;
}

export interface DeptTreeTableQueryParams {
    parentId?: number | null;
    orgId?: number | string | null;
    deptCode?: string;
    deptName?: string;
}

export interface DeptListQueryParams extends DeptTreeTableQueryParams {
    status?: number;
}

export interface DeptPayload {
    id?: number | null;
    orgId?: number | string | null;
    orgName?: string;
    parentId?: number | string | null;
    ancestors?: string;
    deptCode?: string;
    deptName: string;
    orderNum?: number;
    phone?: string;
    leader?: string;
    delFlag?: number | string;
    parentName?: string;
    status?: number | string;
    children?: DeptPayload[];
    remark?: string;
    [key: string]: unknown;
}

export interface RemoveDeptParams {
    ids: number[];
}

export interface DeptIdParams {
    id: number;
}

export interface CheckDeptNameUniqueParams {
    id?: number | null;
    parentId?: number | string | null;
    deptName: string;
}

export interface CheckDeptCodeUniqueParams {
    id?: number | null;
    deptCode: string;
}

/**
 * 获取部门树
 * @returns {*|Promise<any>}
 */
export function deptTreeSelectData() {
    return http.get<ApiResult<DeptTreeNode[]>>("system/dept/deptTreeSelectData");
}

/**
 * 获取当前用户所在部门以及下级部门
 */
export function deptTreeSelectDataByUser(query: DeptTreeSelectByUserParams = {}) {
    return http.get<ApiResult<DeptTreeNode[]>>("system/dept/deptTreeSelectDataByUser", {params: query});
}

/**
 * 获取部门树型表格数据
 * @returns {*|Promise<any>}
 * @param query
 */
export function getDeptTreeTableData(query: DeptTreeTableQueryParams = {}) {
    return http.get<ApiResult<DeptPayload[]>>("system/dept/deptTreeTableData", {params: query});
}

/**
 * 删除部门信息
 * @returns {*|Promise<any>}
 * @param query
 */
export function removeDept(query: RemoveDeptParams) {
    return http.delete<ApiResult<null>>("system/dept/remove", {params: query});
}

/**
 * 保存修改部门信息
 * @returns {*|Promise<any>}
 * @param dept
 */
export function updateDept(dept: DeptPayload) {
    return http.put<ApiResult<null>>("system/dept/edit", dept, config.http.formData);
}

/**
 * 保存新增部门信息
 * @returns {*|Promise<any>}
 * @param dept
 */
export function addDept(dept: DeptPayload) {
    return http.post<ApiResult<null>>("system/dept/add", dept, config.http.formData);
}

/**
 * 通过id获取部门信息
 * @param params
 * @returns {*|Promise<any>}
 */
export function getById(params: DeptIdParams) {
    return http.get<ApiResult<DeptPayload>>("system/dept/" + params.id);
}

/**
 * 验证部门名称是否唯一
 * @param params
 * @returns {*|Promise<any>}
 */
export function checkDeptNameUnique(params: CheckDeptNameUniqueParams) {
    return http.post<ApiResult<boolean>>("system/dept/checkDeptNameUnique", {...params, loading: false});
}

/**
 * 验证部门Code是否唯一
 * @param params
 */
export function checkDeptCodeUnique(params: CheckDeptCodeUniqueParams){
    return http.post<ApiResult<boolean>>("system/dept/checkDeptCodeUnique", {...params, loading: false});
}
/**
 * 获取登记机关列表
 * @returns {*|Promise<any>}
 * @param query
 */
export function getDeptList(query?: DeptListQueryParams) {
    return http.get<ApiResult<DeptPayload[]>>("system/dept/list", {params: query});
}
/**
 * 获取登记机关列表
 * @returns {*|Promise<any>}
 * @param id
 */
export function getDeptById(id: number | string) {
    return http.get<ApiResult<DeptPayload>>("/system/dept/" + id);
}
