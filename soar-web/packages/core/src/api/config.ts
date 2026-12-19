import http from "@soar/http";
import config from "@soar/config";
import type {ApiResult, PageQuery, PageResult} from "@soar/shared";

export interface ConfigQueryParams extends PageQuery {
    configName?: string;
    configKey?: string;
    configType?: string | boolean;
    name?: string;
    code?: string;
    type?: string | boolean;
    value?: string;
    orderByColumn?: string;
    isAsc?: string;
}

export interface ConfigRecord {
    id?: number;
    configName?: string;
    configKey?: string;
    configValue?: string;
    configType?: string | boolean;
    name?: string;
    code?: string;
    value?: string;
    type?: string | boolean;
    remark?: string;
    createdBy?: string;
    updatedAt?: string;
    [key: string]: unknown;
}

export interface CheckConfigKeyUniqueParams {
    configKey: string;
    id?: number;
    loading?: boolean;
}

export interface RemoveConfigParams {
    ids: number[];
}

/**
 * 获取参数配置列表
 * @param params
 * @returns {*|Promise<any>}
 */
export function getConfigList(params?: ConfigQueryParams) {
    return http.get<ApiResult<PageResult<ConfigRecord>>>('system/config/list', {params});
}


/**
 * 删除参数配置
 * @param params
 * @returns {*|Promise<any>}
 */
export function removeConfig(params: RemoveConfigParams) {
    return http.delete<ApiResult<null>>('system/config/remove', {params});
}

/**
 * 保存参数配置
 * @param params
 * @returns {*|Promise<any>}
 */
export function updateConfig(params: ConfigRecord) {
    return http.put<ApiResult<null>>('system/config/edit', params, config.http.formData);
}

/**
 * 新增参数配置
 * @param params
 * @returns {*|Promise<any>}
 */
export function addConfig(params: ConfigRecord) {
    return http.post<ApiResult<null>>("system/config/add", params, config.http.formData);
}

/**
 * 验证参数key是否唯一
 * @param params
 * @returns {*|Promise<any>}
 */
export function checkConfigKeyUnique(params: CheckConfigKeyUniqueParams) {
    params.loading = false;
    return http.post<ApiResult<string>>('system/config/checkConfigKeyUnique', params);
}

/**
 * 导出参数信息
 * @param params
 * @returns {*|Promise<any>}
 */
export function exportConfig(params?: ConfigQueryParams) {
    return http.get<ApiResult<{fileName?: string}>>('system/config/export', {params: params ?? {}});
}

/**
 * 根据参数键名查询参数值
 * @param params
 * @returns {*|Promise<any>}
 */
export function getConfigKey(params: { configKey: string }) {
    return http.get('system/config/configKey/' + params.configKey);
}
