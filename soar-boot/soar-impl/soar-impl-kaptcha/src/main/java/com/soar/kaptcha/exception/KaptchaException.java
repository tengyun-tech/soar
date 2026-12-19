package com.soar.kaptcha.exception;

/**
 * KaptchaException
 *
 * @author apple
 * @date 2022/03/23
 */
public class KaptchaException extends RuntimeException {

    public KaptchaException() {
        super();
    }

    public KaptchaException(Throwable e) {
        super(e);
    }

    public KaptchaException(String message) {
        super(message);
    }
}
