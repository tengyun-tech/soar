package com.soar.kaptcha.controller;

import com.google.code.kaptcha.impl.DefaultKaptcha;
import com.soar.common.model.ErrorCode;
import com.soar.common.model.TypedResult;
import com.soar.common.service.IEmailService;
import com.soar.kaptcha.KaptchaCode;
import com.soar.kaptcha.adapter.Kaptcha;
import com.soar.kaptcha.adapter.impl.PhoneKaptchaImpl;
import com.soar.kaptcha.cache.manager.KaptchaCacheManager;
import com.soar.kaptcha.config.KaptchaProperties;
import com.soar.sms.ISmsService;
import com.soar.sms.SmsResponse;
import com.soar.sms.exception.UnsupportMethodException;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class KaptchaControllerTest {

    private final Kaptcha kaptcha = mock(Kaptcha.class);
    private final IEmailService emailService = mock(IEmailService.class);

    @Test
    void imagePhoneAndEmailUseTypedResponses() {
        KaptchaCode imageCode = new KaptchaCode();
        imageCode.setKey("img-key");
        imageCode.setBase64Image("data:image/png;base64,abc");
        when(kaptcha.writeBase64Code()).thenReturn(imageCode);
        when(emailService.sendCode("a@example.com")).thenReturn(true);

        TestPhoneKaptchaImpl phoneKaptcha = new TestPhoneKaptchaImpl();
        phoneKaptcha.code = new KaptchaCode();
        phoneKaptcha.code.setKey("phone-key");

        KaptchaController controller = new TestableKaptchaController(kaptcha, phoneKaptcha, emailService, new NoopSmsService());

        TypedResult<KaptchaCode> image = controller.getKaptchaImage();
        TypedResult<Void> phone = controller.getKaptchaPhone("13800138000");
        TypedResult<Void> email = controller.getKaptchaEmail("a@example.com");

        assertThat(image.getCode()).isZero();
        assertThat(image.getData().getKey()).isEqualTo("img-key");

        assertThat(phone.getCode()).isZero();
        assertThat(phone.getMsg()).isEqualTo("发送成功");
        assertThat(phone.getData()).isNull();

        assertThat(email.getCode()).isZero();
        assertThat(email.getMsg()).isEqualTo("发送成功");
        assertThat(email.getData()).isNull();
    }

    @Test
    void phoneAndEmailCoverDisabledAndFailurePaths() {
        when(emailService.sendCode("b@example.com")).thenReturn(false);

        TestPhoneKaptchaImpl failedPhoneKaptcha = new TestPhoneKaptchaImpl();
        failedPhoneKaptcha.code = null;

        KaptchaController noSmsController = new TestableKaptchaController(kaptcha, failedPhoneKaptcha, emailService, null);
        KaptchaController failedController = new TestableKaptchaController(kaptcha, failedPhoneKaptcha, emailService, new NoopSmsService());

        TypedResult<Void> noSms = noSmsController.getKaptchaPhone("13800138000");
        TypedResult<Void> phoneFailed = failedController.getKaptchaPhone("13800138000");
        TypedResult<Void> emailFailed = failedController.getKaptchaEmail("b@example.com");

        assertThat(noSms.getCode()).isEqualTo(ErrorCode.ERROR.getCode());
        assertThat(noSms.getMsg()).isEqualTo("发送手机验证码功能未开启");
        assertThat(noSms.getData()).isNull();

        assertThat(phoneFailed.getCode()).isEqualTo(ErrorCode.ERROR.getCode());
        assertThat(phoneFailed.getMsg()).isEqualTo("发送失败");
        assertThat(phoneFailed.getData()).isNull();

        assertThat(emailFailed.getCode()).isEqualTo(ErrorCode.ERROR.getCode());
        assertThat(emailFailed.getMsg()).isEqualTo("发送失败");
        assertThat(emailFailed.getData()).isNull();
    }

    static class TestableKaptchaController extends KaptchaController {
        private final ISmsService smsService;

        TestableKaptchaController(Kaptcha kaptcha, PhoneKaptchaImpl phoneKaptchaImpl, IEmailService emailService, ISmsService smsService) {
            super(kaptcha, phoneKaptchaImpl, emailService);
            this.smsService = smsService;
        }

        @Override
        protected ISmsService resolveSmsService() {
            return smsService;
        }
    }

    static class TestPhoneKaptchaImpl extends PhoneKaptchaImpl {
        private KaptchaCode code;

        TestPhoneKaptchaImpl() {
            super(new NoopSmsService(), new DefaultKaptcha(), new NoopKaptchaCacheManager(), new KaptchaProperties());
        }

        @Override
        public KaptchaCode sendPhoneCode(String phone) {
            return code;
        }
    }

    static class NoopKaptchaCacheManager implements KaptchaCacheManager {
        @Override
        public com.soar.kaptcha.cache.KaptchaCache getCache(String key) {
            return null;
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
        public SmsResponse sendMsg(String templateId, String phone, com.alibaba.fastjson.JSONObject data) {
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
        public List<SmsResponse> sendBatchMsg(String templateId, List<String> phones, com.alibaba.fastjson.JSONArray datas) {
            return List.of();
        }

        @Override
        public List<SmsResponse> sendBatchMsg(List<String> phones, String msg) throws UnsupportMethodException {
            return List.of();
        }
    }
}
