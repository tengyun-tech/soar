import http from "@soar/http";
import type {ApiResult} from "@soar/shared";

export interface ServerInfoQueryParams {
    loading?: boolean;
}

export interface ServerCpuInfo {
    cpuNum: number;
    total: number;
    sys: number;
    used: number;
    wait: number;
    free: number;
}

export interface ServerMemoryInfo {
    total: number;
    used: number;
    free: number;
    usage: number;
}

export interface ServerJvmInfo {
    total: number;
    max: number;
    free: number;
    version: string;
    home: string;
    name: string;
    used: number;
    startTime: string;
    usage: number;
    runTime: string;
}

export interface ServerSystemInfo {
    computerName: string;
    computerIp: string;
    userDir: string;
    osName: string;
    osArch: string;
}

export interface ServerCacheInfo {
    total: number;
    used: number;
    mode: string;
    type: string;
    version: string;
    os: string;
    ip: string;
    port: number;
    uptimeInSeconds: number;
    connectedClients: number;
    usedCpu: number;
    dbSize: number;
}

export interface ServerSysFileInfo {
    dirName: string;
    sysTypeName?: string;
    typeName: string;
    total: string;
    free: string;
    used: string;
    usage: number;
}

export interface ServerInfoRecord {
    cpu: ServerCpuInfo;
    mem: ServerMemoryInfo;
    jvm: ServerJvmInfo;
    sys: ServerSystemInfo;
    cache: ServerCacheInfo;
    sysFiles: ServerSysFileInfo[];
}

/**
 * 获取系统运行信息
 * @param params
 * @returns {*|Promise<any>}
 */
export function getServerInfo(params: ServerInfoQueryParams = {}) {
    return http.get<ApiResult<ServerInfoRecord>>('monitor/server', {params: {...params, loading: true}});
}
