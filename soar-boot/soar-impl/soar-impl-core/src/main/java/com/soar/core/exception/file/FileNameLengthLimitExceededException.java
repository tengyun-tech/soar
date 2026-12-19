package com.soar.core.exception.file;

/**
 * 文件名称超长限制异常类
 *
 * @author apple
 * @date 2022/03/23
 */
public class FileNameLengthLimitExceededException extends FileException {
    private static final long serialVersionUID = 1L;

    public FileNameLengthLimitExceededException(int defaultFileNameLength) {
        super("upload.filename.exceed.length", new Object[]{defaultFileNameLength});
    }
}
