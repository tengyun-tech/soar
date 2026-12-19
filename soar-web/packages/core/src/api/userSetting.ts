import http from "@soar/http";
import type { ApiResult, PageQuery, PageResult } from "@soar/shared";

export interface UserSettingQueryParams extends PageQuery {
    userId?: number | string;
    favMenu?: string;
    skin?: string;
}

export interface UserSettingRecord {
    id?: number | string;
    userId?: number | string;
    uname?: string;
    favMenu?: string;
    favMenuName?: string;
    skin?: string;
    updatedAt?: string;
    [key: string]: unknown;
}

export interface SaveUserSettingPayload {
    userId: number;
    theme?: string;
    skin?: string;
    favMenu?: string;
}

export interface ThemeConfigResponse {
    [key: string]: unknown;
}

/**
 * 获取用户设置列表
 * @param params
 * @returns {*|Promise<any>}
 */
export function getUserSettingList(params?: UserSettingQueryParams) {
    return http.get<ApiResult<PageResult<UserSettingRecord>>>("system/usersetting/list", {params});
}

/**
 * 根据ID获取用户设置
 * @param id
 * @returns {*|Promise<any>}
 */
export function byidUserSetting(id: number) {
    return http.get<ApiResult<UserSettingRecord>>("system/usersetting/byid", {id});
}

/**
 * 删除用户设置
 * @param ids
 * @returns {*|Promise<any>}
 */
export function removeUserSetting(ids: Array<number | string>) {
    return http.delete<ApiResult<null>>("system/usersetting/remove", {ids});
}

/**
 * 修改用户设置
 * @param data
 * @returns {*|Promise<any>}
 */
export function updateUserSetting(data: UserSettingRecord) {
    return http.put<ApiResult<null>>("system/usersetting/edit", data);
}

/**
 * 新增用户设置
 * @param data
 * @returns {*|Promise<any>}
 */
export function addUserSetting(data: UserSettingRecord) {
    return http.post<ApiResult<null>>("system/usersetting/add", data);
}

/**
 * 保存配置信息
 * @param data
 */
export function saveUserSetting(data: SaveUserSettingPayload) {
    return http.post<ApiResult<null>>("system/usersetting/save", data);
}

/**
 * 保存theme
 * @param theme
 */
export function saveTheme(theme: string) {
    return http.post<ApiResult<null>>("system/usersetting/theme", {theme});
}

/**
 * 获取自定义样式
 */
export function getTheme() {
    return http.get<ApiResult<ThemeConfigResponse>>("system/usersetting/theme");
}

/**
 * 自定义样式访问地址
 */
export function themeUrl() {
    return "system/usersetting/theme";
}
