package com.soar.common.constants;

/**
 * 通用常量信息
 *
 * @author apple
 * @date 2022/03/23
 */
public interface Constants {
    /**
     * UTF-8 字符集
     */
    String UTF8 = "UTF-8";

    /**
     * 通用成功标识
     */
    String SUCCESS = "0";

    /**
     * 通用失败标识
     */
    String FAIL = "1";

    /**
     * 登录成功
     */
    String LOGIN_SUCCESS = "Success";

    /**
     * 注销
     */
    String LOGOUT = "Logout";

    /**
     * 登录失败
     */
    String LOGIN_FAIL = "Error";

    /**
     * 自动去除表前缀
     */
    public static String AUTO_REOMVE_PRE = "true";

    /**
     * 当前记录起始索引
     */
    public static String PAGE_NUM = "pageNum";

    /**
     * 每页显示记录数
     */
    public static String PAGE_SIZE = "pageSize";

    /**
     * 排序列
     */
    public static String ORDER_BY_COLUMN = "orderByColumn";
    /**
     * 数据库中字段是否驼峰命令风格
     */
    public static String IS_CAMEL_STYLE = "isCamelStyle";

    /**
     * 排序的方向 "desc" 或者 "asc".
     */
    public static String IS_ASC = "isAsc";
    /**
     * JWT-account:
     */
    public final static String ACCOUNT = "account:";
    /**
     * token标识
     */
    public final static String AUTHORIZATION = "Authorization";
    /**
     * appid
     */
    public final static String APP_ID = "Appid";
    /**
     * redis 缓存前缀
     */
    public final static String TOKEN_REDIS_PREFIX = "token:redis";
    /**
     * 默认密码的参数key
     */
    public final static String DEFAULT_PASSWORD_CONFIG_KEY = "sys.user.initPassword";
    /**
     * 系统默认皮肤
     */
    public final static String DEFAULT_SKIN_CONFIG_KEY = "skin";
    /**
     * 新用户默认密码
     */
    public final static String DEFAULT_PASSWORD = "123456";
    /**
     * 开发模式
     *
     * @author apple
     * @date 2023/3/31 16:59
     */
    public final static String MODE_DEV = "dev";
    /**
     * 产品模式
     *
     * @author apple
     * @date 2023/3/31 16:59
     */
    public final static String MODE_PROD = "prod";
    /**
     * 导出数据的页码
     *
     * @author Tengyun Tech
     * @date 2024/2/29 15:02
     */
    public final static String EXPORT_PAGE_NUM = "exportPageNum";
}
