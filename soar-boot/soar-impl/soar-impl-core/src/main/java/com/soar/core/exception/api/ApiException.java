package com.soar.core.exception.api;


import com.soar.common.model.ErrorCode;

public class ApiException extends Exception{
    private ErrorCode code;
    private String msg;

    public ApiException(ErrorCode code){
        this.code = code;
        this.msg = code.getName();
    }

    public ApiException(ErrorCode code, String msg){
        this.code = code;
        this.msg = msg == null ? code.getName(): msg;
    }
    public ErrorCode getCode() {
        return code;
    }

    public void setCode(ErrorCode code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }
}
