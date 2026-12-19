package com.soar.common.model;

/**
 * 业务操作类型
 *
 * @author apple
 * @date 2022/03/23
 */
public enum ErrorCode {
    SUCCESS("成功", 0),
    ERROR("失败", 1),
    INVALID_USERNAME("账号不存在", 2),
    INVALID_PASSWORD("密码错误", 3),
    TOKEN_INVALID("Token无效", 4),
    TOKEN_WILL_TIMEOUT("Token快过期", 5),
    TOKEN_IS_TIMEOUT("Token已过期", 6),
    ERROR_LOGIN_TYPE("非法的登录方式，取值范围：1-密码登录,2-手机验证码登录", 7),
    ERROR_APPKEY("非法的appkey", 8),
    ERROR_PASSWORD_FORMAT("非法的密码，请拼接key后使用平台公钥加密", 9),
    ERROR_TEST_API("当前不在测试模式中，无法使用测试接口！", 10),
    ERROR_USER_STATUS("用户状态无效", 11),
    INVALID_PARAM("无效的参数", 12),
    INVALID_APPID("非法的appid", 13),
    ERROR_PHONE_STATE("手机登录失败，请先用密码登录后，重新输入手机验证码，激活手机验证码登录", 14),
    ERROR_PHONE_DISABLE("请先激活手机验证码登录", 15),
    ERROR_LOGIN("账号或密码错误！", 16),
    ERROR_NOT_BIND_PHONE("未绑定手机号", 17),
    ERROR_ACTIVATION_PHONE("手机激活失败", 18),
    ERROR_ACTIVATION_EMAIL("邮箱激活失败", 19),
    ERROR_VALID_CODE("验证码错误", 20),
    ERROR_DB_UNKNOWN("数据库异常", 21),
    ERROR_DB_DUP_PKEY("主键重复", 22),
    ERROR_REQ_METHOD("请求方式不正确", 23),
    ERROR_LOGIN_USER_TYPE("用户类型不正确", 24),
    ERROR_PASSWORD_STRONG_LEVEL("密码强度不够", 25),
    ERROR_PASSWORD_STRONG_NOT_CONFIG("密码强度为配置，或配置值不正确，请配置强度值在[0-5]的范围内", 26),
    ERROR_PASSWORD_EXPIRE("密码已过期，请先去修改密码", 27),
    ERROR_PASSWORD_LOCK("登录失败次数太多，账号临时锁定", 28),
    ERROR_NO_CONTENT("没有内容", 204),
    ERROR_PARAMETER("参数异常", 400),
    ERROR_NO_AUTH("未授权，请提供合法的Authorization!",401),
    ERROR_NO_RIGHT("对不起,您无权限进行操作!",403),
    ERROR_BIZ_UNKNOWN("业务错误", 500);


    private String name;
    private int code;
    ErrorCode(String name, int code){
        this.name = name;
        this.code = code;
    }
    public int getCode(){
        return code;
    }
    public String getName(){
        return name;
    }

}
