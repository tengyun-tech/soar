package com.soar.core.exception.file;

import java.io.Serial;

/**
 * 文件名大小限制异常类
 *
 * @author apple
 * @date 2022/03/23
 */
public class FileSizeLimitExceededException extends FileException {
    @Serial
    private static final long serialVersionUID = 1L;

    public FileSizeLimitExceededException(long curSize, long defaultMaxSize) {
        super("当前文件大小：" + curSize + ",已经超过最大限度：" + defaultMaxSize * 1024 * 1024);
    }
}