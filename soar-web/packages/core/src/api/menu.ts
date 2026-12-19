import http from "@soar/http";
import config from "@soar/config";
import type {ApiResult} from "@soar/shared";

export interface MenuTreeQueryParams {
    menuName: string;
}

export interface MenuRecord {
    id?: number | string | null;
    parentId?: number | string | null;
    menuName: string;
    menuType: string;
    orderNum: number;
    url?: string;
    target?: string;
    icon?: string;
    visible?: boolean | string;
    perms?: string;
    component?: string;
    redirect?: string;
    remark?: string;
    path?: string;
    name?: string;
    children?: MenuRecord[];
    [key: string]: unknown;
}

export interface MenuTreeNode {
    id: number | string;
    value: number | string;
    label: string;
    parentId?: number | string | null;
    topicTitle?: string;
    target?: string;
    children?: MenuTreeNode[];
    [key: string]: unknown;
}

export interface MenuInfoParams {
    id: number | string;
}

export interface RemoveMenuParams {
    ids: number[];
}

export interface CheckMenuNameUniqueParams {
    id?: number | string | null;
    parentId?: number | string | null;
    menuName: string;
    loading?: boolean;
}

export interface FavoriteMenuRecord {
    id?: number | string | null;
    menuId?: number | string | null;
    name?: string;
    path?: string;
    component?: string;
    target?: string;
    visible?: boolean | string;
    icon?: string;
    [key: string]: unknown;
}

export interface FavoriteMenuActionResult {
    id?: number | string;
    [key: string]: unknown;
}

/**
 * 获取系统权限树
 * @param params
 * @returns {*|Promise<any>}
 */
export function getMenuTreeData(params: MenuTreeQueryParams) {
    return http.get<ApiResult<MenuRecord[]>>("system/menu/menuTreeTableData", {params});
}

/**
 * 获取菜单树
 * @returns {*|Promise<any>}
 */
export function getMenuTree() {
    return http.get<ApiResult<MenuRecord[]>>("system/menu/menuTreeData", {});
}

/**
 * 获取菜单树,不含按钮
 * @returns {*|Promise<any>}
 */
export function menuTreeSelectData() {
    return http.get<ApiResult<MenuTreeNode[]>>("system/menu/menuTreeSelectData", {});
}

/**
 * 保存新增菜单信息
 * @param params
 * @returns {*|Promise<any>}
 */
export function addMenu(params: MenuRecord) {
    return http.post<ApiResult<FavoriteMenuActionResult>>("system/menu/add", params, config.http.formData);
}

/**
 * 保存编辑菜单信息
 * @param params
 * @returns {*|Promise<any>}
 */
export function updateMenu(params: MenuRecord) {
    return http.put<ApiResult<null>>("system/menu/edit", params, config.http.formData);
}

/**
 * 查询菜单信息
 * @param params
 */
export function infoMenu(params: MenuInfoParams) {
    return http.get<ApiResult<MenuRecord>>("system/menu/info", params);
}

/**
 * 删除菜单信息
 * @param params
 * @returns {*|Promise<any>}
 */
export function removeMenu(params: RemoveMenuParams) {
    return http.delete<ApiResult<null>>("system/menu/remove", {params});
}

/**
 * 验证菜单名称是否唯一
 * @param params
 * @returns {*|Promise<any>}
 */
export function checkMenuNameUnique(params: CheckMenuNameUniqueParams) {
    return http.post<ApiResult<boolean>>("system/menu/checkMenuNameUnique", {...params, loading: false});
}

/**
 * 获取收藏的菜单
 */
export function favMenu() {
    return http.get<ApiResult<FavoriteMenuRecord[]>>("system/menu/favMenu");
}

/**
 * 常用菜单
 * @param quantity 数量
 */
export function oftenMenu(quantity: number) {
    return http.get<ApiResult<FavoriteMenuRecord[]>>("system/menu/oftenMenu", {quantity});
}


/**
 * 收藏菜单
 * @param menuId
 * @param menuName
 */
export function favorite(menuId: number, menuName: string) {
    return http.post<ApiResult<FavoriteMenuActionResult>>("system/menu/favorite", {menuId, menuName});
}

/**
 * 移除收藏
 * @param menuId
 * @param menuName
 */
export function unfavorite(menuId: number | string, menuName: string) {
    return http.post<ApiResult<null>>("system/menu/unfavorite", {menuId, menuName});
}
