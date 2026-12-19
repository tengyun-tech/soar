package com.soar.kernel.common.api;

public class SoarApiResponse<T> {
    private final int code;
    private final String msg;
    private final T data;

    public SoarApiResponse(int code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    public static <T> SoarApiResponse<T> success(T data) {
        return success("success", data);
    }

    public static <T> SoarApiResponse<T> success(String msg, T data) {
        return new SoarApiResponse<>(SoarErrorCode.SUCCESS.getCode(), msg, data);
    }

    public static <T> SoarApiResponse<T> error(SoarErrorCode errorCode, String msg, T data) {
        return new SoarApiResponse<>(errorCode.getCode(), msg, data);
    }

    public int getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }

    public T getData() {
        return data;
    }
}
