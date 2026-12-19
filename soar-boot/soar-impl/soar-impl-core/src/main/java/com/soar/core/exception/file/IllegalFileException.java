package com.soar.core.exception.file;

/**
 * 非法文件异常
 *
 * @author apple
 * @date 2022/03/23
 */
public class IllegalFileException extends FileException {
    public IllegalFileException(String code, Object[] args) {
        super(code, args);
    }

    public IllegalFileException(String module, String code, Object[] args, String defaultMessage) {
        super(module, code, args, defaultMessage);
    }

    public IllegalFileException(String module, String code, Object[] args) {
        super(module, code, args);
    }

    public IllegalFileException(String module, String defaultMessage) {
        super(module, defaultMessage);
    }

    public IllegalFileException(String defaultMessage) {
        super(defaultMessage);
    }
}
