import {resolve} from '@soar/shared/utils/path'
import http from "@soar/http";
import type {ApiResult} from "@soar/shared";

export interface FileUploadPayload {
    fname?: string;
    title?: string;
    url?: string;
    [key: string]: unknown;
}

function getAbsUrl(baseUrl: string, ...url: string[]) {
    return resolve(baseUrl, ...url)
}

export function getFileViewUrl(fileName: string) {
    if (fileName && !fileName.startsWith('http')) {
        fileName = getAbsUrl('/file/view', fileName)
    }
    return fileName
}

export function getFileUploadUrl() {
    return getAbsUrl(http.baseUrl(), '/file/upload')
}

/**
 * 文件上传
 * @param formData
 */
export function fileUpload(formData: FormData) {
    return http.post<ApiResult<FileUploadPayload>>('file/upload', formData, {
        transformRequest: [(params) => {
            return params;
        }],
    });
}
