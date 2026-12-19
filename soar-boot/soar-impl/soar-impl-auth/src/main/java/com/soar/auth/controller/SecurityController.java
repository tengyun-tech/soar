package com.soar.auth.controller;

import com.soar.auth.model.LoginUser;
import com.soar.auth.model.UserPrincipal;
import com.soar.auth.utils.SecurityUtil;
import com.soar.core.base.BaseController;

public class SecurityController extends BaseController {
    public <T> T getUser() {
        return (T) getLoginUser().getUser();
    }

    /**
     * 设置用户
     *
     * @param user         用户信息
     * @param clearSession 是否清除session，true-清除,false-不清除
     */
    protected void setUser(UserPrincipal user, boolean clearSession) {
        SecurityUtil.setUser(user, clearSession);
    }

    public Long getOrgId() {
        LoginUser loginUser = getLoginUser();
        if (loginUser != null && loginUser.getUser() != null) {
            return loginUser.getUser().getOrgId();
        }
        return null;
    }

    public Long getUserId() {
        LoginUser loginUser = getLoginUser();
        if (loginUser == null || loginUser.getUser() == null) {
            return null;
        }
        return loginUser.getUser().getId();
    }

    public boolean isAdmin() {
        LoginUser loginUser = getLoginUser();
        if (loginUser == null || loginUser.getUser() == null) {
            return false;
        }
        return "admin".equals(loginUser.getUser().getUserName());
    }

    public String getName() {
        LoginUser loginUser = getLoginUser();
        if (loginUser == null) {
            return null;
        }
        if (loginUser.getUser() == null) {
            return null;
        }
        return loginUser.getUser().getName();
    }

    public LoginUser getLoginUser() {
        return SecurityUtil.getLoginUser();
    }
}
