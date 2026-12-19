import http from "@soar/http";
import type {ApiResult, PageQuery, PageResult} from "@soar/shared";

export interface CacheListQueryParams extends PageQuery {
  name?: string;
  type?: string;
  orderByColumn?: string;
  isAsc?: string;
}

export interface CacheRecord {
  id?: number;
  type: string;
  name: string;
  key: string;
  value?: unknown;
  expire?: string;
  size?: string;
  [key: string]: unknown;
}


/**
 * 获取缓存列表
 * @returns {*|Promise<any>}
 * @param query
 */
export function getCacheList(query: CacheListQueryParams) {
  return http.get<ApiResult<PageResult<CacheRecord>>>('system/cache/list', { params: query })
}

/**
 * 获取缓存详情
 * @param key
 */
export function getCacheInfo(key: string) {
  return http.get<ApiResult<CacheRecord>>('system/cache/info', { key })
}

/**
 * 删除缓存信息
 * @param key
 * @returns {*|Promise<any>}
 */
export function removeCache(key: string) {
  return http.post<ApiResult<null>>('system/cache/remove', { key })
}

/**
 * 刷新缓存信息
 * @param key
 */
export function refreshCache(key: string) {
  return http.get<ApiResult<CacheRecord>>('system/cache/refresh', { key })
}
