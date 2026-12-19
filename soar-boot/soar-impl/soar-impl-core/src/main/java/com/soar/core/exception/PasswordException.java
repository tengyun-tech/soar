package com.soar.core.exception;

import com.soar.common.model.ErrorCode;

public class PasswordException extends RuntimeException{
    private ErrorCode errorCode;
    public PasswordException(ErrorCode errorCode){
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(ErrorCode errorCode) {
        this.errorCode = errorCode;
    }
}
