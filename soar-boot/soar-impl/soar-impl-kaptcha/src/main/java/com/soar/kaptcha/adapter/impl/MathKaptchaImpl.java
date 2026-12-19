package com.soar.kaptcha.adapter.impl;

import com.google.code.kaptcha.impl.DefaultKaptcha;
import com.soar.kaptcha.adapter.AbstractKaptchaImpl;
import com.soar.kaptcha.cache.KaptchaCache;
import com.soar.kaptcha.cache.manager.KaptchaCacheManager;
import com.soar.kaptcha.config.KaptchaProperties;
import com.soar.kaptcha.exception.KaptchaIsEmptyException;
import com.soar.kaptcha.exception.KaptchaTimeoutException;
import jakarta.validation.constraints.NotNull;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.awt.image.BufferedImage;

/**
 * 数学计算验证码组件实现类
 *
 * @author apple
 * @date 2022/03/23
 */
@Component("mathKaptchaImpl")
public class MathKaptchaImpl extends AbstractKaptchaImpl {

    public MathKaptchaImpl(DefaultKaptcha mathKaptcha, KaptchaCacheManager kaptchaCacheManager, KaptchaProperties kaptchaProperties) {
        super(mathKaptcha, kaptchaProperties);
        setCacheManager(kaptchaCacheManager);
    }

    @Override
    public BufferedImage render(String key) {
        String capText = defaultKaptcha.createText();
        String capStr = capText.substring(0, capText.lastIndexOf("@"));
        String code = capText.substring(capText.lastIndexOf("@") + 1);
        KaptchaCache cache = kaptchaCacheManager.getCache((KaptchaProperties.PREFIX + "_" + this.kaptchaProperties.getType()).toUpperCase());
        cache.saveKaptcha(key, code);
        return defaultKaptcha.createImage(capStr);
    }

    @Override
    public boolean validate(@NotNull String key, String code) {
        if (!StringUtils.hasLength(code) || !StringUtils.hasLength(code.trim())) {
            //需要验证的验证码不存在，用户未输入
            throw new KaptchaIsEmptyException();
        }

        String kaptchaCode = getKaptchaCode(key);
        return kaptchaCode.equalsIgnoreCase(code);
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
}
