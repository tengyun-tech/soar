import {getRuntimeConfig} from "@soar/config";
import http from "@soar/http";
import {resolve} from "@soar/shared/utils/path";

function isRemoteUrl(path: string) {
    return /^(https?:|data:|\/\/)/.test(path);
}

export function buildApiUrl(path: string) {
    if (!path) {
        return getRuntimeConfig().api.apiServer;
    }
    if (isRemoteUrl(path)) {
        return path;
    }
    return resolve(getRuntimeConfig().api.apiServer, path);
}

/**
 * 获取系统信息
 */
export function getProjectInfo() {
    return http.get("common/getProjectInfo?_" + new Date().getTime());
}

/**
 * 获取籍贯
 */
export function getNativePlace() {
    return http.get("common/nativePlace");
}
