package com.soar.system.enums;

/**
 * 状态码 (status) 的枚举
 *
 * @author apple
 * @date 2022/7/5 09:07
 */
public enum Status {
    NORMAL("0", "正常"),
    DISABLED("1", "停用")
    ;
    private String code;
    private String name;
    Status(String code, String name){
        this.code = code;
        this.name = name;
    }
    public String getCode(){
        return this.code;
    }
    public String getName(){
        return this.name;
    }
}
