package com.soar.system.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.soar.auth.model.LoginUser;
import com.soar.system.domain.SysDept;
import com.soar.system.domain.SysUserOnline;
import com.soar.system.service.ISysDeptService;
import com.soar.system.service.ISysUserOnlineService;
import com.soar.util.StringUtils;
import org.springframework.stereotype.Service;

/**
 * 在线用户 服务层处理
 *
 * @author apple
 * @date 2022/03/23
 */
@Service
public class SysUserOnlineServiceImpl implements ISysUserOnlineService {
    private final ISysDeptService sysDeptService;

    public SysUserOnlineServiceImpl(ISysDeptService sysDeptService) {
        this.sysDeptService = sysDeptService;
    }

    /**
     * 设置在线用户信息
     *
     * @param user 用户信息
     * @return 在线用户
     */
    @Override
    public SysUserOnline loginUserToUserOnline(LoginUser user) {
        if (ObjectUtil.isNull(user) && ObjectUtil.isNull(user.getUser())) {
            return null;
        }
        SysUserOnline sysUserOnline = new SysUserOnline();
        sysUserOnline.setUserId(user.getUser().getId());
        sysUserOnline.setIpaddr(user.getIpaddr());
        sysUserOnline.setLoginName(user.getUser().getUserName());
        sysUserOnline.setSessionId(user.getSessionId());
        sysUserOnline.setBrowser(user.getBrowser());
        sysUserOnline.setLoginLocation(user.getLoginLocation());
        sysUserOnline.setOs(user.getOs());
        sysUserOnline.setLastAccessTime(user.getLoginTime());
        sysUserOnline.setStartTimestamp(user.getLoginTime());
        sysUserOnline.setExpireTime(user.getExpireTime()!=null?user.getExpireTime().getTime():0);
        SysDept dept = sysDeptService.selectById(user.getUser().getDeptId());
        if(dept!=null) {
            sysUserOnline.setDeptName(dept.getDeptName());
        }
        return sysUserOnline;
    }

    /**
     * 通过登录地址/用户名称查询信息
     *
     * @param ipaddr   登录地址
     * @param userName 用户名称
     * @param user     用户信息
     * @return 在线用户信息
     */
    @Override
    public SysUserOnline selectByInfo(String ipaddr, String userName, LoginUser user) {
        if (StringUtils.equals(ipaddr, user.getIpaddr()) && StringUtils.equals(userName, user.getUser().getUserName())) {
            return loginUserToUserOnline(user);
        }
        return null;
    }

    /**
     * 通过用户名称查询信息
     *
     * @param userName 用户名称
     * @param user     用户信息
     * @return 在线用户信息
     */
    @Override
    public SysUserOnline selectByUserName(String userName, LoginUser user) {
        if (StringUtils.equals(userName, user.getUser().getUserName())) {
            return loginUserToUserOnline(user);
        }
        return null;
    }

    /**
     * 通过登录地址查询信息
     *
     * @param ipaddr 登录地址
     * @param user   用户信息
     * @return 在线用户信息
     */
    @Override
    public SysUserOnline selectByIpaddr(String ipaddr, LoginUser user) {
        if (StringUtils.equals(ipaddr, user.getIpaddr())) {
            return loginUserToUserOnline(user);
        }
        return null;
    }
}
