package com.soar.kaptcha.exception;

/**
 * 验证码超时异常
 *
 * @author apple
 * @date 2022/03/23
 */
public class KaptchaTimeoutException extends KaptchaException {
    public KaptchaTimeoutException() {
        super("Kaptcha is timeout");
    }

    public KaptchaTimeoutException(String message) {
        super(message);
    }
}
