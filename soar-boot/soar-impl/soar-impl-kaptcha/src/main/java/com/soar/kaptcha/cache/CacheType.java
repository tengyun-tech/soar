package com.soar.kaptcha.cache;

/**
 * 缓存存储类型
 *
 * @author apple
 * @date 2022/03/23
 */
public enum CacheType {
    /**
     * session存储
     */
    SESSION,
    /**
     * redis 缓存存储
     */
    REDIS
}