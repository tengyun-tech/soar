package com.soar.system.enums;

/**
 * 删除码 (DelFlag) 的枚举
 *
 * @author apple
 * @date 2022/7/5 09:07
 */
public enum DelFlag {
    NORMAL("0", "存在"),
    DELETED("1", "已删除");
    private String code;
    private String name;
    DelFlag(String code, String name){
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
