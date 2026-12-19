package com.soar.cache.redis.impl;

import com.soar.cache.model.CacheInfo;
import com.soar.cache.redis.ICacheService;
import com.soar.util.Assert;
import com.soar.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.cache.CacheType;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.*;
import org.springframework.data.redis.serializer.SerializationException;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * Redis 服务实现类
 *
 * @author apple
 * @date 2022/03/23
 */
@Component
public class RedisServiceImpl implements ICacheService {
    private static final Logger log = LoggerFactory.getLogger(RedisServiceImpl.class);

    @Value("${spring.data.redis.host:127.0.0.1}")
    private String ip;

    private final RedisTemplate redisTemplate;
    private final StringRedisTemplate stringRedisTemplate;

    public RedisServiceImpl(@Qualifier("redisTemplate") RedisTemplate redisTemplate,
                            @Qualifier("stringRedisTemplate") StringRedisTemplate stringRedisTemplate) {
        this.redisTemplate = redisTemplate;
        this.stringRedisTemplate = stringRedisTemplate;
    }

    /**
     * 写入缓存
     *
     * @param key
     * @param value
     * @return
     */
    @Override
    public boolean set(final String key, Object value) {
        Assert.isNotNull(key);
        boolean result = false;
        try {
            ValueOperations<Serializable, Object> operations = redisTemplate.opsForValue();
            operations.set(key, value);
            result = true;
        } catch (Exception e) {
            log.warn("写入 Redis 缓存失败: key={}", key, e);
        }
        return result;
    }

    /**
     * 写入缓存设置时效时间
     *
     * @param key
     * @param value
     * @return
     */
    @Override
    public boolean set(String key, Object value, Long expireTime) {
        return set(key, value, expireTime, TimeUnit.SECONDS);
    }

    @Override
    public boolean set(String key, Object value, Long expireTime, TimeUnit unit) {
        Assert.isNotNull(key);
        boolean result = false;
        try {
            ValueOperations<Serializable, Object> operations = redisTemplate.opsForValue();
            operations.set(key, value);
            if (expireTime > 0) {
                this.expire(key, expireTime, unit);
            }
            result = true;
        } catch (Exception e) {
            log.warn("写入带过期时间的 Redis 缓存失败: key={}, expireTime={}, unit={}", key, expireTime, unit, e);
        }
        return result;
    }

    /**
     * 批量删除对应的value
     *
     * @param keys
     */
    @Override
    public boolean remove(final String... keys) throws Exception {
        for (String key : keys) {
            Assert.isNotNull(key);
            remove(key);
        }
        return true;
    }

    /**
     * 批量删除key
     *
     * @param pattern 删除的正则表达式
     */
    @Override
    public void removePattern(final String pattern) {
        Assert.isNotNull(pattern);
        Set<Serializable> keys = redisTemplate.keys(pattern);
        if (keys != null && keys.size() > 0) {
            redisTemplate.delete(keys);
        }
    }

    /**
     * 删除对应的value
     *
     * @param key key
     */
    @Override
    public boolean remove(final String key) {
        Assert.isNotNull(key);
        if (exists(key)) {
            return redisTemplate.delete(key);
        }
        throw new RuntimeException("key=" + key + "，不存在");
    }

    /**
     * 判断缓存中是否有对应的value
     *
     * @param key key
     * @return 是否存在
     */
    @Override
    public boolean exists(final String key) {
        Assert.isNotNull(key);
        return Optional.ofNullable(redisTemplate.hasKey(key)).orElse(false);
    }

    /**
     * 读取缓存
     *
     * @param key
     * @return
     */
    @Override
    public <T> T get(final String key) {
        Assert.isNotNull(key);
        try {
            ValueOperations<Serializable, T> operations = redisTemplate.opsForValue();
            return operations.get(key);
        } catch (SerializationException e) {
            redisTemplate.delete(key);
            return null;
        } catch (Exception e) {
            return (T) stringRedisTemplate.opsForValue().get(key);
        }
    }

    /**
     * 清空redis
     */
    @Override
    public void clear() {
        Set<Object> keys = redisTemplate.keys("*");
        if (keys != null) {
            redisTemplate.delete(keys);
        }
    }

    /**
     * 获取所有key
     *
     * @param pattern
     * @return
     */
    @Override
    public Set<String> keys(String pattern) {
        return redisTemplate.keys(pattern);
    }

    /**
     * 批量获取
     *
     * @param <T>  结果泛型
     * @param keys 匹配字符
     * @return 结果
     */
    @Override
    public <T> List<T> multiGet(Set<String> keys) {
        return redisTemplate.opsForValue().multiGet(keys);
    }

