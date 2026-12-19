package com.soar.system.enums;

/**
 * 性别码 (Sex) 的枚举
 *
 * @author apple
 * @date 2022/7/5 09:07
 */
public enum Sex {
    MAN("0", "男"),
    WOMAN("1", "女"),
    UNKNOWN("2", "未知");
    private String code;
    private String name;
    Sex(String code, String name){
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
