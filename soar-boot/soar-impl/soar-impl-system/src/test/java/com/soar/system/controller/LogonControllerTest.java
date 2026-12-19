package com.soar.system.controller;

import com.soar.common.model.ErrorCode;
import com.soar.common.model.TypedResult;
import com.soar.common.service.IEmailService;
import com.soar.core.exception.PasswordException;
import com.soar.system.domain.SysApp;
import com.soar.system.domain.SysUser;
import com.soar.system.enums.ParamKey;
import com.soar.system.service.ISysAppService;
import com.soar.system.service.ISysParamService;
import com.soar.system.service.ISysUserService;
import com.soar.system.service.PasswordService;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LogonControllerTest {

    private final ISysUserService userService = mock(ISysUserService.class);
    private final ISysAppService appService = mock(ISysAppService.class);
    private final ISysParamService paramService = mock(ISysParamService.class);
    private final IEmailService emailService = mock(IEmailService.class);

    @Test
    void logonPhoneUsesTypedResponsesForValidationAndSuccess() {
        SysApp app = app("app-1", "miniapp");
        when(appService.selectByAppid("app-1")).thenReturn(app);

        LogonController controller = new LogonController(
                userService,
                appService,
                paramService,
                new TestPasswordService(appService),
                emailService
        );

        TypedResult<SysUser> missingAppid = controller.logon_phone(new MockHttpServletRequest(), "13800138000", "1234", "visitor");

        MockHttpServletRequest request = request("app-1");
        TypedResult<SysUser> success = controller.logon_phone(request, "13800138000", "1234", "");

        assertThat(missingAppid.getCode()).isEqualTo(ErrorCode.INVALID_PARAM.getCode());
        assertThat(missingAppid.getMsg()).isEqualTo("appid不能为空");
        assertThat(missingAppid.getData()).isNull();

        assertThat(success.getCode()).isZero();
        assertThat(success.getData().getUserName()).isEqualTo("13800138000");
        assertThat(success.getData().getUserType()).isEqualTo("miniapp");
        assertThat(success.getData().getPassword()).isNull();
    }

    @Test
    void logonUserCoversInvalidCodeDecryptFailureAndSuccess() throws Exception {
        SysApp app = app("app-1", "miniapp");
        when(appService.selectByAppid("app-1")).thenReturn(app);
        when(paramService.getParamInt(ParamKey.SYS_PASSWORD_STRONG_LEVEL)).thenReturn(0);
        when(emailService.isValidCode("key-1", "8888")).thenReturn(false);
        when(emailService.isValidCode("key-2", "9999")).thenReturn(true);

        TestPasswordService passwordService = new TestPasswordService(appService);
        LogonController controller = new LogonController(
                userService,
                appService,
                paramService,
                passwordService,
                emailService
        );

        MockHttpServletRequest request = request("app-1");

        TypedResult<SysUser> invalidCode = controller.logon_user(
                request, "alice", "13800138000", "a@example.com", "key-1", "8888", "cipher-1", ""
        );

        passwordService.exception = new PasswordException(ErrorCode.ERROR_PASSWORD_FORMAT);
        TypedResult<SysUser> decryptError = controller.logon_user(
                request, "alice", "13800138000", "a@example.com", "key-2", "9999", "cipher-2", ""
        );

        passwordService.exception = null;
        passwordService.decrypted = "plain-password";
        doAnswer(invocation -> {
            SysUser user = invocation.getArgument(0);
            user.setSalt("secret");
            return null;
        }).when(userService).logon(org.mockito.ArgumentMatchers.any(SysUser.class));

        TypedResult<SysUser> success = controller.logon_user(
                request, "alice", "13800138000", "a@example.com", "key-2", "9999", "cipher-3", ""
        );

        assertThat(invalidCode.getCode()).isEqualTo(ErrorCode.ERROR.getCode());
        assertThat(invalidCode.getMsg()).isEqualTo("验证码不正确");
        assertThat(invalidCode.getData()).isNull();

        assertThat(decryptError.getCode()).isEqualTo(ErrorCode.ERROR_PASSWORD_FORMAT.getCode());
        assertThat(decryptError.getMsg()).isEqualTo(ErrorCode.ERROR_PASSWORD_FORMAT.getName());
        assertThat(decryptError.getData()).isNull();

        assertThat(success.getCode()).isZero();
        assertThat(success.getData().getUserName()).isEqualTo("alice");
        assertThat(success.getData().getUserType()).isEqualTo("miniapp");
        assertThat(success.getData().getPassword()).isNull();
        assertThat(success.getData().getSalt()).isNull();
    }

    private MockHttpServletRequest request(String appid) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Appid", appid);
        return request;
    }

    private SysApp app(String appid, String type) {
        SysApp app = new SysApp();
        app.setAppid(appid);
        app.setType(type);
        app.setAppkey("app-key");
        app.setPlatprikey("private-key");
        return app;
    }

    static class TestPasswordService extends PasswordService {
        private String decrypted = "plain-password";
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
}
