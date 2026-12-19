package com.soar.system.controller;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONArray;
import com.google.code.kaptcha.impl.DefaultKaptcha;
import com.soar.auth.model.JwtProperties;
import com.soar.auth.model.LoginUser;
import com.soar.auth.model.MyGrantedAuthority;
import com.soar.auth.model.MyUserDetails;
import com.soar.auth.service.TokenService;
import com.soar.cache.redis.ICacheService;
import com.soar.common.constants.Constants;
import com.soar.common.model.ErrorCode;
import com.soar.common.model.TypedResult;
import com.soar.core.config.ProjectConfig;
import com.soar.core.config.SecurityConfig;
import com.soar.core.exception.PasswordException;
import com.soar.kaptcha.adapter.Kaptcha;
import com.soar.kaptcha.adapter.impl.PhoneKaptchaImpl;
import com.soar.kaptcha.cache.manager.KaptchaCacheManager;
import com.soar.kaptcha.config.KaptchaProperties;
import com.soar.sms.ISmsService;
import com.soar.sms.SmsResponse;
import com.soar.sms.exception.UnsupportMethodException;
import com.soar.system.domain.SysApp;
import com.soar.system.domain.SysUser;
import com.soar.system.enums.LoginType;
import com.soar.system.enums.ParamKey;
import com.soar.system.service.ISysAppService;
import com.soar.system.service.ISysMenuService;
import com.soar.system.service.ISysParamService;
import com.soar.system.service.ISysRoleService;
import com.soar.system.service.ISysUserService;
import com.soar.system.service.PasswordService;
import com.soar.system.service.UserDetailsService;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LoginControllerTest {

    private final Kaptcha kaptcha = mock(Kaptcha.class);
    private final AuthenticationManager authenticationManager = mock(AuthenticationManager.class);
    private final ISysParamService paramService = mock(ISysParamService.class);
    private final ISysUserService userService = mock(ISysUserService.class);
    private final ISysAppService appService = mock(ISysAppService.class);
    private final TestUserDetailsService userDetailsService = new TestUserDetailsService();

    @Test
    void loginTestUsesTypedResponsesForProdGateAndSuccess() {
        ProjectConfig config = new ProjectConfig();
        config.setMode("prod");

        RecordingTokenService tokenService = new RecordingTokenService();
        LoginController controller = controller(tokenService, new TestPasswordService(appService), new TestPhoneKaptchaImpl());

        TypedResult<JSONObject> disabled = controller.loginTest("alice", "Aa123456!");

        SysUser user = user(2L, "alice");
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication(user, authorities()));

        config.setMode("dev");
        TypedResult<JSONObject> success = controller.loginTest("alice", "Aa123456!");

        assertThat(disabled.getCode()).isEqualTo(ErrorCode.ERROR.getCode());
        assertThat(disabled.getMsg()).isEqualTo("该API在非开发模式下禁止使用");
        assertThat(disabled.getData()).isNull();

        assertThat(success.getCode()).isZero();
        assertThat(success.getMsg()).isEmpty();
        assertThat(success.getData().getString("token")).isEqualTo("token-1");
        assertThat(((SysUser) success.getData().get("user")).getUserName()).isEqualTo("alice");
        assertThat(tokenService.loginUser.getUser().getUserName()).isEqualTo("alice");
    }

    @Test
    void loginPasswordUsesTypedResponsesForLockAndSuccess() {
        SysApp app = app("app-1", 5);
        when(appService.selectByAppid("app-1")).thenReturn(app);
        when(paramService.getParamInt(ParamKey.SYS_PASSWORD_MAX_WRONG_TIMES)).thenReturn(3);
        when(paramService.getParamInt(ParamKey.SYS_PASSWORD_WRONG_LOCK)).thenReturn(1);
        when(paramService.getParamInt(ParamKey.SYS_PASSWORD_STRONG_LEVEL)).thenReturn(1);

        TestPasswordService passwordService = new TestPasswordService(appService);
        RecordingTokenService tokenService = new RecordingTokenService();
        LoginController controller = controller(tokenService, passwordService, new TestPhoneKaptchaImpl());

        SysUser lockedUser = user(2L, "alice");
        lockedUser.setLoginFailedCnt(3);
        lockedUser.setLoginDate(new Date());
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication(lockedUser, authorities()));

        TypedResult<JSONObject> locked = controller.login(
                null, "alice", "cipher-1", null, null, request("app-1"), new MockHttpServletResponse()
        );

        SysUser successUser = user(2L, "alice");
        successUser.setLoginFailedCnt(0);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication(successUser, authorities()));

        MockHttpServletResponse response = new MockHttpServletResponse();
        TypedResult<JSONObject> success = controller.login(
                null, "alice", "cipher-2", null, null, request("app-1"), response
        );

        assertThat(locked.getCode()).isEqualTo(ErrorCode.ERROR_PASSWORD_LOCK.getCode());
        assertThat(locked.getMsg()).contains("账号临时锁定");
        assertThat(locked.getData()).isNull();

        assertThat(success.getCode()).isZero();
        assertThat(success.getData().getString("token")).isEqualTo("token-1");
        assertThat(((SysUser) success.getData().get("user")).isPasswordLevel()).isTrue();
        assertThat(response.getHeader(Constants.AUTHORIZATION)).isEqualTo("token-1");
        assertThat(findCookie(response, Constants.AUTHORIZATION)).isEqualTo("token-1");
    }

    @Test
    void loginPasswordRequiresCaptchaWhenThresholdReached() {
        SysApp app = app("app-1", 1);
        when(appService.selectByAppid("app-1")).thenReturn(app);
        when(paramService.getParamInt(ParamKey.SYS_PASSWORD_STRONG_LEVEL)).thenReturn(1);

        LoginController controller = controller(new RecordingTokenService(), new TestPasswordService(appService), new TestPhoneKaptchaImpl());

        SysUser user = user(2L, "alice");
        user.setLoginFailedCnt(1);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication(user, authorities()));

        TypedResult<JSONObject> result = controller.login(
                null, "alice", "cipher-1", "key-1", null, request("app-1"), new MockHttpServletResponse()
        );

        assertThat(result.getCode()).isEqualTo(ErrorCode.INVALID_PARAM.getCode());
        assertThat(result.getMsg()).isEqualTo("验证码不能为空");
        assertThat(result.getData()).isNull();
    }

    @Test
    void loginPhoneCodeUsesTypedResponsesForSuccessAndFallbackError() {
        SysApp app = app("app-1", 5);
        when(appService.selectByAppid("app-1")).thenReturn(app);

        TestPasswordService passwordService = new TestPasswordService(appService);
        RecordingTokenService tokenService = new RecordingTokenService();
        LoginController controller = controller(tokenService, passwordService, new TestPhoneKaptchaImpl());

        passwordService.exception = new PasswordException(ErrorCode.ERROR_PASSWORD_FORMAT);
        TypedResult<JSONObject> decryptError = controller.login(
                LoginType.PHONE_CODE.getCode(),
                "13800138000",
                "cipher-1",
                null,
                "SUPER",
                request("app-1"),
                new MockHttpServletResponse()
        );

        passwordService.exception = null;
        SysUser user = user(2L, "13800138000");
        when(userService.selectByPhone("13800138000")).thenReturn(user);
        userDetailsService.authorities = authorities();

        MockHttpServletResponse response = new MockHttpServletResponse();
        TypedResult<JSONObject> success = controller.login(
                LoginType.PHONE_CODE.getCode(),
                "13800138000",
                "cipher-2",
                null,
                "SUPER",
                request("app-1"),
                response
        );

        assertThat(decryptError.getCode()).isEqualTo(ErrorCode.ERROR.getCode());
        assertThat(decryptError.getMsg()).isEqualTo("账号或密码错误");
        assertThat(decryptError.getData()).isNull();

        assertThat(success.getCode()).isZero();
        assertThat(((SysUser) success.getData().get("user")).getUserName()).isEqualTo("13800138000");
        assertThat(response.getHeader(Constants.AUTHORIZATION)).isEqualTo("token-1");
        assertThat(tokenService.loginUser.getAuthorities()).hasSize(1);
    }

    @Test
    void logoutWithoutAuthenticationIsIdempotent() {
        SecurityContextHolder.clearContext();
        LoginController controller = controller(new RecordingTokenService(), new TestPasswordService(appService), new TestPhoneKaptchaImpl());

        TypedResult<String> result = controller.logout();

        assertThat(result.getCode()).isZero();
        assertThat(result.getMsg()).isEmpty();
        assertThat(result.getData()).isEqualTo("退出成功！");
    }

    private LoginController controller(TokenService tokenService, PasswordService passwordService, PhoneKaptchaImpl phoneKaptcha) {
        SecurityConfig securityConfig = new SecurityConfig();
        securityConfig.setSupercode("SUPER");
        return new LoginController(
                kaptcha,
                authenticationManager,
                tokenService,
                passwordService,
                paramService,
                securityConfig,
                phoneKaptcha,
                userService,
                appService,
                userDetailsService
        );
    }

    private MockHttpServletRequest request(String appid) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Appid", appid);
        return request;
    }

    private SysApp app(String appid, Integer validCode) {
        SysApp app = new SysApp();
        app.setAppid(appid);
        app.setAppkey("app-key");
        app.setPlatprikey("private-key");
        app.setValidCode(validCode);
        return app;
    }

    private SysUser user(Long id, String userName) {
        SysUser user = new SysUser();
        user.setId(id);
        user.setUserName(userName);
        user.setDelFlag(0);
        return user;
    }

    private UsernamePasswordAuthenticationToken authentication(SysUser user, List<MyGrantedAuthority> authorities) {
        return new UsernamePasswordAuthenticationToken(new MyUserDetails(user, authorities), null, authorities);
    }

    private List<MyGrantedAuthority> authorities() {
        return List.of(new MyGrantedAuthority().permission(10L, "system:user:list", "用户查看"));
    }

    private String findCookie(MockHttpServletResponse response, String name) {
        for (Cookie cookie : response.getCookies()) {
            if (name.equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }

    static class RecordingTokenService extends TokenService {
        private LoginUser loginUser;

        RecordingTokenService() {
            super(mock(ICacheService.class), new JwtProperties());
        }

        @Override
        public String createToken(LoginUser loginUser) {
            this.loginUser = loginUser;
            return "token-1";
        }

        @Override
        public void setUserAgent(LoginUser loginUser) {
            this.loginUser = loginUser;
        }
    }

    static class TestPasswordService extends PasswordService {
        private String decrypted = "Aa123456!";
        private PasswordException exception;

        TestPasswordService(ISysAppService appService) {
            super(appService);
        }

        @Override
        public String decrypt(SysApp app, String encText) throws PasswordException {
            if (exception != null) {
                throw exception;
            }
            return decrypted;
        }
    }

    static class TestPhoneKaptchaImpl extends PhoneKaptchaImpl {
        TestPhoneKaptchaImpl() {
            super(new NoopSmsService(), new DefaultKaptcha(), new NoopKaptchaCacheManager(), new KaptchaProperties());
        }

        @Override
        public boolean validate(String key, String code) {
            return true;
        }
    }

    static class NoopSmsService implements ISmsService {
        @Override
        public boolean sendPhoneCode(String phone, String code) {
            return true;
        }

        @Override
        public SmsResponse sendMsg(String templateId, String phone, Map<String, String> data) {
            return null;
        }

        @Override
        public SmsResponse sendMsg(String templateId, String phone, JSONObject data) {
            return null;
        }

        @Override
        public SmsResponse sendMsg(String phone, String msg) throws UnsupportMethodException {
            return null;
        }

        @Override
        public List<SmsResponse> sendBatchMsg(String templateId, List<String> phones, List<Map<String, String>> datas) {
            return List.of();
        }

        @Override
        public List<SmsResponse> sendBatchMsg(String templateId, List<String> phones, JSONArray datas) {
            return List.of();
        }

        @Override
        public List<SmsResponse> sendBatchMsg(List<String> phones, String msg) throws UnsupportMethodException {
            return List.of();
        }
    }

    static class NoopKaptchaCacheManager implements KaptchaCacheManager {
        @Override
        public com.soar.kaptcha.cache.KaptchaCache getCache(String key) {
            return null;
        }
    }

    static class TestUserDetailsService extends UserDetailsService {
        private List<MyGrantedAuthority> authorities = List.of();

        TestUserDetailsService() {
            super(mock(ISysUserService.class), mock(ISysRoleService.class), mock(ISysMenuService.class));
        }

        @Override
        public List<MyGrantedAuthority> getAuthorities(Long userId, boolean isAdmin) {
            return authorities;
        }
    }
}
