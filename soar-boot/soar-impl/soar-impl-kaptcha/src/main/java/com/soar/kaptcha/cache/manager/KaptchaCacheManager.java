package com.soar.kaptcha.cache.manager;

import com.soar.kaptcha.cache.KaptchaCache;
import com.soar.kaptcha.exception.KaptchaCacheException;

/**
 * 验证码缓存管理器
 *
 * @author apple
 * @date 2022/03/23
 */
public interface KaptchaCacheManager {
    /**
     * 获取一个缓存对象
     *
     * @param key 缓存对象的key
     * @return 验证码缓存对象
     * @throws KaptchaCacheException 验证码缓存异常
     */
    KaptchaCache getCache(String key) throws KaptchaCacheException;
}
