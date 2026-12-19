package com.soar.kaptcha.adapter.impl;

import com.google.code.kaptcha.impl.DefaultKaptcha;
import com.soar.kaptcha.adapter.AbstractKaptchaImpl;
import com.soar.kaptcha.cache.KaptchaCache;
import com.soar.kaptcha.cache.manager.KaptchaCacheManager;
import com.soar.kaptcha.config.KaptchaProperties;
import com.soar.kaptcha.exception.KaptchaCacheException;
import com.soar.kaptcha.exception.KaptchaIsEmptyException;
import com.soar.kaptcha.exception.KaptchaRenderException;
import com.soar.kaptcha.exception.KaptchaTimeoutException;
import jakarta.validation.constraints.NotNull;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.awt.image.BufferedImage;

/**
 * 默认随机验证码实现类
 *
 * @author apple
 * @date 2022/03/23
 */
@Component("defaultKaptchaImpl")
public class DefaultKaptchaImpl extends AbstractKaptchaImpl {

    public DefaultKaptchaImpl(DefaultKaptcha defaultKaptcha, KaptchaCacheManager kaptchaCacheManager, KaptchaProperties kaptchaProperties) {
        super(defaultKaptcha, kaptchaProperties);
        setCacheManager(kaptchaCacheManager);
    }

    @Override
    public BufferedImage render(@NotNull String key) {
        String capText = defaultKaptcha.createText();
        KaptchaCache cache = kaptchaCacheManager.getCache((KaptchaProperties.PREFIX + "_" + this.kaptchaProperties.getType()).toUpperCase());
        try {
            cache.saveKaptcha(key, capText);
        } catch (Exception e) {
            throw new KaptchaCacheException(e);
        }
        try {
            return defaultKaptcha.createImage(capText);
        } catch (Exception e) {
            throw new KaptchaRenderException(e);
        }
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
}