    /**
     * 获取缓存的服务信息
     *
     * @return 缓存信息
     */
    @Override
    public Map<Object, Object> getServerInfo() {
        RedisConnectionFactory factory = redisTemplate.getConnectionFactory();
        RedisConnection conn = null;
        try {
            if (factory != null) {
                conn = RedisConnectionUtils.getConnection(factory);
                Long dbSize = conn.dbSize();
                Properties info = conn.info();
                info.put("dbSize", dbSize);
                return info;
            }
            return new Hashtable<>();
        } finally {
            if (factory != null) {
                RedisConnectionUtils.releaseConnection(conn, factory);
            }
        }
    }

    /**
     * 哈希 添加
     *
     * @param key
     * @param hashKey
     * @param value
     */
    @Override
    public void hmSet(String key, Object hashKey, Object value) {
        Assert.isNotNull(key);
        HashOperations<String, Object, Object> hash = redisTemplate.opsForHash();
        hash.put(key, hashKey, value);
    }

    /**
     * 哈希获取数据
     *
     * @param key
     * @param hashKey
     * @return
     */
    @Override
    public Object hmGet(String key, Object hashKey) {
        Assert.isNotNull(key);
        HashOperations<String, Object, Object> hash = redisTemplate.opsForHash();
        return hash.get(key, hashKey);
    }

    /**
     * 列表添加
     *
     * @param k
     * @param v
     */
    @Override
    public void lPush(String k, Object v) {
        Assert.isNotNull(k);
        ListOperations<String, Object> list = redisTemplate.opsForList();
        list.rightPush(k, v);
    }

    /**
     * 列表获取
     *
     * @param k
     * @param l
     * @param l1
     * @return
     */
    @Override
    public List<Object> lRange(String k, long l, long l1) {
        Assert.isNotNull(k);
        ListOperations<String, Object> list = redisTemplate.opsForList();
        return list.range(k, l, l1);
    }

    /**
     * 集合添加
     *
     * @param key
     * @param value
     */
    @Override
    public void add(String key, Object value) {
        Assert.isNotNull(key);
        SetOperations<String, Object> set = redisTemplate.opsForSet();
        set.add(key, value);
    }

    /**
     * 集合获取
     *
     * @param key
     * @return
     */
    @Override
    public Set<Object> setMembers(String key) {
        Assert.isNotNull(key);
        SetOperations<String, Object> set = redisTemplate.opsForSet();
        return set.members(key);
    }

    /**
     * 有序集合添加
     *
     * @param key
     * @param value
     * @param source
     */
    @Override

    public void zAdd(String key, Object value, double source) {
        Assert.isNotNull(key);
        ZSetOperations<String, Object> zset = redisTemplate.opsForZSet();
        zset.add(key, value, source);
    }

    /**
     * 有序集合获取
     *
     * @param key
     * @param source
     * @param source1
     * @return
     */
    @Override
    public Set<Object> rangeByScore(String key, double source, double source1) {
        Assert.isNotNull(key);
        ZSetOperations<String, Object> zset = redisTemplate.opsForZSet();
        return zset.rangeByScore(key, source, source1);
    }

    /**
     * 获取缓存信息
     *
     * @return 缓存信息
     */
    @Override
    public CacheInfo getCacheInfo() {
        Map<Object, Object> info = getServerInfo();
        CacheInfo cache = new CacheInfo();
        cache.setType(CacheType.REDIS);
        cache.setOs(String.valueOf(info.get("os")));
        cache.setVersion(String.valueOf(info.get("redis_version")));
        cache.setPort(Integer.valueOf(StringUtils.toStr(info.get("tcp_port"), "0")));
        cache.setUptimeInSeconds(Long.parseLong(StringUtils.toStr(info.get("uptime_in_seconds"), "0")));
        cache.setConnectedClients(Integer.parseInt(StringUtils.toStr(info.get("connected_clients"), "0")));
        cache.setUsed(Long.parseLong(StringUtils.toStr(info.get("used_memory"), "0")));
        cache.setTotal(Long.parseLong(StringUtils.toStr(info.get("total_system_memory"), "0")));
        cache.setDbSize(Long.parseLong(StringUtils.toStr(info.get("dbSize"), "0")));
        cache.setUsedCpu(Double.parseDouble(StringUtils.toStr(info.get("used_cpu_user_children"), "0")));
        cache.setMode(StringUtils.toStr(info.get("redis_mode")));
        cache.setIp(ip);
        return cache;
    }

    @Override
    public void expire(String key, long time, TimeUnit unit) {
        if (time == 0) {
            redisTemplate.persist(key);
        } else {
            redisTemplate.expire(key, time, unit);
        }
    }

    @Override
    public long getExpire(String key, TimeUnit unit) {
        return redisTemplate.getExpire(key, unit);
    }
}
