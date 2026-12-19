package com.soar.system.controller;

import com.alibaba.fastjson.JSONObject;
import com.soar.auth.model.LoginUser;
import com.soar.auth.model.MyUserDetails;
import com.soar.auth.service.TokenService;
import com.soar.auth.utils.SecurityUtil;
import com.soar.common.constants.Constants;
import com.soar.common.model.ErrorCode;
import com.soar.common.model.TypedResult;
import com.soar.core.config.ProjectConfig;
import com.soar.core.config.SecurityConfig;
import com.soar.kaptcha.adapter.Kaptcha;
import com.soar.kaptcha.adapter.impl.PhoneKaptchaImpl;
import com.soar.kaptcha.exception.KaptchaIncorrectException;
import com.soar.system.domain.SysApp;
import com.soar.system.enums.LoginType;
import com.soar.system.enums.ParamKey;
import com.soar.system.service.*;
import com.soar.util.StringUtils;
import com.soar.core.annotation.Log;
import com.soar.common.enums.BusinessType;
import com.soar.crypto.password.StrongLevel;
import com.soar.crypto.password.StrongLevelUtil;
import com.soar.system.domain.SysUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collection;

@RestController
@Tag(name = "授权认证")
@RequiredArgsConstructor
@Slf4j
public class LoginController {
    private final Kaptcha kaptcha;
    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;
    private final PasswordService passwordService;
    private final ISysParamService sysParamService;
    private final SecurityConfig securityConfig;
    private final PhoneKaptchaImpl phoneKaptchaImpl;
    private final ISysUserService sysUserService;
    private final ISysAppService sysAppService;
    private final UserDetailsService userDetailsService;

