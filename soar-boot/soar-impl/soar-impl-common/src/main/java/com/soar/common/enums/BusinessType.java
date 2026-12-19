package com.soar.common.enums;

/**
 * 业务操作类型
 *
 * @author apple
 * @date 2022/03/23
 */
public enum BusinessType {
    /**
     * 其它
     */
    OTHER,
    /**
     * 新增
     */
    INSERT,

    /**
     * 修改
     */
    UPDATE,

    /**
     * 删除
     */
    DELETE,

    /**
     * 授权
     */
    GRANT,
    /**
     * 登录
     */
    LOGIN,
    /**
     * 登出
     */
    LOGOUT,

    /**
     * 导出
     */
    EXPORT,

    /**
     * 导入
     */
    IMPORT,

    /**
     * 强退
     */
    FORCE,

    /**
     * 生成代码
     */
    GEN_CODE,

    /**
     * 清空
     */
    CLEAN,
    /**
     * 代码生成
     */
    GENCODE;

}
