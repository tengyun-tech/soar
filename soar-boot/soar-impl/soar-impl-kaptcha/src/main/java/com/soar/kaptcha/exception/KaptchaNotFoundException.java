package com.soar.kaptcha.exception;

/**
 * 验证码不存在
 *
 * @author apple
 * @date 2022/03/23
 */
public class KaptchaNotFoundException extends KaptchaException {
    public KaptchaNotFoundException() {
        super("Kaptcha Not Found");
    }

    public KaptchaNotFoundException(String message) {
        super(message);
    }
}
