package com.soar.kaptcha.cache;

import com.soar.kaptcha.config.KaptchaProperties;

/**
 * 验证码缓存抽象处理类
 *
 * @author apple
 * @date 2022/03/23
 */
public abstract class AbstractKaptchaCache implements KaptchaCache {
    private final KaptchaProperties.KaptchaCache cache;
    private String prefix;

    public void setPrefix(String prefix) {
        this.prefix = prefix;
    }

    protected String getPrefix() {
        return prefix;
    }

    protected KaptchaProperties.KaptchaCache getKaptchaCacheProperties() {
        return cache;
    }

    public AbstractKaptchaCache(KaptchaProperties.KaptchaCache cache) {
        this.cache = cache;
    }

    @Override
    public CacheType getCacheType() {
        return cache.getType();
    }

    @Override
    public void init() {

    }

    @Override
    public void destroy() {
    }
}
