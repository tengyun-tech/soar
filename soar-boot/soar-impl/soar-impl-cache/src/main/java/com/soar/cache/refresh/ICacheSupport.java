package com.soar.cache.refresh;

import java.lang.reflect.Method;
import java.util.Set;

/**
 * 注册和刷新缓存接口
 *
 * @author yuhao.wang
 */
public interface ICacheSupport {

    /**
     * 注册缓存方法信息
     *
     * @param invokedBean          代理Bean
     * @param invokedMethod        代理方法名称
     * @param invocationParamTypes 代理方法参数类型
     * @param invocationArgs       代理方法参数
     * @param cacheNames           缓存名称（@Cacheable注解的value）
     * @param cacheKey             缓存key（@Cacheable注解的key）
     */
    void registerInvocation(Object invokedBean, Method invokedMethod, Class[] invocationParamTypes, Object[] invocationArgs, Set<String> cacheNames, String cacheKey);

    /**
     * 按容器以及指定键更新缓存
     *
     * @param cacheName
     * @param cacheKey
     */
    void refreshCacheByKey(String cacheName, String cacheKey);

    /**
     * 生成key
     *
    * @param cacheKey
     * @return java.lang.String
     * @author Tengyun Tech
     * @date 2024/1/29 10:23
     */
    String getInvocationCacheKey(String cacheKey);

}