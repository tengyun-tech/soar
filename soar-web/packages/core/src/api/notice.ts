import http from "@soar/http";
import config from "@soar/config";
import type {ApiResult, PageQuery, PageResult} from "@soar/shared";

export interface NoticeReceiver {
    userId: number | string;
    uname: string;
    notice?: number;
}

export interface NoticeFileItem {
    file?: number;
    title?: string;
    url?: string;
    name?: string;
}

export interface NoticeRecord {
    id?: number;
    cover?: string;
    type?: string;
    title?: string;
    description?: string;
    content?: string;
    files?: string;
    readCnt?: number;
    author?: string;
    createdAt?: string;
    updatedAt?: string;
    createByName?: string;
    updateByName?: string;
    recvs?: NoticeReceiver[];
    fileList?: NoticeFileItem[];
    [key: string]: unknown;
}

export interface NoticeQueryParams extends PageQuery {
    type?: string;
    title?: string;
    description?: string;
}

export interface RemoveNoticeParams {
    ids: Array<number | string>;
}

/**
 * 获取通知公告列表
 * @param params
 * @returns {*|Promise<any>}
 */
export function getNoticeList(params?: NoticeQueryParams) {
    return http.post<ApiResult<PageResult<NoticeRecord>>>('system/notice/list', params);
}

/**
 * 获取公告信息
 *
 * @param id 公告ID
 */
export function getNoticeById(id: number | string) {
    return http.get<ApiResult<NoticeRecord>>('system/notice/byid', {params: {id}});
}

/**
 * 删除通知公告
 * @param params
 * @returns {*|Promise<any>}
 */
export function removeNotice(params: RemoveNoticeParams) {
    return http.delete<ApiResult<null>>('system/notice/remove', {params});
}

/**
 * 修改通知公告
 * @param params
 * @returns {*|Promise<any>}
 */
export function updateNotice(params: NoticeRecord) {
    return http.put<ApiResult<null>>('system/notice/edit', params, config.http.json);
}

/**
 * 新增通知公告
 * @param params
 * @returns {*|Promise<any>}
 */
export function addNotice(params: NoticeRecord) {
    const payload: Record<string, unknown> = {...params};

    if (Array.isArray(payload.fileList)) {
        (payload.fileList as NoticeFileItem[]).forEach((item, index) => {
            if (!item) {
                return;
            }
            if (item.title !== undefined) {
                payload[`fileList[${index}].title`] = item.title;
            }
            // upload 组件里文件字段可能是 name 或 url，统一映射到后端 SysNoticeFile.name
            const fileName = item.name ?? item.url;
            if (fileName !== undefined) {
                payload[`fileList[${index}].name`] = fileName;
            }
        });
        delete payload.fileList;
    }

    if (Array.isArray(payload.recvs)) {
        (payload.recvs as NoticeReceiver[]).forEach((item, index) => {
            if (!item) {
                return;
            }
            if (item.userId !== undefined) {
                payload[`recvs[${index}].userId`] = item.userId;
            }
            if (item.uname !== undefined) {
                payload[`recvs[${index}].uname`] = item.uname;
            }
        });
        delete payload.recvs;
    }

    return http.post<ApiResult<null>>("system/notice/add", payload, config.http.formData);
}

export function readNotice(id: number | string){
    return http.post<ApiResult<NoticeRecord>>("system/notice/read", {id});
}
