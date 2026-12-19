package com.soar.kaptcha.exception;

/**
 * 验证码缓存相关异常
 *
 * @author apple
 * @date 2022/03/23
 */
public class KaptchaCacheException extends KaptchaException {
    public KaptchaCacheException() {
    }

    public KaptchaCacheException(Throwable e) {
        super(e);
    }

    public KaptchaCacheException(String message) {
        super(message);
    }
}
