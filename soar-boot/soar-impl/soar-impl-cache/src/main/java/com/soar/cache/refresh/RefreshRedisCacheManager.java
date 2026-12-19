package com.soar.cache.refresh;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.cache.RedisCache;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.cache.RedisCacheWriter;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.util.CollectionUtils;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 自定义的redis缓存管理器
 * 支持方法上配置过期时间
 * 支持热加载缓存：缓存即将过期时主动刷新缓存
 *
 * @author yuhao.wang
 */
public class RefreshRedisCacheManager extends RedisCacheManager {
    private static final Logger log = LoggerFactory.getLogger(RefreshRedisCacheManager.class);

    // 0 - never expire
    private long defaultExpiration = 0;
    private long defaultPreload = 0;
    private Map<String, CacheTime> cacheTimes = null;

    private final RedisCacheWriter cacheWriter;
    private final RedisCacheConfiguration defaultCacheConfig;
    private final RedisTemplate<String, Object> redisTemplate;

    public RefreshRedisCacheManager(RedisCacheWriter cacheWriter, RedisCacheConfiguration defaultCacheConfiguration, RedisTemplate<String, Object> redisTemplate, String[] cacheNames) {
        super(cacheWriter, defaultCacheConfiguration, cacheNames);
        this.cacheWriter = cacheWriter;
        this.defaultCacheConfig = defaultCacheConfiguration;
        this.redisTemplate = redisTemplate;
    }

    public RedisCacheManager getInstance() {
        return this;
    }

    /**
     * 获取过期时间
     *
     * @return
     */
    public long getExpirationSecondTime(String name) {
        if (StringUtils.isEmpty(name)) {
            return 0;
        }

        CacheTime cacheTime = null;
        if (!CollectionUtils.isEmpty(cacheTimes)) {
            cacheTime = cacheTimes.get(name);
        }
        Long expiration = cacheTime != null ? cacheTime.getExpirationSecondTime() : defaultExpiration;
        return expiration < 0 ? 0 : expiration;
    }

    /**
     * 获取自动刷新时间
     *
     * @return
     */
    private long getPreloadSecondTime(String name) {
        // 自动刷新时间，默认是0
        CacheTime cacheTime = null;
        if (!CollectionUtils.isEmpty(cacheTimes)) {
            cacheTime = cacheTimes.get(name);
        }
        Long preloadSecondTime = cacheTime != null ? cacheTime.getPreloadSecondTime() : defaultPreload;
        return preloadSecondTime < 0 ? 0 : preloadSecondTime;
    }

    @Override
    protected RedisCache createRedisCache(String name, RedisCacheConfiguration cacheConfig) {
        // 有效时间，初始化获取默认的有效时间
        Long expirationSecondTime = getExpirationSecondTime(name);
        // 自动刷新时间
        Long preloadSecondTime = getPreloadSecondTime(name);

        log.info("自动缓存管理：{}，管理数据过期时间:{}, 自动刷新时间:{}", name, expirationSecondTime, preloadSecondTime);
        return new RefreshRedisCache(name, this.cacheWriter, this.defaultCacheConfig, this.redisTemplate, expirationSecondTime, preloadSecondTime);
    }

    /**
     * 根据缓存名称设置缓存的有效时间和刷新时间，单位秒
     *
     * @param cacheTimes
     */
    public void setCacheTimes(Map<String, CacheTime> cacheTimes) {
        this.cacheTimes = (cacheTimes != null ? new ConcurrentHashMap<String, CacheTime>(cacheTimes) : null);
    }

    /**
     * 设置默认的过期时间， 单位：秒
     *
     * @param defaultExpireTime
     */
    public void setDefaultExpiration(long defaultExpireTime) {
        this.defaultExpiration = defaultExpireTime;
    }

    /**
     * 设置默认的重新加载时间，单位：秒
     *
     * @param defaultPreload
     * @return void
     * @author Tengyun Tech
     * @date 2024/1/30 10:19
     */
    public void setDefaultPreload(long defaultPreload) {
        this.defaultPreload = defaultPreload;
    }
}
