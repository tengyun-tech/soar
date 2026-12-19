package com.soar.common.model;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "带类型信息的响应实体")
public class TypedResult<T> {

    @Schema(description = "代码")
    private final int code;

    @Schema(description = "消息")
    private final String msg;

    @Schema(description = "数据")
    private final T data;

    public TypedResult(int code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    public static <T> TypedResult<T> success(T data) {
        return success("", data);
    }

    public static <T> TypedResult<T> success(String msg, T data) {
        return new TypedResult<>(ErrorCode.SUCCESS.getCode(), msg, data);
    }

    public static <T> TypedResult<T> error(String msg, T data) {
        return new TypedResult<>(ErrorCode.ERROR.getCode(), msg, data);
    }

    public static <T> TypedResult<T> error(ErrorCode code, String msg, T data) {
        String resolved = (msg == null || msg.isEmpty()) ? code.getName() : msg;
        return new TypedResult<>(code.getCode(), resolved, data);
    }

    public static <E> TypedResult<TypedListData<E>> list(List<E> rows, long total) {
        return success(new TypedListData<>(rows, total));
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
