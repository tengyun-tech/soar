package com.soar.system.controller;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.code.kaptcha.impl.DefaultKaptcha;
import com.soar.common.constants.Constants;
import com.soar.common.model.TypedListData;
import com.soar.common.model.TypedResult;
import com.soar.common.service.IEmailService;
import com.soar.kaptcha.KaptchaCode;
import com.soar.kaptcha.adapter.Kaptcha;
import com.soar.kaptcha.adapter.impl.PhoneKaptchaImpl;
import com.soar.kaptcha.cache.CacheType;
import com.soar.kaptcha.cache.KaptchaCache;
import com.soar.kaptcha.cache.manager.KaptchaCacheManager;
import com.soar.kaptcha.config.KaptchaProperties;
import com.soar.sms.ISmsService;
import com.soar.sms.SmsResponse;
import com.soar.sms.exception.UnsupportMethodException;
import com.soar.system.domain.SysApp;
import com.soar.system.domain.SysArea;
import com.soar.system.domain.SysUser;
import com.soar.system.domain.SysUserSetting;
import com.soar.system.service.ISysAppService;
import com.soar.system.service.ISysAreaService;
import com.soar.system.service.ISysParamService;
import com.soar.system.service.ISysUserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;

import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CommonControllerTest {

    private final ISysAppService sysAppService = mock(ISysAppService.class);
    private final ISysParamService sysParamService = mock(ISysParamService.class);
    private final IEmailService emailService = mock(IEmailService.class);
    private final ISysUserService sysUserService = mock(ISysUserService.class);
    private final ISysAreaService sysAreaService = mock(ISysAreaService.class);

    private final FakeSmsService smsService = new FakeSmsService();
    private final InMemoryKaptchaCache cache = new InMemoryKaptchaCache();

    private PhoneKaptchaImpl phoneKaptchaImpl;
    private StaticKaptcha kaptcha;
    private TestableCommonController controller;

    @BeforeEach
    void setUp() {
        phoneKaptchaImpl = new PhoneKaptchaImpl(
                smsService,
                new DefaultKaptcha(),
                new SingleCacheManager(cache),
                properties()
        );
        kaptcha = new StaticKaptcha();
        controller = new TestableCommonController(
                sysAppService,
                sysParamService,
                emailService,
                sysUserService,
                sysAreaService,
                phoneKaptchaImpl
        );
        ReflectionTestUtils.setField(controller, "kaptcha", kaptcha);
    }

    @Test
    void returnsTypedCaptchaImageResponse() {
        KaptchaCode code = new KaptchaCode();
        code.setKey("captcha-key");
        code.setBase64Image("data:image/png;base64,abc");
        kaptcha.nextCode = code;

        TypedResult<Object> response = controller.getKaptchaImage();

        assertThat(response.getCode()).isZero();
        assertThat(response.getMsg()).isEmpty();
        assertThat(response.getData()).isSameAs(code);
    }

    @Test
    void returnsTypedCaptchaPhoneResponseForSuccessAndFailure() {
        smsService.sendResult = true;
        TypedResult<Boolean> success = controller.getKaptchaPhone("13800138000");

        smsService.sendResult = false;
        TypedResult<Boolean> failure = controller.getKaptchaPhone("13900139000");

        assertThat(success.getCode()).isZero();
        assertThat(success.getMsg()).isEqualTo("发送成功");
        assertThat(success.getData()).isTrue();

        assertThat(failure.getCode()).isEqualTo(1);
        assertThat(failure.getMsg()).isEqualTo("发送失败");
        assertThat(failure.getData()).isFalse();
    }

    @Test
    void returnsTypedEmailCodeResponseForSuccessAndFailure() {
        when(emailService.sendCode("ok@example.com")).thenReturn(true);
        when(emailService.sendCode("fail@example.com")).thenReturn(false);

        TypedResult<Boolean> success = controller.emailCode("ok@example.com");
        TypedResult<Boolean> failure = controller.emailCode("fail@example.com");

        assertThat(success.getCode()).isZero();
        assertThat(success.getData()).isTrue();

        assertThat(failure.getCode()).isEqualTo(1);
        assertThat(failure.getMsg()).isEqualTo("发送失败");
        assertThat(failure.getData()).isFalse();
    }

    @Test
    void returnsTypedProjectInfoAndInitAppDataResponses() {
        SysUserSetting userSetting = new SysUserSetting();
        userSetting.setSkin("ocean");
        controller.userId = 99L;
        controller.userSetting = userSetting;

        SysApp app = new SysApp();
        app.setAppid("app-1");
        app.setAppkey("secret");
        when(sysAppService.selectByAppid("app-1")).thenReturn(app);
        when(sysParamService.selectByCode(Constants.DEFAULT_SKIN_CONFIG_KEY)).thenReturn("default-skin");

        TypedResult<JSONObject> projectInfo = controller.getProjectInfo();
        TypedResult<Map<String, Object>> initSuccess = controller.initAppData("app-1", "secret");
        TypedResult<Map<String, Object>> initMissing = controller.initAppData("missing", "secret");
        TypedResult<Map<String, Object>> initWrongKey = controller.initAppData("app-1", "wrong");

        assertThat(projectInfo.getCode()).isZero();
        assertThat(projectInfo.getData().getString("skin")).isEqualTo("ocean");

        assertThat(initSuccess.getCode()).isZero();
        assertThat(initSuccess.getData()).containsEntry("app", app);

        assertThat(initMissing.getCode()).isEqualTo(1);
        assertThat(initMissing.getMsg()).isEqualTo("appid不正确");
        assertThat(initMissing.getData()).isNull();

        assertThat(initWrongKey.getCode()).isEqualTo(1);
        assertThat(initWrongKey.getMsg()).isEqualTo("appkey不正确");
        assertThat(initWrongKey.getData()).isNull();
    }

    @Test
    void returnsTypedResetPasswordAndNativePlaceResponses() {
        SysUser phoneUser = new SysUser();
        phoneUser.setId(11L);
        phoneUser.setUserName("phone-user");
        SysUser emailUser = new SysUser();
        emailUser.setId(12L);
        emailUser.setUserName("email-user");

        when(sysUserService.selectByPhone("13800138000")).thenReturn(phoneUser);
        when(sysUserService.selectByEmail("coder@example.com")).thenReturn(emailUser);
        when(sysUserService.resetUserPwd(11L)).thenReturn(true);
        when(sysUserService.resetUserPwd(12L)).thenReturn(false);

        controller.decryptedPasswords.put("app-1:enc-phone", "plain-phone");
        controller.decryptedPasswords.put("app-1:enc-email", "plain-email");

        cache.saveKaptcha("13800138000", "654321");
        when(emailService.isValidCode("coder@example.com", "888888")).thenReturn(true);

        SysArea province = new SysArea();
        province.setName("北京");
        when(sysAreaService.selectList(null, null, 0, null, null, null)).thenReturn(List.of(province));

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(Constants.APP_ID, "app-1");

        TypedResult<Boolean> phoneReset = controller.resetPwdByPhone(request, "13800138000", "654321", "enc-phone");
        TypedResult<Boolean> emailReset = controller.resetPwdByEmail(request, "coder@example.com", "888888", "enc-email");
        TypedResult<TypedListData<SysArea>> nativePlace = controller.nativePlace();

        assertThat(phoneReset.getCode()).isZero();
        assertThat(phoneReset.getMsg()).isEqualTo("密码设置成功");
        assertThat(phoneReset.getData()).isTrue();
        assertThat(phoneUser.getPassword()).isEqualTo("plain-phone");
        assertThat(controller.lastLogoutUserName).isEqualTo("phone-user");

        assertThat(emailReset.getCode()).isEqualTo(1);
        assertThat(emailReset.getMsg()).isEqualTo("密码设置失败");
        assertThat(emailReset.getData()).isFalse();
        assertThat(emailUser.getPassword()).isEqualTo("plain-email");

        assertThat(nativePlace.getCode()).isZero();
        assertThat(nativePlace.getData().getRows()).containsExactly(province);
        assertThat(nativePlace.getData().getTotal()).isEqualTo(1);
    }

    private KaptchaProperties properties() {
        KaptchaProperties properties = new KaptchaProperties();
        KaptchaProperties.KaptchaCache cacheProperties = new KaptchaProperties.KaptchaCache();
        cacheProperties.setType(CacheType.SESSION);
        properties.setCache(cacheProperties);
        return properties;
    }

    static class StaticKaptcha implements Kaptcha {
        private KaptchaCode nextCode;

        @Override
        public BufferedImage render(String key) {
            return null;
        }

        @Override
        public KaptchaCode render() {
            return nextCode;
        }

        @Override
        public String writeImageCode(HttpServletResponse response) {
            return nextCode == null ? null : nextCode.getKey();
        }

        @Override
        public KaptchaCode writeBase64Code() {
            return nextCode;
        }

        @Override
        public KaptchaCode sendPhoneCode(String phone) {
            return nextCode;
        }

        @Override
        public boolean validate(String key, String code) {
            return false;
        }

        @Override
        public String getKaptchaCode(String key) {
            return null;
        }

        @Override
        public void setCacheManager(KaptchaCacheManager kaptchaCacheManager) {
        }
    }

    static class SingleCacheManager implements KaptchaCacheManager {
        private final KaptchaCache cache;

        SingleCacheManager(KaptchaCache cache) {
            this.cache = cache;
        }

        @Override
        public KaptchaCache getCache(String key) {
            return cache;
        }
    }

    static class InMemoryKaptchaCache implements KaptchaCache {
        private final Map<String, String> values = new HashMap<>();

        @Override
        public void init() {
        }

        @Override
        public void destroy() {
            values.clear();
        }

        @Override
        public CacheType getCacheType() {
            return CacheType.SESSION;
        }

        @Override
        public void saveKaptcha(String key, String code) {
            values.put(key, code);
        }

        @Override
        public String getKaptcha(String key) {
            return values.get(key);
        }

        @Override
        public void removeKaptcha(String key) {
            values.remove(key);
        }
    }

    static class FakeSmsService implements ISmsService {
        private boolean sendResult;

        @Override
        public boolean sendPhoneCode(String phone, String code) {
            return sendResult;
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

    static class TestableCommonController extends CommonController {
        private Long userId;
        private SysUserSetting userSetting;
        private String lastLogoutUserName;
        private final Map<String, String> decryptedPasswords = new HashMap<>();

        TestableCommonController(
                ISysAppService sysAppService,
                ISysParamService sysParamService,
                IEmailService emailService,
                ISysUserService sysUserService,
                ISysAreaService sysAreaService,
                PhoneKaptchaImpl phoneKaptchaImpl
        ) {
            super(
                    sysAppService,
                    sysParamService,
                    emailService,
                    sysUserService,
                    null,
                    sysAreaService,
                    phoneKaptchaImpl
            );
        }

        @Override
        public Long getUserId() {
            return userId;
        }

        @Override
        protected SysUserSetting getUserSetting(Long userId) {
            return userSetting;
        }

        @Override
        protected String getAppid(HttpServletRequest request) {
            return request.getHeader(Constants.APP_ID);
        }

        @Override
        protected String decryptPassword(String appid, String password) {
            return decryptedPasswords.getOrDefault(appid + ":" + password, password);
        }

        @Override
        protected void logoutUser(String userName) {
            this.lastLogoutUserName = userName;
        }
    }
}
