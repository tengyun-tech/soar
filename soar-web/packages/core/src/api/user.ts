import http from "@soar/http";
import config from "@soar/config";
import {encrypt} from "@soar/shared/utils/sm2";
import type {ApiResult, PageQuery, PageResult} from "@soar/shared";
import {buildApiUrl} from "./common";
import type {MenuRecord} from "./menu";

export interface UserListQueryParams extends PageQuery {
    userName?: string;
    name?: string;
    orgId?: number;
    deptId?: number;
    deptName?: string;
    sex?: number;
    status?: number;
    phoneNumber?: string;
    userType?: string;
    delFlag?: number;
}

export interface UserDetailQueryParams {
    userId?: number | string | null;
}

export interface RemoveUserParams {
    ids: number[];
    force?: boolean;
}

export interface UserPostRecord {
    id?: number | string | null;
    postCode?: string;
    postName?: string;
    postSort?: string | number;
    status?: string | number;
    [key: string]: unknown;
}

export interface UserDeptRecord {
    id?: number | string | null;
    deptName?: string;
    orgId?: number | string | null;
    parentId?: number | string | null;
    [key: string]: unknown;
}

export interface UserRoleRecord {
    id?: number | string | null;
    roleName?: string;
    roleKey?: string;
    roleSort?: number | string;
    status?: number | string;
    [key: string]: unknown;
}

export interface UserPayload {
    id?: number | null;
    deptId?: number | null;
    orgId?: number;
    deptName?: string;
    userName?: string;
    password?: string;
    name?: string;
    avatar?: string;
    sex?: number | string;
    email?: string;
    phoneNumber?: string;
    status?: number;
    delFlag?: number;
    birthday?: string;
    userType?: string;
    roleIds?: number[];
    postIds?: number[];
    posts?: UserPostRecord[];
    dept?: UserDeptRecord | Record<string, unknown>;
    roles?: UserRoleRecord[];
    superAdmin?: boolean;
    admin?: boolean;
    ssoUser?: string;
    remark?: string;
    createdAt?: string;
    [key: string]: unknown;
}

export interface ResetPasswordParams {
    id: number | string;
}

export interface CheckUserNameUniqueParams {
    id?: number | null;
    userName: string;
}

export interface CheckPhoneUniqueParams {
    id?: number | null;
    phoneNumber: string;
}

export interface CheckEmailUniqueParams {
    id?: number | null;
    email: string;
}

export interface UserRoleResponse {
    roleIds?: number[];
    roles?: UserRoleRecord[];
    [key: string]: unknown;
}

export interface UserPostResponse {
    postIds?: number[];
    posts?: UserPostRecord[];
    [key: string]: unknown;
}

export interface LoginUserRoles {
    roleNames?: string[];
    [key: string]: unknown;
}

export interface LoginUserSetting {
    skin?: string;
    [key: string]: unknown;
}

export interface LoginUserInfoResponse {
    menu?: MenuRecord[];
    permission?: string[];
    roles?: LoginUserRoles;
    user?: UserPayload;
    setting?: LoginUserSetting;
    [key: string]: unknown;
}

export interface UserImportTemplateResponse {
    fileName?: string;
    [key: string]: unknown;
}

export interface UserRoleAndPostResponse {
    roleIds?: number[];
    roles?: UserRoleRecord[];
    postIds?: number[];
    posts?: UserPostRecord[];
}

/**
 * 获取系统用户信息
 * @param params
 * @returns {*|Promise<any>}
 */
export function getUserInfo(params?: UserDetailQueryParams) {
    return http.get<ApiResult<UserPayload>>("system/user/getUserInfo", {params});
}

/**
 * 更新当前登录用户个人信息
 * @param params
 * @returns {*|Promise<any>}
 */
export function updateUserInfo(params: UserPayload) {
    return http.put<ApiResult<UserPayload>>("system/user/update", params);
}

/**
 * 更新当前登录用户个人头像
 *
 * @param userId 用户ID
 * @param avatar 用户头像
 * @param avatarFile 头像文件地址
 * @returns {*|Promise<any>}
 */
export function updateUserAvatar(
    userId: number,
    avatar: string,
    avatarFile: string
) {
    return http.put<ApiResult<UserPayload>>("system/user/avatar", {userId, avatar, avatarFile});
}

/**
 * 更新当前登录用户密码
 * @param newPassword 新密码
 * @param oldPassword 旧密码
 * @returns {*|Promise<any>}
 */
export function modifyPassword(newPassword: string, oldPassword: string) {
    const encryptedNewPassword = encrypt(
        newPassword + "|" + config.appkey,
        config.pubkey,
        1
    );
    const encryptedOldPassword = encrypt(
        oldPassword + "|" + config.appkey,
        config.pubkey,
        1
    );
    return http.put<ApiResult<null>>("system/user/modifyPassword", {
        newPassword: encryptedNewPassword,
        oldPassword: encryptedOldPassword
    });
}

