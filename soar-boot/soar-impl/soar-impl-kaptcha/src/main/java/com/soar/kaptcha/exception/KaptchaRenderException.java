package com.soar.kaptcha.exception;

/**
 * 生成验证码异常
 *
 * @author apple
 * @date 2022/03/23
 */
public class KaptchaRenderException extends KaptchaException {

    public KaptchaRenderException(Exception e) {
        super(e);
    }

    public KaptchaRenderException(String message) {
        super(message);
    }

    public KaptchaRenderException() {
    }
}
