package com.soar.kernel.common.api;

public class SoarApiException extends RuntimeException {
    private final SoarErrorCode errorCode;

    public SoarApiException(SoarErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public SoarErrorCode getErrorCode() {
        return errorCode;
    }
}
