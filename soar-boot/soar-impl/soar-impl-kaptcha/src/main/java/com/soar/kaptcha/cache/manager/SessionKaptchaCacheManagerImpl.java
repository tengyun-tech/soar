package com.soar.kaptcha.cache.manager;

import com.soar.kaptcha.cache.KaptchaCache;
import com.soar.kaptcha.cache.impl.SessionKaptchaCache;
import com.soar.kaptcha.exception.KaptchaCacheException;

/**
 * 默认缓存管理器
 *
 * @author apple
 * @date 2022/03/23
 */
public class SessionKaptchaCacheManagerImpl extends AbstractKaptchaCacheManager {

    private final SessionKaptchaCache sessionKaptchaCache;

    public SessionKaptchaCacheManagerImpl(SessionKaptchaCache sessionKaptchaCache) {
        this.sessionKaptchaCache = sessionKaptchaCache;
    }

    @Override
    KaptchaCache createCache(String key) throws KaptchaCacheException {
        sessionKaptchaCache.setPrefix(key);
        return sessionKaptchaCache;
    }
}
