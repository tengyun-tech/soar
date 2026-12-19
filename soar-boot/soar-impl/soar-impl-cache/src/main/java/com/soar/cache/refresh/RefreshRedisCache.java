package com.soar.cache.refresh;

import com.soar.cache.lock.RedisLock;
import com.soar.cache.util.ThreadTaskUtil;
import com.soar.util.spring.SpringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.cache.RedisCache;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheWriter;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.SerializationException;

/**
 * 自定义的redis缓存
 *
 * @author yuhao.wang
 */
public class RefreshRedisCache extends RedisCache {
    private static final Logger log = LoggerFactory.getLogger(RefreshRedisCache.class);

    /**
     * 缓存主动在失效前强制刷新缓存的时间
     * 单位：秒
     */
    private long preloadSecondTime;

    /**
     * 缓存有效时间
     */
    private long expirationSecondTime;

    private final RedisTemplate redisTemplate;

    public RefreshRedisCache(String name, RedisCacheWriter cacheWriter, RedisCacheConfiguration defaultCacheConfig,
                             RedisTemplate redisTemplate, Long expirationSecondTime, Long preloadSecondTime) {
        super(name, cacheWriter, defaultCacheConfig);
        this.redisTemplate = redisTemplate;
        this.expirationSecondTime = expirationSecondTime;
        this.preloadSecondTime = preloadSecondTime;
    }

    private ICacheSupport getCacheSupport() {
        return SpringUtils.getBean(ICacheSupport.class);
    }

    @Override
    public ValueWrapper get(Object key) {
        try {
            // 调用重写后的get方法
            ValueWrapper valueWrapper = super.get(key);
            if (null != valueWrapper) {
                // 刷新缓存数据
                refreshCache(key.toString(), false);
                log.debug("从缓存加载数据成功，name={}，key={}", getName(), key);
            }
            return valueWrapper;
        } catch (SerializationException e) {
            super.clear(key.toString());
        }
        return null;
    }

    /**
     * 刷新缓存数据
     */
    public void refreshCache(String cacheKey, boolean force) {
        String dataCacheKey = getCacheKey(cacheKey);
        Long ttl = force ? 0 : this.redisTemplate.getExpire(dataCacheKey);
        if (force || (null != ttl && ttl <= this.preloadSecondTime)) {
            // 尽量少的去开启线程，因为线程池是有限的
            ThreadTaskUtil.run(new Runnable() {
                @Override
                public void run() {
                    // 加一个分布式锁，只放一个请求去刷新缓存
                    RedisLock redisLock = new RedisLock(redisTemplate, cacheKey + "_lock");
                    try {
                        if (redisLock.lock()) {
                            // 获取锁之后再判断一下过期时间，看是否需要加载数据
                            Long ttl = force ? 0 : RefreshRedisCache.this.redisTemplate.getExpire(dataCacheKey);
                            if (force || (null != ttl && ttl <= RefreshRedisCache.this.preloadSecondTime)) {
                                // 通过获取代理方法信息重新加载缓存数据
                                RefreshRedisCache.this.getCacheSupport().refreshCacheByKey(RefreshRedisCache.super.getName(), cacheKey);
                            }
                        }
                    } catch (Exception e) {
                        log.info(e.getMessage(), e);
                    } finally {
                        redisLock.unlock();
                    }
                }
            });
        }
    }

    public long getExpirationSecondTime() {
        return expirationSecondTime;
    }

    private String getCacheKey(String key) {
        return this.getName() + ":" + key;
    }

}
