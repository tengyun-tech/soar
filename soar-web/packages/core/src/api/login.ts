import http from "@soar/http";
import config from "@soar/config";
import {encrypt} from "@soar/shared/utils/sm2";
import {getStorageS, StorageKeys} from "@soar/auth/storage";
import type {ApiResult} from "@soar/shared";
import type {LoginUserInfoResponse, UserPayload} from "./user";

export interface LoginResponseData {
    token?: string;
    user?: UserPayload;
    [key: string]: unknown;
}

export interface LoginRequestParams {
    appid: string;
    loginType: string;
    userType: string;
    userName: string;
    password: string;
    rememberMe: boolean;
    key: string;
    code: string;
}

export interface PasswordResetRequestParams {
    phone?: string;
    email?: string;
    code: string;
    password: string;
}

export interface LogonRequestParams {
    userName: string;
    phone: string;
    email: string;
    password: string;
    key: string;
    code: string;
}
/**
 * 登录方法
 * @param userType 用户类别
 * @param userName 用户账号
 * @param password 用户密码
 * @param code 验证码
 * @param key 验证码id
 * @param rememberMe 记住登录
 */
export function login(userType: string, userName: string, password: string, key: string, code: string, rememberMe: boolean) {
    // 获取加密过后的密文
    password = encrypt(password + "|" + config.appkey, config.pubkey, 1);
    const data: LoginRequestParams = {
        appid: config.appid,
        loginType: userType || "1",
        userType,
        userName: userName.trim(),
        password,
        rememberMe,
        key,
        code,
    };
    return http<ApiResult<LoginResponseData>>({
        url: '/login',
        method: 'post',
        params: data,
    });
}

/**
 * 用户登出
 * @returns {*|Promise<any>}
 */
export function logout() {
    const token = getStorageS(StorageKeys.token);
    if(!token) {
        return Promise.resolve<void>(undefined);
    }
    return http.post<ApiResult<null>>("logout");
}

/**
 * 获取登录用户信息
 * @returns {*|Promise<any>}
 */
export function getLoginUserInfo(userId?: string) {
    return http.get<ApiResult<LoginUserInfoResponse>>('/system/user/getLoginUserInfo', {userId});
}


/**
 * 使用手机修改密码
 * @param phone 手机号码
 * @param code 短信验证码
 * @param password 用户新密码
 */
export function resetPassByPhone(
    phone: string,
    code: string,
    password: string
){
    password = encrypt(password + "|" + config.appkey, config.pubkey, 1);
    const data: PasswordResetRequestParams = {
        phone,
        code,
        password,
    };
    return http<ApiResult<null>>({
        url: "/common/resetpwd/phone",
        method: "post",
        params: data,
    });
}

/**
 * 使用手机修改密码
 * @param email 邮箱
 * @param code 邮箱验证码
 * @param password 用户新密码
 */
export function resetPassByEmail(
    email: string,
    code: string,
    password: string
){
    password = encrypt(password + "|" + config.appkey, config.pubkey, 1);
    const data: PasswordResetRequestParams = {
        email,
        code,
        password,
    };
    return http<ApiResult<null>>({
        url: "/common/resetpwd/email",
        method: "post",
        params: data,
    });
}

/**
 * 注册方法
 * @param userName 用户账号
 * @param phone
 * @param email
 * @param password 用户密码
 * @param key 验证码id
 * @param code 验证码
 */
export function logon(userName: string, phone: string, email: string, password: string, key: string, code: string) {
    password = encrypt(password + "|" + config.appkey, config.pubkey, 1);
    const data: LogonRequestParams = {
        userName,
        phone,
        email,
        password,
        key,
        code
    };
    return http<ApiResult<null>>({
        url: "/logon/user",
        method: "post",
        params: data
    });
}
