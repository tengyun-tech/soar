package com.soar.kaptcha.adapter.impl;

import com.google.code.kaptcha.impl.DefaultKaptcha;
import com.soar.util.CodeUtil;
import com.soar.kaptcha.KaptchaCode;
import com.soar.kaptcha.adapter.AbstractKaptchaImpl;
import com.soar.kaptcha.cache.KaptchaCache;
import com.soar.kaptcha.cache.manager.KaptchaCacheManager;
import com.soar.kaptcha.config.KaptchaProperties;
import com.soar.kaptcha.exception.KaptchaIsEmptyException;
import com.soar.kaptcha.exception.KaptchaTimeoutException;
import com.soar.sms.ISmsService;
import jakarta.validation.constraints.NotNull;
import org.springframework.context.annotation.DependsOn;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.awt.image.BufferedImage;

/**
 *  手机验证码实现类
 *
 * @author apple
 * @date 2022/03/23
 */
@Component("phoneKaptchaImpl")
@DependsOn({"smsService"})
public class PhoneKaptchaImpl extends AbstractKaptchaImpl {

    private final ISmsService smsService;

    public PhoneKaptchaImpl(ISmsService smsService, DefaultKaptcha phoneKaptcha, KaptchaCacheManager kaptchaCacheManager, KaptchaProperties kaptchaProperties) {
        super(phoneKaptcha, kaptchaProperties);
        this.smsService = smsService;
        setCacheManager(kaptchaCacheManager);
    }

    @Override
    public boolean validate(@NotNull String key, String code) {
        if (!StringUtils.hasLength(code) || !StringUtils.hasLength(code.trim())) {
            //需要验证的验证码不存在，用户未输入
            throw new KaptchaIsEmptyException();
        }
        String kaptchaCode = getKaptchaCode(key);

        if (kaptchaProperties.isCaseSensitivity()) {
            //区分大小写
            return kaptchaCode.equals(code);
        } else {
            //不区分大小写
            return kaptchaCode.equalsIgnoreCase(code);
        }
    }

    @Override
    public String getKaptchaCode(@NotNull String key) {
        KaptchaCache cache = kaptchaCacheManager.getCache((KaptchaProperties.PREFIX + "_" + this.kaptchaProperties.getType()).toUpperCase());
        String kaptcha = cache.getKaptcha(key);
        cache.removeKaptcha(key);
        if (!StringUtils.hasLength(kaptcha)) {
            //验证码不存在，已经过期
            throw new KaptchaTimeoutException();
        }
        return kaptcha;
    }

    @Override
    public BufferedImage render(String key) {
        return null;
    }

    @Override
    public KaptchaCode sendPhoneCode(String phone){
        String capText = CodeUtil.genCode(6);
        KaptchaCache cache = kaptchaCacheManager.getCache((KaptchaProperties.PREFIX + "_" + this.kaptchaProperties.getType()).toUpperCase());
        cache.saveKaptcha(phone, capText);

        boolean ret = smsService.sendPhoneCode(phone, capText);
        if(ret){
            return new KaptchaCode();
        }
        return null;
    }
}
