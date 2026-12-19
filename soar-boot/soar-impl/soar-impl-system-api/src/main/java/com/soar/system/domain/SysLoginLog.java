package com.soar.system.domain;

import cn.afterturn.easypoi.excel.annotation.Excel;
import com.soar.common.model.BaseModel;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 系统访问记录
 *
 * @author apple
 * @date 2022/03/23
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Schema(description = "系统访问记录")
public class SysLoginLog extends BaseModel<Long> {

    /**
     * 用户账号
     */
    @Excel(name = "用户账号")
    @Schema(description = "用户账号")
    private String userName;

    /**
     * 登录状态 0成功 1失败
     */
    @Excel(name = "登录状态", orderNum = "1", replace = {"成功_0", "失败_1"})
    @Schema(description = "登录状态 0成功 1失败")
    private String status;

    /**
     * 登录IP地址
     */
    @Excel(name = "登录IP地址", orderNum = "2", width = 20)
    @Schema(description = "登录IP地址")
    private String ipaddr;

    /**
     * 登录地点
     */
    @Excel(name = "登录地点", orderNum = "3", width = 20)
    @Schema(description = "登录地点")
    private String loginLocation;

    /**
     * 浏览器类型
     */
    @Excel(name = "浏览器类型", orderNum = "4")
    @Schema(description = "浏览器类型")
    private String browser;

    /**
     * 操作系统
     */
    @Excel(name = "操作系统", orderNum = "5", width = 15)
    @Schema(description = "操作系统")
    private String os;

    /**
     * 提示消息
     */
    @Excel(name = "提示消息", orderNum = "6")
    @Schema(description = "提示消息")
    private String msg;

    /**
     * 访问时间
     */
    @Excel(name = "访问时间", orderNum = "6", width = 30, format = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "访问时间")
    private Date loginTime;
}
