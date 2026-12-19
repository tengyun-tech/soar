package com.soar.system.enums;

public enum ParamKey
{
    SYS_USER_INITPASSWORD("用户管理-账号初始密码", "sys.user.initPassword", "123456"),
    SYS_USER_INITROLE("用户管理-账号初始角色", "sys.user.initRole", "2"),
    SYS_USER_ROLE_MICROAPP("用户管理-小程序角色", "sys.user.microappRole", "9"),
    SYS_PASSWORD_STRONG_LEVEL("密码强度级别", "sys.password.strong.level", "0"),
    SYS_PASSWORD_STRONG_LOGIN_ENABLE("是否开启登录时密码强度检测", "sys.password.strong.login.enable", "0"),
    SYS_PASSWORD_VALID_DAYS("密码有效天数", "sys.password.valid.days", "60"),
    SYS_PASSWORD_MAX_WRONG_TIMES("密码错误最多尝试次数", "sys.password.max.wrong.times", "5"),
    SYS_PASSWORD_WRONG_LOCK("密码错误锁定时间,单位：分钟", "sys.password.wrong.lock", "5"),
    SYS_INDEX_DISK("系统功能-网盘", "sys.index.disk", "false");

    private String name;
    private String code;
    private String value;

    ParamKey(String name, String code, String value) {
        this.name = name;
        this.code = code;
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public String getCode() {
        return code;
    }

    public String getValue() {
        return value;
    }
}
