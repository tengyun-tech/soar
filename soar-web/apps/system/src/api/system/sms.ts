import http from "@soar/http";
import type {ApiResult, FlexiblePageResult, PageQuery} from "@soar/shared/protocols";

export interface SmsTaskQueryParams extends PageQuery {
    taskName?: string;
    status?: string;
}

export interface SmsTaskRecord {
    id?: number;
    taskId?: string;
    taskName?: string;
    templateId?: string;
    templateParamsData?: string;
    recipientPhone?: string;
    status?: string;
    delayedState?: string;
    delayedTime?: string;
    remark?: string;
    createdAt?: string;
    [key: string]: unknown;
}

export interface SmsTemplateQueryParams extends PageQuery {
    templateName?: string;
    templateSn?: string;
    status?: string;
}

export interface SmsTemplateRecord {
    id?: number;
    templateId?: string;
    templateName?: string;
    templateSn?: string;
    content?: string;
    description?: string;
    status?: string;
    remark?: string;
    createdAt?: string;
    [key: string]: unknown;
}

export interface SmsTemplateParamsQueryParams extends PageQuery {
    templateId: string;
    paramName?: string;
    paramType?: string;
}

export interface SmsTemplateParamsRecord {
    id?: number;
    templateParamId?: string;
    templateId?: string;
    paramName?: string;
    paramType?: string;
    description?: string;
    remark?: string;
    [key: string]: unknown;
}

export interface SmsRecordsQueryParams extends PageQuery {
    templateId?: string;
    recipientPhone?: string;
    status?: string;
}

export interface SmsRecordItem {
    id?: number;
    recipientPhone?: string;
    status?: string;
    createdAt?: string;
    content?: string;
    [key: string]: unknown;
}

/**
 * 获取短信任务列表
 * @returns {*|Promise<any>}
 * @param query
 */
export function getSmsTaskList(query?: SmsTaskQueryParams) {
    return http.get<ApiResult<FlexiblePageResult<SmsTaskRecord>>>('system/sms/task/list', {params: query});
}

/**
 * 获取短信任务详情
 * @param id
 * @returns {*|Promise<any>}
 */
export function getSmsTaskDetail(id: number | string | string[]) {
    return http.get<ApiResult<SmsTaskRecord>>('system/sms/task/detail', {id});
}

/**
 * 删除短信任务
 * @param ids
 * @returns {*|Promise<any>}
 */
export function removeSmsTask(ids: number[]) {
    return http.delete<ApiResult<null>>('system/sms/task/remove', {ids});
}

/**
 * 修改短信任务
 * @returns {*|Promise<any>}
 * @param task
 */
export function updateSmsTask(task: SmsTaskRecord) {
    return http.put<ApiResult<null>>('system/sms/task/edit', task);
}

/**
 * 新增短信任务
 * @returns {*|Promise<any>}
 * @param task
 */
export function addSmsTask(task: SmsTaskRecord) {
    return http.post<ApiResult<null>>("system/sms/task/add", task);
}

/**
 * 执行短信任务
 * @returns {*|Promise<any>}
 * @param id
 */
export function execSmsTask(id: number | string | string[]) {
    return http.post<ApiResult<null>>('system/sms/task/exec', {id});
}

/**
 * 获取全部短信模板列表
 * @returns {*|Promise<any>}
 * @param query
 */
export function getAllSmsTemplateList(query?: SmsTemplateQueryParams) {
    return http.get<ApiResult<SmsTemplateRecord[]>>('system/sms/template/listall', {params: query});
}

/**
 * 获取短信模板详情
 * @returns {*|Promise<any>}
 * @param templateId
 */
export function getSmsTemplateDetail(templateId: string) {
    return http.get<ApiResult<SmsTemplateRecord>>('system/sms/template/detail', {templateId});
}


/**
 * 获取短信模板列表
 * @returns {*|Promise<any>}
 * @param query
 */
export function getSmsTemplateList(query?: SmsTemplateQueryParams) {
    return http.get<ApiResult<FlexiblePageResult<SmsTemplateRecord>>>('system/sms/template/list', {params: query});
}

/**
 * 删除短信模板
 * @param ids
 * @returns {*|Promise<any>}
 */
export function removeSmsTemplate(ids: number[]) {
    return http.delete<ApiResult<null>>('system/sms/template/remove', {ids});
}

/**
 * 修改短信模板
 * @returns {*|Promise<any>}
 * @param template
 */
export function updateSmsTemplate(template: SmsTemplateRecord) {
    return http.put<ApiResult<null>>('system/sms/template/edit', template);
}

/**
 * 新增短信模板
 * @returns {*|Promise<any>}
 * @param template
 */
export function addSmsTemplate(template: SmsTemplateRecord) {
    return http.post<ApiResult<null>>("system/sms/template/add", template);
}


/**
 * 获取短信模板参数列表
 * @returns {*|Promise<any>}
 * @param query
 */
export function getSmsTemplateParamsList(query: SmsTemplateParamsQueryParams) {
    return http.get<ApiResult<FlexiblePageResult<SmsTemplateParamsRecord>>>('system/sms/template/params/list', {params: query});
}

/**
 * 删除短信模板参数
 * @param ids
 * @returns {*|Promise<any>}
 */
export function removeSmsTemplateParams(ids: number[]) {
    return http.delete<ApiResult<null>>('system/sms/template/params/remove', {ids});
}

/**
 * 修改短信模板参数
 * @returns {*|Promise<any>}
 * @param templateParam
 */
export function updateSmsTemplateParams(templateParam: SmsTemplateParamsRecord) {
    return http.put<ApiResult<null>>('system/sms/template/params/edit', templateParam);
}

/**
 * 新增短信模板参数
 * @returns {*|Promise<any>}
 * @param templateParam
 */
export function addSmsTemplateParams(templateParam: SmsTemplateParamsRecord) {
    return http.post<ApiResult<null>>("system/sms/template/params/add", templateParam);
}

/**
 * 获取系统短信记录列表
 * @returns {*|Promise<any>}
 * @param query
 */
export function getSmsRecordsList(query?: SmsRecordsQueryParams) {
    return http.get<ApiResult<FlexiblePageResult<SmsRecordItem>>>('system/sms/records/list', {params: query});
}
