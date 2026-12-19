import http from "@soar/http";
import type {ApiResult} from "@soar/shared";

export interface CaptchaImagePayload {
    base64Image: string;
    key: string;
    [key: string]: unknown;
}

/**
 * 获取验证码
 */
export function getKaptchaImage() {
    return http.get<ApiResult<CaptchaImagePayload>>("common/captchaImage");
}


/**
 * 获取手机验证码
 */
export function getKaptchaPhone(phone: string) {
    return http.post<ApiResult<null>>("common/captchaPhone", { phone });
}

/**
 * 发送验证码到邮箱
 * @param email
 */
export function getEmailCode(email: string) {
    return http.post<ApiResult<null>>("common/email/code", { email });
}
