import http from "@soar/http";
import type {ApiResult, PageQuery, PageResult} from "@soar/shared";

export interface MenuAccessQueryParams extends PageQuery {
  userId?: number | string | null;
  menuId?: number | string | null;
  quantity?: number | string;
}

export interface MenuAccessRecord {
  id?: number;
  userId?: number | string;
  menuId?: number | string;
  quantity?: number | string;
  uname?: string;
  menuName?: string;
  updatedAt?: string;
  [key: string]: unknown;
}

/**
 * 获取菜单访问列表
 * @param params
 * @returns {*|Promise<any>}
 */
export function getMenuAccessList(params?: MenuAccessQueryParams) {
  return http.get<ApiResult<PageResult<MenuAccessRecord>>>('system/menuaccess/list', {params})
}

/**
 * 根据ID获取菜单访问
 * @param id
 * @returns {*|Promise<any>}
 */
export function byidMenuAccess(id: number) {
  return http.get<ApiResult<MenuAccessRecord>>('system/menuaccess/byid', { id })
}

/**
 * 删除菜单访问
 * @param ids
 * @returns {*|Promise<any>}
 */
export function removeMenuAccess(ids: number[]) {
  return http.delete<ApiResult<null>>('system/menuaccess/remove', { ids })
}

/**
 * 修改菜单访问
 * @param data
 * @returns {*|Promise<any>}
 */
export function updateMenuAccess(data: MenuAccessRecord) {
  return http.put<ApiResult<null>>('system/menuaccess/edit', data)
}

/**
 * 新增菜单访问
 * @returns {*|Promise<any>}
 * @param menuId
 */
export function addMenuAccess(menuId:number) {
  return http.post<ApiResult<null>>('system/menuaccess/add', { menuId })
}

/**
 * 查询当前用户使用最频繁的菜单
 */
export function frequentlyMenu() {
  return http.post<ApiResult<MenuAccessRecord[]>>('system/menuaccess/frequently')
}
