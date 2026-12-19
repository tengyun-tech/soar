package com.soar.system.service;


import com.soar.auth.model.LoginUser;
import com.soar.system.domain.SysUserOnline;

/**
 * 在线用户 服务层
 *
 * @author apple
 * @date 2022/03/23
 */
public interface ISysUserOnlineService {
    /**
     * 设置在线用户信息
     *
     * @param user 用户信息
     * @return 在线用户
     */
    SysUserOnline loginUserToUserOnline(LoginUser user);

    /**
     * 通过登录地址/用户名称查询信息
     *
     * @param ipaddr   登录地址
     * @param userName 用户名称
     * @param user     用户信息
     * @return 在线用户信息
     */
    SysUserOnline selectByInfo(String ipaddr, String userName, LoginUser user);

    /**
     * 通过用户名称查询信息
     *
     * @param userName 用户名称
     * @param user     用户信息
     * @return 在线用户信息
     */
    SysUserOnline selectByUserName(String userName, LoginUser user);

    /**
     * 通过登录地址查询信息
     *
     * @param ipaddr 登录地址
     * @param user   用户信息
     * @return 在线用户信息
     */
    SysUserOnline selectByIpaddr(String ipaddr, LoginUser user);
}
