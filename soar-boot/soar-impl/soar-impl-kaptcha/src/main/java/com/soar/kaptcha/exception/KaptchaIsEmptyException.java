package com.soar.kaptcha.exception;

/**
 * 验证码为空异常
 *
 * @author apple
 * @date 2022/03/23
 */
public class KaptchaIsEmptyException extends KaptchaException {
    public KaptchaIsEmptyException() {
        super("验证码为空");
    }

    public KaptchaIsEmptyException(String message) {
        super(message);
    }
}
