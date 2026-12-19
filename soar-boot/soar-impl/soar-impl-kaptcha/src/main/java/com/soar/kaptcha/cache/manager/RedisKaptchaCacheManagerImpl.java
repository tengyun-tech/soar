package com.soar.kaptcha.cache.manager;

import com.soar.kaptcha.cache.KaptchaCache;
import com.soar.kaptcha.cache.impl.RedisKaptchaCache;
import com.soar.kaptcha.exception.KaptchaCacheException;

/**
 * 默认缓存管理器
 *
 * @author apple
 * @date 2022/03/23
 */
public class RedisKaptchaCacheManagerImpl extends AbstractKaptchaCacheManager {

    private final RedisKaptchaCache redisKaptchaCache;

    public RedisKaptchaCacheManagerImpl(RedisKaptchaCache redisKaptchaCache) {
        this.redisKaptchaCache = redisKaptchaCache;
    }

    @Override
    KaptchaCache createCache(String key) throws KaptchaCacheException {
        try {
            redisKaptchaCache.setPrefix(key);
            return redisKaptchaCache;
        } catch (Exception e) {
            throw new KaptchaCacheException();
        }
    }
}
