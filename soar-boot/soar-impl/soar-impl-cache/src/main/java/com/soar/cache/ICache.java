package com.soar.cache;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * 系统缓存接口
 *
 * @author apple
 * @date 2022/03/23
 */
public interface ICache {
    /**
     * 写入缓存
     *
     * @param key   键
     * @param value 值
     * @return 结果
     */
    boolean set(final String key, Object value);

    /**
     * 写入缓存设置时效时间
     *
     * @param key        键
     * @param value      值
     * @param expireTime 超时时间
     * @return 结果
     */
    boolean set(final String key, Object value, Long expireTime);

    /**
     * 写入缓存设置时效时间
     *
     * @param key        键
     * @param value      值
     * @param expireTime 超时时间
     * @param unit       单位
     * @return 结果
     */
    boolean set(final String key, Object value, Long expireTime, TimeUnit unit);

    /**
     * 批量删除对应的value
     *
     * @param keys 键
     */
    boolean remove(final String... keys) throws Exception;

    /**
     * 删除对应的value
     *
     * @param key 键
     */
    boolean remove(final String key);

    /**
     * 判断缓存中是否有对应的value
     *
     * @param key 键
     * @return 结果
     */
    boolean exists(final String key);

    /**
     * 读取缓存
     *
     * @param key 键
     * @return 结果
     */
    <T> T get(final String key);

    /**
     * 清空redis
     */
    void clear();

    /**
     * 获取所有key
     *
     * @param pattern 匹配字符
     * @return 结果
     */
    Set<String> keys(String pattern);

    /**
     * 批量获取
     *
     * @param <T>  结果泛型
     * @param keys 匹配字符
     * @return 结果
     */
    <T> List<T> multiGet(Set<String> keys);

    /**
     * 获取缓存的服务信息
     *
     * @return 缓存信息
     */
    Map<Object, Object> getServerInfo();

    /**
     * 获取超期时间
     *
     * @param key
     * @param unit
     * @return long
     * @author Tengyun Tech
     * @date 2024/1/29 16:02
     */
    long getExpire(String key, TimeUnit unit);
}
