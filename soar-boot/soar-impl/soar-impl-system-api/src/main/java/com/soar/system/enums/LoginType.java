package com.soar.system.enums;

/**
 * 类功能说明 (LoginType) 的枚举
 *
 * @author apple
 * @date 2022/7/5 09:07
 */
public enum LoginType {
    PASSWORD("1", "密码登录"),
    PHONE_CODE("2", "手机验证码登录")
    ;
    private String code;
    private String name;
    LoginType(String code, String name){
        this.code = code;
        this.name = name;
    }
    public String getCode(){
        return this.code;
    }
    public String getName(){
        return this.name;
    }
    public static boolean isValid(String code){
        if(PASSWORD.code.equals(code)){
            return true;
        }
        if(PHONE_CODE.code.equals(code)){
            return true;
        }
        return false;
    }
}