    @Log(title = "用户登录测试", businessType = BusinessType.LOGIN)
    @PostMapping("/loginTest")
    @Operation(summary = "用户登录测试", parameters = {
            @Parameter(name = "userName", description = "账号"),
            @Parameter(name = "password", description = "密码")
    })
    public TypedResult<JSONObject> loginTest(String userName, String password) {
        if (!ProjectConfig.isDevMode()) {
            return TypedResult.error("该API在非开发模式下禁止使用", null);
        }
        // 默认密码登录
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(userName, password)
        );
        boolean isSuccess = authentication.isAuthenticated();
        if (isSuccess) {
            SysUser user = ((MyUserDetails) authentication.getPrincipal()).getUser();
            Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();

            LoginUser loginUser = new LoginUser();
            loginUser.setUserName(userName);
            loginUser.setAuthorities(authorities);
            loginUser.setUser(user);
            tokenService.setUserAgent(loginUser);

            String token = tokenService.createToken(loginUser);
            JSONObject data = new JSONObject();
            data.put("user", user);
            data.put("token", token);
            return TypedResult.success(data);
        }
        return TypedResult.error("账号或密码错误", null);
    }

    @Log(title = "用户登录", businessType = BusinessType.LOGIN)
    @PostMapping("/login")
    @Operation(summary = "认证", parameters = {
            @Parameter(name = "loginType", description = "登录类型,1-密码登录,2-手机验证码登录"),
            @Parameter(name = "userName", description = "账号"),
            @Parameter(name = "password", description = "密码"),
            @Parameter(name = "key", description = "验证码KEY"),
            @Parameter(name = "code", description = "验证码值")
    })
    public TypedResult<JSONObject> login(@RequestParam(value = "loginType", required = false) String loginType,
                                         @RequestParam("userName") String userName,
                                         @RequestParam("password") String password,
                                         @RequestParam(value = "key", required = false) String key,
                                         @RequestParam(value = "code", required = false) String code,
                                         HttpServletRequest request,
                                         HttpServletResponse response) {
        try {
            //密码解密
            String appid = SecurityUtil.getAppid(request);
            SysApp app = null;
            if (!StringUtils.isEmpty(appid)) {
                app = sysAppService.selectByAppid(appid);
                if (app != null) {
                    password = passwordService.decrypt(app, password);
                }
            }

            boolean isSuccess = false;
            SysUser user = null;
            Collection<? extends GrantedAuthority> authorities = null;
            if (LoginType.PHONE_CODE.getCode().equals(loginType)) {
                if (!code.equals(securityConfig.getSupercode()) && !this.phoneKaptchaImpl.validate(userName, password)) {
                    throw new KaptchaIncorrectException("验证码不正确");
                }
                user = sysUserService.selectByPhone(userName);
                if (user != null && user.getDelFlag() != 1) {
                    user.setPasswordLevel(true);
                    authorities = userDetailsService.getAuthorities(user.getId(), user.isSuperAdmin());
                    isSuccess = true;
                }
            } else {
                // 默认密码登录
                Authentication authentication = authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(userName, password)
                );
                isSuccess = authentication.isAuthenticated();
                if (isSuccess) {
                    user = ((MyUserDetails) authentication.getPrincipal()).getUser();
                    authorities = authentication.getAuthorities();

                    int failedCnt;
                    int validCodeThreshold = (app == null || app.getValidCode() == null) ? 0 : app.getValidCode();
                    Integer wrongTimes = sysParamService.getParamInt(ParamKey.SYS_PASSWORD_MAX_WRONG_TIMES);
                    Integer wrongLock = sysParamService.getParamInt(ParamKey.SYS_PASSWORD_WRONG_LOCK);

                    failedCnt = user.getLoginFailedCnt() == null ? 0 : user.getLoginFailedCnt();
                    //如果失败次数超过设定值，需要锁定账号一段时间
                    if (wrongTimes != null && wrongLock != null && failedCnt >= wrongTimes && user.getLoginDate() != null) {
                        long diff = user.getLoginDate().getTime() + wrongLock * 60 * 1000 - System.currentTimeMillis();
                        if (diff > 0) {
                            //账号锁定
                            int minutes = (int) (diff / (60 * 1000));
                            String tip = minutes + "分钟";
                            if (minutes == 0) {
                                tip = (diff % (60 * 1000)) / 1000 + "秒";
                            }
                            return TypedResult.error(ErrorCode.ERROR_PASSWORD_LOCK, ErrorCode.ERROR_PASSWORD_LOCK.getName() + "，请" + tip + "后再试", null);
                        }
                    }

                    //密码方式登录，判断是否需要验证码
                    if (validCodeThreshold >= 0) {
                        //validCode大于等于登录失败次数需要校验验证码，防止暴力攻击
                        if (validCodeThreshold <= failedCnt) {
                            if (StringUtils.isEmpty(code)) {
                                return TypedResult.error(ErrorCode.INVALID_PARAM, "验证码不能为空", null);
                            }
                            if (!code.equals(securityConfig.getSupercode()) && !kaptcha.validate(key, code)) {
                                return TypedResult.error("验证码不正确", null);
                            }
                        }
                    }

                    //验证密码强度
                    Integer level = sysParamService.getParamInt(ParamKey.SYS_PASSWORD_STRONG_LEVEL);
                    StrongLevel sl = StrongLevel.from(level);
                    if (sl == null) {
                        return TypedResult.error(ErrorCode.ERROR_PASSWORD_STRONG_NOT_CONFIG, "", null);
                    }
                    //判断密码安全级别
                    boolean passwordLevel = StrongLevelUtil.isMatch(password, sl);
                    user.setPasswordLevel(passwordLevel);
                }
            }
            //登录成功
            if (isSuccess) {

                LoginUser loginUser = new LoginUser();
                loginUser.setUserName(userName);
                loginUser.setAuthorities(authorities);
                loginUser.setUser(user);
                tokenService.setUserAgent(loginUser);

                String token = tokenService.createToken(loginUser);
                response.setHeader(Constants.AUTHORIZATION, token);
                Cookie cookie = new Cookie(Constants.AUTHORIZATION, token);
                cookie.setPath("/");
                response.addCookie(cookie);
                response.setHeader("Access-Control-Expose-Headers", Constants.AUTHORIZATION);
                JSONObject data = new JSONObject();
                data.put("user", user);
                data.put("token", token);
                return TypedResult.success(data);
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
        return TypedResult.error("账号或密码错误", null);
    }

    /**
     * 登出系统
     *
     * @return 注销结果
     */
    @PostMapping("/logout")
    @Operation(summary = "登出系统")
    public TypedResult<String> logout() {
        SecurityUtil.logout();
        return TypedResult.success("退出成功！");
    }
}
