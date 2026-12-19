import http from "@soar/http";
import type {ApiResult, PageQuery, PageResult} from "@soar/shared";

function filterParams(obj: any) {
    const nextParams: any = {};
    for (const key in obj) {
        if (
            Object.hasOwnProperty.call(obj, key) &&
            (obj[key] === 0 || obj[key] === false || obj[key]) &&
            obj[key].toString().replace(/(^\s*)|(\s*$)/g, "") !== ""
        ) {
            nextParams[key] = obj[key];
        }
    }
    return nextParams;
}

export interface GenListQueryParams extends PageQuery {
    tableName?: string;
    tableComment?: string;
    className?: string;
    orderByColumn?: string;
    isAsc?: string;
}

export interface ImportTablePayload {
    tables: string[];
}

export interface SyncDbParams {
    tableName: string;
}

export interface GenColumnRecord {
    columnId?: number;
    columnName?: string;
    columnComment?: string;
    columnType?: string;
    javaType?: string;
    javaField?: string;
    isInsert?: string;
    isEdit?: string;
    isList?: string;
    isQuery?: string;
    queryType?: string;
    isRequired?: string;
    htmlType?: string;
    [key: string]: unknown;
}

export interface GenTableRecord {
    id?: number;
    tableName: string;
    tableComment?: string;
    subTableName?: string;
    subTableFkName?: string;
    className?: string;
    tplCategory?: string;
    packageName?: string;
    moduleName?: string;
    businessName?: string;
    functionName?: string;
    functionAuthor?: string;
    genType?: string;
    genPath?: string;
    columns?: GenColumnRecord[];
    options?: string | Record<string, unknown>;
    treeCode?: string;
    treeParentCode?: string;
    treeName?: string;
    parentMenuId?: string;
    parentMenuName?: string;
    params?: Record<string, unknown>;
    infoPage?: string;
    json?: boolean;
    createdAt?: string;
    updatedAt?: string;
    rows?: GenColumnRecord[];
    info?: GenTableRecord;
    tables?: GenTableRecord[];
    remark?: string;
    [key: string]: unknown;
}

export interface BatchGenCodeParams {
    tableNames: string | string[];
}

/**
 * 获取数据表信息
 * @returns {*|Promise<any>}
 * @param query
 */
export function getGenList(query?: GenListQueryParams) {
    const requestParams = query ? {...query} : undefined;
    if (requestParams) {
        delete requestParams.orderByColumn;
        delete requestParams.isAsc;
    }
    return http.get<ApiResult<PageResult<GenTableRecord>>>('systool/gen/list', {params: requestParams});
}


/**
 * 查询db数据库列表
 * @returns {*|Promise<any>}
 * @param query
 */
export function getGenDBList(query?: GenListQueryParams) {
    const requestParams = query ? {...query} : undefined;
    if (requestParams) {
        delete requestParams.orderByColumn;
        delete requestParams.isAsc;
    }
    return http.get<ApiResult<PageResult<GenTableRecord>>>('systool/gen/db/list', {params: requestParams});
}

/**
 * 导入表
 * @returns {*|Promise<any>}
 * @param payload
 */
export function importTable(payload: ImportTablePayload) {
    return http.post<ApiResult<null>>('systool/gen/importTable', payload);
}


/**
 * 删除表数据
 * @param ids
 */
export function delTable(ids:string) {
    return http.delete<ApiResult<null>>('/systool/gen/' + ids)
}


/**
 * 同步数据库
 * @param params
 */
export function syncDb(params: SyncDbParams) {
    return http.get<ApiResult<null>>('/systool/gen/syncDb/' + params.tableName)
}


/**
 * 查询表详细信息
 * @param id
 */
export function getGenTable(id: string) {
    return http.get<ApiResult<{
        rows: GenColumnRecord[];
        info: GenTableRecord;
        tables: GenTableRecord[];
    }>>('/systool/gen/' + id)
}


/**
 * 修改代码生成信息
 * @returns {*|Promise<any>}
 * @param payload
 */
export function updateGenTable(payload: GenTableRecord) {
    const requestData = filterParams({...payload}) as GenTableRecord;
    requestData.json = true;
    if(requestData.options && typeof requestData.options !== 'string') {
        requestData.options = JSON.stringify(requestData.options);
    }

    return http.put<ApiResult<null>>('systool/gen', requestData, {
        headers: {'Content-Type': 'application/json;charset=utf-8'}
    });
}


/**
 * 生成表代码
 * @param params
 * @returns {*|Promise<any>}
 */
export function genCode(params: SyncDbParams) {
    return http.download('systool/gen/download/' + params.tableName);
}


/**
 * 批量生成表代码
 * @param params
 * @returns {*|Promise<any>}
 */
export function batchGenCode(params: BatchGenCodeParams) {
    return http.download('systool/gen/batchGenCode', params);
}