/**
 * 发送消息给用户
 * @param userId
 * @param message
 */
export function sendMsgToUser(userId: number | string, message: string) {
    return http.post<ApiResult<null>>("system/user/sendMsgToUser", {userId, message});
}

/**
 * 获取登录用户信息
 * @returns {*|Promise<any>}
 */
export function getLoginUserInfo(userId?: string) {
    return http.get<ApiResult<LoginUserInfoResponse>>("/system/user/getLoginUserInfo", {userId});
}

/**
 * 更新当前登录用户密码
 * @param params
 * @returns {*|Promise<any>}
 */
export function resetPwd(params: ResetPasswordParams) {
    return http.post<ApiResult<null>>("system/user/resetPwd/" + params.id);
}

/**
 * 获取系统用户列表
 * @returns {*|Promise<any>}
 * @param query
 */
export function getUserList(query?: UserListQueryParams) {
    return http.get<ApiResult<PageResult<UserPayload>>>("system/user/list", {params: query});
}

/**
 * 获取用户岗位及系统所有岗位
 * @returns {*|Promise<any>}
 * @param query
 */
export function getUserPost(query?: UserDetailQueryParams) {
    return http.get<ApiResult<UserPostResponse>>("system/user/getUserPost", {params: query});
}

/**
 * 获取用户角色及系统所有角色
 * @returns {*|Promise<any>}
 * @param query
 */
export function getUserRole(query?: UserDetailQueryParams) {
    return http.get<ApiResult<UserRoleResponse>>("system/user/getUserRole", {params: query});
}

export async function getUserRoleAndPost(query?: UserDetailQueryParams) {
    const [role, post] = await Promise.all([getUserRole(query), getUserPost(query)]);
    return {
        role,
        post,
        data: {
            roleIds: role.data?.roleIds || [],
            roles: role.data?.roles || [],
            postIds: post.data?.postIds || [],
            posts: post.data?.posts || [],
        } satisfies UserRoleAndPostResponse,
    };
}

/**
 * 删除用户信息
 * @returns {*|Promise<any>}
 * @param query
 */
export function removeUser(query: RemoveUserParams) {
    return http.delete<ApiResult<null>>("system/user/remove", {params: query});
}

/**
 * 保存新增用户信息
 * @returns {*|Promise<any>}
 * @param user
 */
export function addUser(user: UserPayload) {
    return http.post<ApiResult<null>>("system/user/add", user, config.http.formData);
}

/**
 * 保存修改用户信息
 * @returns {*|Promise<any>}
 * @param user
 */
export function updateUser(user: UserPayload) {
    return http.post<ApiResult<null>>("system/user/edit", user, config.http.formData);
}

/**
 * 导出用户信息
 * @returns {*|Promise<any>}
 * @param query
 */
export function exportUser(query?: UserListQueryParams) {
    return http.get<ApiResult<UserImportTemplateResponse>>("system/user/export", {params: query ?? {}});
}

/**
 * 下载用户导入模板
 * @returns {*|Promise<any>}
 */
export function downloadUserImportTemplate() {
    return http.get<ApiResult<UserImportTemplateResponse>>("system/user/importTemplate");
}

export function getUserImportUrl() {
    return buildApiUrl("/system/user/import");
}

/**
 * 验证用户名是否唯一
 * @param params
 * @returns {*|Promise<any>}
 */
export function checkUserNameUnique(params: CheckUserNameUniqueParams) {
    return http.post<ApiResult<boolean>>("system/user/checkUserNameUnique", {...params, loading: false});
}

/**
 * 验证用户手机号是否唯一
 * @param params
 * @returns {*|Promise<any>}
 */
export function checkPhoneUnique(params: CheckPhoneUniqueParams) {
    return http.post<ApiResult<boolean>>("system/user/checkPhoneUnique", {...params, loading: false});
}

/**
 * 验证用户邮箱是否唯一
 * @param params
 * @returns {*|Promise<any>}
 */
export function checkEmailUnique(params: CheckEmailUniqueParams) {
    return http.post<ApiResult<boolean>>("system/user/checkEmailUnique", {...params, loading: false});
}

/**
 * 获取用户角色及系统所有角色
 * @param params
 * @returns {*|Promise<any>}
 */
export function getPostListByUserId(params: UserDetailQueryParams) {
    return http.get<ApiResult<UserPostRecord[]>>("system/user/getPostListByUserId/" + params.userId);
}

/**
 * 销毁用户
 * @param params
 */
export function destroy(params: { id: number | string, key: string, code: string }) {
    return http.post<ApiResult<null>>("system/user/destroy", params);
}
