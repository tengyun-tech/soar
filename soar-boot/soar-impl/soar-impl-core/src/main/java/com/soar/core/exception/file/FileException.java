package com.soar.core.exception.file;

import com.soar.core.exception.BaseException;

/**
 * 文件信息异常类
 *
 * @author apple
 * @date 2022/03/23
 */
public class FileException extends BaseException {
    private static final long serialVersionUID = 1L;

    public FileException(String code, Object[] args) {
        super("file", code, args, null);
    }

    public FileException(String module, String code, Object[] args, String defaultMessage) {
        super(module, code, args, defaultMessage);
    }

    public FileException(String module, String code, Object[] args) {
        super(module, code, args);
    }

    public FileException(String module, String defaultMessage) {
        super(module, defaultMessage);
    }

    public FileException(String defaultMessage) {
        super(defaultMessage);
    }
}
