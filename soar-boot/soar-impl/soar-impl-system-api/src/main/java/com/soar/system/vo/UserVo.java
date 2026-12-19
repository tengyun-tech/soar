package com.soar.system.vo;

import cn.afterturn.easypoi.excel.annotation.Excel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 用户导入模板
 *
 * @author apple
 * @date 2022/03/23
 */
@Data
@Schema(description = "用户导入模板")
public class UserVo {
    /**
     * 登录名称
     */
    @Excel(name = "登录名称")
    @Schema(description = "登录名称")
    private String userName;
    /**
     * 部门编号
     */
    @Excel(name = "部门编号")
    @Schema(description = "部门编号")
    private String deptId;
    /**
     * 部门编号
     */
    @Excel(name = "部门名称")
    @Schema(description = "部门名称")
    private String deptName;
    /**
     * 用户姓名
     */
    @Excel(name = "用户姓名")
    @Schema(description = "用户姓名")
    private String name;
    /**
     * 邮箱
     */
    @Excel(name = "邮箱", width = 15)
    @Schema(description = "邮箱")
    private String email;
    /**
     * 手机号码
     */
    @Excel(name = "手机号码", width = 15)
    @Schema(description = "手机号码")
    private String phoneNumber;
    /**
     * 用户性别
     */
    @Excel(name = "用户性别", replace = {"男_0", "女_1", "未知_2"})
    @Schema(description = "用户性别")
    private String sex;
    /**
     * 帐号状态
     */
    @Excel(name = "帐号状态", replace = {"正常_0", "停用_1"})
    @Schema(description = "帐号状态")
    private String status;
}
