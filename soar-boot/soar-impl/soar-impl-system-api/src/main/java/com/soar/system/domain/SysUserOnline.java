package com.soar.system.domain;

import com.soar.common.enums.OnlineStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

import java.util.Date;

/**
 * 当前在线会话 sys_user_online
 *
 * @author apple
 * @date 2022/03/23
 */
@Data
@ToString
@Schema(description = "当前在线会话 sys_user_online")
public class SysUserOnline implements Comparable<SysUserOnline> {
    /**
     * 用户会话id
     */
    @Schema(description = "用户会话id")
    private String sessionId;

    /**
     * 部门名称
     */
    @Schema(description = "部门名称")
    private String deptName;

    /**
     * 登录名称
     */
    @Schema(description = "登录名称")
    private String loginName;

    /**
     * 登录UID
     */
    @Schema(description = "登录用户ID")
    private Long userId;

    /**
     * 登录IP地址
     */
    @Schema(description = "登录IP地址")
    private String ipaddr;

    /**
     * 登录地址
     */
    @Schema(description = "登录地址")
    private String loginLocation;

    /**
     * 浏览器类型
     */
    @Schema(description = "浏览器类型")
    private String browser;

    /**
     * 操作系统
     */
    @Schema(description = "操作系统")
    private String os;

    /**
     * session创建时间
     */
    @Schema(description = "session创建时间")
    private Date startTimestamp;

    /**
     * session最后访问时间
     */
    @Schema(description = "session最后访问时间")
    private Date lastAccessTime;

    /**
     * 超时时间，单位为分钟
     */
    @Schema(description = "超时时间，单位为分钟")
    private Long expireTime;

    /**
     * 在线状态
     */
    @Schema(description = "在线状态")
    private OnlineStatus status = OnlineStatus.on_line;

    @Override
    public int compareTo(SysUserOnline o) {
        return Long.compare(o.getLastAccessTime().getTime(), this.getLastAccessTime().getTime());
    }
}
