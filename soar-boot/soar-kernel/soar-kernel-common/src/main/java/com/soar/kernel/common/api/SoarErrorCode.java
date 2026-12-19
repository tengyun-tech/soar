package com.soar.kernel.common.api;

public enum SoarErrorCode {
    SUCCESS(0, "success"),
    INVALID_REQUEST(400, "invalid_request"),
    UNAUTHORIZED(401, "unauthorized"),
    FORBIDDEN(403, "forbidden"),
    INTERNAL_ERROR(500, "internal_error");

    private final int code;
    private final String key;

    SoarErrorCode(int code, String key) {
        this.code = code;
        this.key = key;
    }

    public int getCode() {
        return code;
    }

    public String getKey() {
        return key;
    }
}
