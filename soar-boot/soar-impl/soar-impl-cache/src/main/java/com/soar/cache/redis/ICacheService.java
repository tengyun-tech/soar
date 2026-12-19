package com.soar.cache.redis;

import com.soar.cache.ICache;
import com.soar.cache.model.CacheInfo;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * 缓存服务接口
 *
 * @author apple
 * @date 2022/03/23
 */
public interface ICacheService extends ICache {

    /**
     * 写入缓存
     *
     * @param key
     * @param value
     * @return
     */
    @Override
    boolean set(final String key, Object value);

    /**
     * 写入缓存设置时效时间
     *
     * @param key
     * @param value
     * @return
     */
    @Override
    boolean set(final String key, Object value, Long expireTime);

    @Override
    boolean set(String key, Object value, Long expireTime, TimeUnit unit);

    /**
     * 批量删除对应的value
     *
     * @param keys
     */
    @Override
    boolean remove(final String... keys) throws Exception;

    /**
     * 批量删除key
     *
     * @param pattern
     */
    void removePattern(final String pattern);

    /**
     * 删除对应的value
     *
     * @param key
     */
    @Override
    boolean remove(final String key);

    /**
     * 判断缓存中是否有对应的value
     *
     * @param key
     * @return
     */
    @Override
    boolean exists(final String key);

    /**
     * 读取缓存
     *
     * @param key
     * @return
     */
    @Override
    <T> T get(final String key);

    @Override
    void clear();

    @Override
    Set<String> keys(String pattern);

    @Override
    <T> List<T> multiGet(Set<String> keys);

    @Override
    Map<Object, Object> getServerInfo();

    /**
     * 哈希 添加
     *
     * @param key
     * @param hashKey
     * @param value
     */
    void hmSet(String key, Object hashKey, Object value);

    /**
     * 哈希获取数据
     *
     * @param key
     * @param hashKey
     * @return
     */
    Object hmGet(String key, Object hashKey);

    /**
     * 列表添加
     *
     * @param k
     * @param v
     */
    void lPush(String k, Object v);

    /**
     * 列表获取
     *
     * @param k
     * @param l
     * @param l1
     * @return
     */
    List<Object> lRange(String k, long l, long l1);

    /**
     * 集合添加
     *
     * @param key
     * @param value
     */
    void add(String key, Object value);

    /**
     * 集合获取
     *
     * @param key
     * @return
     */
    Set<Object> setMembers(String key);

    /**
     * 有序集合添加
     *
     * @param key
     * @param value
     * @param source
     */
    void zAdd(String key, Object value, double source);

    /**
     * 有序集合获取
     *
     * @param key
     * @param source
     * @param source1
     * @return
     */
    Set<Object> rangeByScore(String key, double source, double source1);

    CacheInfo getCacheInfo();
    void expire(String key, long time, TimeUnit unit);
}
