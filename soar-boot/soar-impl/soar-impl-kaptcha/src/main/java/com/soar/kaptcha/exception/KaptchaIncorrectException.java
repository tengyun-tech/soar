package com.soar.kaptcha.exception;

/**
 * 验证码不正确异常
 *
 * @author apple
 * @date 2022/03/23
 */
public class KaptchaIncorrectException extends KaptchaException {
    public KaptchaIncorrectException(String message) {
        super(message);
    }

    public KaptchaIncorrectException() {
    }
}
