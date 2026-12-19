package com.soar.kaptcha.exception;

import com.soar.common.model.ErrorCode;
import com.soar.common.model.TypedResult;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class KaptchaExceptionAdviceTest {

    private final KaptchaExceptionAdvice advice = new KaptchaExceptionAdvice();

    @Test
    void kaptchaExceptionVariantsUseTypedErrors() {
        TypedResult<Void> cache = advice.kaptchaException(new KaptchaCacheException("cache"));
        TypedResult<Void> incorrect = advice.kaptchaException(new KaptchaIncorrectException("incorrect"));
        TypedResult<Void> empty = advice.kaptchaException(new KaptchaIsEmptyException("empty"));
        TypedResult<Void> notFound = advice.kaptchaException(new KaptchaNotFoundException("not found"));
        TypedResult<Void> timeout = advice.kaptchaException(new KaptchaTimeoutException("timeout"));
        TypedResult<Void> other = advice.kaptchaException(new KaptchaException("other"));

        assertThat(cache.getCode()).isEqualTo(ErrorCode.ERROR_VALID_CODE.getCode());
        assertThat(cache.getMsg()).isEqualTo("验证码服务异常，请联系管理员");

        assertThat(incorrect.getMsg()).isEqualTo("验证码输入错误");
        assertThat(empty.getMsg()).isEqualTo("验证码不能为空");
        assertThat(notFound.getMsg()).isEqualTo("验证码不存在");
        assertThat(timeout.getMsg()).isEqualTo("验证码已过时");
        assertThat(other.getMsg()).isEqualTo("验证码错误");
    }
}
