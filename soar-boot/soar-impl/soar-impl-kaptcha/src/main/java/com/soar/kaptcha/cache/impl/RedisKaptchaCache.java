package com.soar.kaptcha.cache.impl;

import com.soar.kaptcha.cache.AbstractKaptchaCache;
import com.soar.kaptcha.config.KaptchaProperties;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.concurrent.TimeUnit;

/**
 * redis实现kaptcha缓存
 *
 * @author apple
 * @date 2022/03/23
 */
public class RedisKaptchaCache extends AbstractKaptchaCache {
    private final StringRedisTemplate redisTemplate;


    public RedisKaptchaCache(StringRedisTemplate redisTemplate, KaptchaProperties.KaptchaCache cache) {
        super(cache);
        this.redisTemplate = redisTemplate;
    }

    @Override
    public void saveKaptcha(String key, String code) {
        redisTemplate.opsForValue().set(getPrefix() + ":" + key, code, getKaptchaCacheProperties().getCacheTimeOut(), TimeUnit.MILLISECONDS);
    }

    @Override
    public String getKaptcha(String key) {
        return redisTemplate.opsForValue().get(getPrefix() + ":" + key);
    }

    @Override
    public void removeKaptcha(String key) {
        redisTemplate.delete(getPrefix() + ":" + key);
    }
}
