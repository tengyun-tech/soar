package com.soar.kaptcha.exception;

import com.soar.common.model.ErrorCode;
import com.soar.common.model.TypedResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class KaptchaExceptionAdvice {
    /**
     * 验证码异常
     *
     * @param e 验证码异常
     * @return 结果
     */
    @ResponseStatus(HttpStatus.VARIANT_ALSO_NEGOTIATES)
    @ExceptionHandler(KaptchaException.class)
    public TypedResult<Void> kaptchaException(KaptchaException e) {
        log.error("{},{}", "500", "验证码异常" + e.getMessage());
        if (e instanceof KaptchaCacheException) {
            return TypedResult.error(ErrorCode.ERROR_VALID_CODE, "验证码服务异常，请联系管理员", null);
        } else if (e instanceof KaptchaIncorrectException) {
            return TypedResult.error(ErrorCode.ERROR_VALID_CODE, "验证码输入错误", null);
        } else if (e instanceof KaptchaIsEmptyException) {
            return TypedResult.error(ErrorCode.ERROR_VALID_CODE, "验证码不能为空", null);
        } else if (e instanceof KaptchaNotFoundException) {
            return TypedResult.error(ErrorCode.ERROR_VALID_CODE, "验证码不存在", null);
        } else if (e instanceof KaptchaRenderException) {
            return TypedResult.error(ErrorCode.ERROR_VALID_CODE, "验证码服务异常，请联系管理员", null);
        } else if (e instanceof KaptchaTimeoutException) {
            return TypedResult.error(ErrorCode.ERROR_VALID_CODE, "验证码已过时", null);
        } else {
            return TypedResult.error(ErrorCode.ERROR_VALID_CODE, "验证码错误", null);
        }
    }
}
