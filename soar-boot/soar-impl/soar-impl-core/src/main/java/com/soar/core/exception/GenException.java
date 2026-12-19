package com.soar.core.exception;

/**
 * 代码生成异常
 *
 * @author apple
 * @date 2022/03/23 20:19
 */
public class GenException extends BaseException {
    public GenException(String module, String code, Object[] args, String defaultMessage) {
        super(module, code, args, defaultMessage);
    }

    public GenException(String module, String code, Object[] args) {
        super(module, code, args);
    }

    public GenException(String module, String defaultMessage) {
        super(module, defaultMessage);
    }

    public GenException(String code, Object[] args) {
        super(code, args);
    }

    public GenException(String defaultMessage) {
        super(defaultMessage);
    }
}
