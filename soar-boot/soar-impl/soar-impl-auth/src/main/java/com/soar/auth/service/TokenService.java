package com.soar.auth.service;

import com.alibaba.nacos.common.utils.UuidUtils;
import com.soar.auth.model.JwtProperties;
import com.soar.auth.model.LoginUser;
import com.soar.auth.utils.JwtUtil;
import com.soar.cache.redis.ICacheService;
import com.soar.common.constants.Constants;
import com.soar.util.AddressUtils;
import com.soar.util.servlet.IpUtils;
import com.soar.util.servlet.ServletUtils;
import eu.bitwalker.useragentutils.UserAgent;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class TokenService {
    protected static final long MILLIS_SECOND = 1000;
    protected static final long MILLIS_MINUTE = 60 * MILLIS_SECOND;
    private final ICacheService cacheService;
    private final JwtProperties jwtProperties;

    /**
     * 创建令牌
     *
     * @param loginUser 用户信息
     * @return 令牌
     */
    public String createToken(LoginUser loginUser) {
        //sessionId
        String sessionId = UuidUtils.generateUuid();
        loginUser.setSessionId(sessionId);
        String token = JwtUtil.generateToken(loginUser);
        loginUser.setLoginTime(new Date());

        // 设置token到期时间
        loginUser.setExpireTime(new Date(loginUser.getLoginTime().getTime() + jwtProperties.getTokenExpireTime() * MILLIS_MINUTE));
        // 将loginUser缓存
        String userKey = getTokenCacheKey(token);
        cacheService.set(userKey, loginUser, jwtProperties.getMaxIdleTime(), TimeUnit.MINUTES);
        log.debug("createToken: " + userKey);
        return token;
    }

    private void reTimeToken(String userKey, LoginUser loginUser) {
        if (loginUser != null) {
            cacheService.set(userKey, loginUser, jwtProperties.getMaxIdleTime(), TimeUnit.MINUTES);
        }
    }

    public LoginUser getLoginUser(HttpServletRequest request) {
        return getLoginUserByToken(getToken(request));
    }

    public LoginUser getLoginUserByToken(String token) {
        if (JwtUtil.isTokenValid(token)) {
            String key = getTokenCacheKey(token);
            LoginUser loginUser = cacheService.get(key);
            //更新缓存时间
            reTimeToken(key, loginUser);
            return loginUser;
        }
        return null;
    }

    public void revokeToken(String token) {
        if (JwtUtil.isTokenValid(token)) {
            cacheService.remove(getTokenCacheKey(token));
        }
    }

    /**
     * 获取请求token
     *
     * @param request
     * @return token
     */
    public String getToken(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (StringUtils.isEmpty(token)) {
            Cookie[] cookies = request.getCookies();
            if (cookies != null) {
                for (Cookie cookie : cookies) {
                    if ("Authorization".equalsIgnoreCase(cookie.getName())) {
                        token = cookie.getValue();
                        break;
                    }
                }
            }
        }
        if (!StringUtils.isEmpty(token) && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        return token;
    }


    /**
     * 通过用户名退出指定用户
     *
     * @param userName
     * @return void
     * @author Tengyun Tech
     * @date 2024/11/13 16:58
     */
    public void delLoginUsersByUserName(String userName) {
        if (StringUtils.isNotEmpty(userName)) {
            cacheService.removePattern(Constants.ACCOUNT + userName + ":*");
            cacheService.removePattern(Constants.TOKEN_REDIS_PREFIX + ":*:" + userName + ":*");
        }
    }

    private String getTokenCacheKey(String token) {
        return Constants.ACCOUNT + JwtUtil.getUsername(token) + ":" + JwtUtil.getId(token);
    }

    public void setUserAgent(LoginUser loginUser) {
        final UserAgent userAgent = UserAgent.parseUserAgentString(ServletUtils.getRequest().getHeader("User-Agent"));
        String ip = IpUtils.getIpAddr(ServletUtils.getRequest());
        loginUser.setIpaddr(ip);
        loginUser.getUser().setLoginIp(ip);
        loginUser.getUser().setLoginDate(new Date());
        loginUser.getUser().setLoginFailedCnt(0);
        loginUser.setLoginLocation(AddressUtils.getRealAddress(ip));
        loginUser.setBrowser(userAgent.getBrowser().getName());
        loginUser.setOs(userAgent.getOperatingSystem().getName());
    }
}
