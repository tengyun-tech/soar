package com.soar.auth.utils;

import com.soar.auth.model.LoginUser;
import com.soar.auth.model.UserPrincipal;
import com.soar.auth.service.TokenService;
import com.soar.common.constants.Constants;
import com.soar.core.exception.NoAuthException;
import com.soar.util.StringUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Map;

@Component
@Slf4j
public class SecurityUtil {
    private static TokenService tokenService;

    public SecurityUtil(TokenService service) {
        SecurityUtil.tokenService = service;
    }

    public static boolean isAnonymous() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return true;
        }
        Object principal = authentication.getPrincipal();
        if (String.class.isAssignableFrom(principal.getClass()) && "anonymousUser".equals(principal)) {
            return true;
        }
        return false;
    }

    public static LoginUser getLoginUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new NoAuthException();
        }
        Object principal = authentication.getPrincipal();
        if (principal == null) {
            return null;
        }
        if (LoginUser.class.isAssignableFrom(principal.getClass())) {
            LoginUser loginUser = (LoginUser) principal;
            if (loginUser.getUser() == null) {
                throw new NoAuthException();
            }
            return loginUser;
        }
        return null;
    }

    public static Long getUserId() {
        try {
            LoginUser loginUser = getLoginUser();
            if (loginUser == null || loginUser.getUser() == null) {
                return null;
            }
            return loginUser.getUser().getId();
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
        return null;
    }


    public static String getUserName() {
        try {
            LoginUser loginUser = getLoginUser();
            if (loginUser != null) {
                UserPrincipal user = loginUser.getUser();
                return user.getUserName();
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
        return null;
    }

    public static String getNickName() {
        try {
            LoginUser loginUser = getLoginUser();
            if (loginUser != null) {
                UserPrincipal user = loginUser.getUser();
                return user.getName();
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
        return null;
    }

    public static void clearCachedAuthorizationInfo() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication instanceof CredentialsContainer authenticationToken) {
            authenticationToken.eraseCredentials();
        }
    }

    public static void logout() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return;
        }
        logoutUsersByUserName(getUserName());
        clearCachedAuthorizationInfo();
        SecurityContextHolder.clearContext();
    }

    public static void logoutUsersByUserName(String userName) {
        tokenService.delLoginUsersByUserName(userName);
    }

    /**
     * 获取appid
     *
     * @param request
     * @return java.lang.String
     * @author Tengyun Tech
     * @date 2024/11/18 09:30
     */
    public static String getAppid(HttpServletRequest request) {
        String appid = request.getHeader(Constants.APP_ID);
        if (!StringUtils.isEmpty(appid)) {
            return appid;
        }
        appid = request.getParameter(Constants.APP_ID);
        if (!StringUtils.isEmpty(appid)) {
            return appid;
        }
        return request.getParameter(Constants.APP_ID.toLowerCase());
    }

    public static <T extends UserPrincipal> T getUser() {
        try {
            LoginUser loginUser = getLoginUser();
            if (loginUser != null) {
                return (T) loginUser.getUser();
            }
        }catch (Exception e){
            log.warn("当前未登录");
        }
        return null;
    }

    public static void setUser(UserPrincipal user, boolean clearSession) {
        //// TODO: 2025/1/7 重新设置用户信息
    }
}
