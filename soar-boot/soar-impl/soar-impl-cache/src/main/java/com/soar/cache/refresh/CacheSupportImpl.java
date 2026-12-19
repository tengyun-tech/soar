package com.soar.cache.refresh;

import com.soar.cache.expression.CacheOperationExpressionEvaluator;
import com.soar.cache.redis.ICacheService;
import com.soar.cache.util.ReflectionUtil;
import com.soar.util.StringUtils;
import com.soar.util.spring.SpringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.aop.framework.AopProxyUtils;
import org.springframework.cache.Cache;
import org.springframework.cache.interceptor.KeyGenerator;
import org.springframework.context.annotation.DependsOn;
import org.springframework.context.expression.AnnotatedElementKey;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.expression.EvaluationContext;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.MethodInvoker;

import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 手动刷新缓存实现类
 *
 * @author yuhao.wang
 */
@Component
@DependsOn("cacheManager")
public class CacheSupportImpl implements ICacheSupport {
    private static final Logger logger = LoggerFactory.getLogger(CacheSupportImpl.class);

    private final CacheOperationExpressionEvaluator evaluator = new CacheOperationExpressionEvaluator();

    private final String SEPARATOR = "#";

    public final static String INVOCATION_CACHE_KEY_SUFFIX = "invocation:";

    private final RedisCacheManager cacheManager;

    private final ICacheService cacheService;
    private final KeyGenerator customKeyGenerator;

    public CacheSupportImpl(RedisCacheManager cacheManager, ICacheService cacheService, KeyGenerator customKeyGenerator) {
        this.cacheManager = cacheManager;
        this.cacheService = cacheService;
        this.customKeyGenerator = customKeyGenerator;
    }

    @Override
    public void registerInvocation(Object targetBean, Method targetMethod, Class[] invocationParamTypes,
                                   Object[] invocationArgs, Set<String> annotatedCacheNames, String cacheKey) {

        // 获取注解上真实的value值
        Collection<? extends Cache> caches = getCache(annotatedCacheNames);

        // 获取key的SpEL值
        String key = (String) generateKey(caches, cacheKey, targetMethod, invocationArgs, targetBean, CacheOperationExpressionEvaluator.NO_RESULT);

        // 新建一个代理对象（记录了缓存注解的方法类信息）
        final CachedMethodInvocation invocation = new CachedMethodInvocation(key, targetBean, targetMethod, invocationParamTypes, invocationArgs);
        for (Cache cache : caches) {
            if (cache instanceof RefreshRedisCache) {
                RefreshRedisCache redisCache = ((RefreshRedisCache) cache);
                // 将方法信息放到redis缓存
                long seconds = redisCache.getExpirationSecondTime();
                cacheService.set(getInvocationCacheKey(key), invocation, seconds, TimeUnit.SECONDS);
            }
        }
    }

    @Override
    public void refreshCacheByKey(String cacheName, String cacheKey) {
        //在redis拿到方法信息，然后刷新缓存
        Object result = cacheService.get(getInvocationCacheKey(cacheKey));

        if (result != null && result instanceof CachedMethodInvocation) {
            CachedMethodInvocation invocation = (CachedMethodInvocation) result;
            // 执行刷新方法
            refreshCache(invocation, cacheName);
        } else {
            logger.error("刷新redis缓存，反序列化方法信息异常");
        }

    }

    private void refreshCache(CachedMethodInvocation invocation, String cacheName) {
        try {
            // 通过cacheManager获取操作缓存的cache对象
            Cache cache = cacheManager.getCache(cacheName);

            //先把原始缓存的数据作废
            cache.evictIfPresent(invocation.getKey());

            // 通过代理调用方法，并记录返回值
            Object computed = invoke(invocation);

            // 通过Cache对象更新缓存
            cache.put(invocation.getKey(), computed);

            RefreshRedisCache redisCache = (RefreshRedisCache) cache;
            long expireTime = redisCache.getExpirationSecondTime();
            // 刷新redis中缓存法信息key的有效时间
            cacheService.expire(getInvocationCacheKey(invocation.getKey()), expireTime, TimeUnit.SECONDS);
            logger.debug("重新加载缓存数据，name={}，key={}，", cacheName, invocation.getKey());
        } catch (Exception e) {
            logger.error("刷新缓存失败：" + e.getMessage(), e);
        }

    }

    private Object invoke(CachedMethodInvocation invocation) throws Exception {

        // 获取执行方法所需要的参数
        Object[] args = null;
        if (!CollectionUtils.isEmpty(invocation.getArguments())) {
            args = invocation.getArguments().toArray();
        }
        // 通过先获取Spring的代理对象，在根据这个对象获取真实的实例对象
        Class clz = Class.forName(invocation.getTargetBean());
        Object bean = SpringUtils.getBean(StringUtils.lowerCaseFirstChar(clz.getSimpleName()));
        if (bean == null) {
            bean = SpringUtils.getBean(clz);
        }
        Object target = ReflectionUtil.getTarget(bean);

        final MethodInvoker invoker = new MethodInvoker();
        invoker.setTargetObject(target);
        invoker.setArguments(args);
        invoker.setTargetMethod(invocation.getTargetMethod());
        invoker.prepare();

        return invoker.invoke();
    }

    /**
     * 解析SpEL表达式，获取注解上的key属性值
     * 直接扣的Spring解析表达式部分代码
     *
     * @return
     */
    protected Object generateKey(Collection<? extends Cache> caches, String key, Method method, Object[] args,
                                 Object target, Object result) {

        // 获取注解上的key属性值
        Class<?> targetClass = getTargetClass(target);
        if (org.springframework.util.StringUtils.hasText(key)) {
            EvaluationContext evaluationContext = evaluator.createEvaluationContext(caches, method, args, target,
                    targetClass, result, null);

            AnnotatedElementKey methodCacheKey = new AnnotatedElementKey(method, targetClass);
            return evaluator.key(key, methodCacheKey, evaluationContext);
        }
        return this.customKeyGenerator.generate(target, method, args);
    }

    /**
     * 获取类信息
     *
     * @param target
     * @return
     */
    private Class<?> getTargetClass(Object target) {
        Class<?> targetClass = AopProxyUtils.ultimateTargetClass(target);
        if (targetClass == null && target != null) {
            targetClass = target.getClass();
        }
        return targetClass;
    }

    /**
     * 通过cache名称获取cache列表
     *
     * @param annotatedCacheNames
     * @return
     */
    public Collection<? extends Cache> getCache(Set<String> annotatedCacheNames) {

        Collection<String> cacheNames = generateValue(annotatedCacheNames);

        if (cacheNames == null) {
            return Collections.emptyList();
        } else {
            Collection<Cache> result = new ArrayList<Cache>();
            for (String cacheName : cacheNames) {
                Cache cache = this.cacheManager.getCache(cacheName);
                if (cache == null) {
                    throw new IllegalArgumentException("Cannot find cache named '" + cacheName + "' for ");
                }
                result.add(cache);
            }
            return result;
        }
    }

    public String getInvocationCacheKey(String cacheKey) {
        return INVOCATION_CACHE_KEY_SUFFIX + cacheKey;
    }

    /**
     * 获取注解上的value属性值（cacheNames）
     *
     * @param annotatedCacheNames
     * @return
     */
    private Collection<String> generateValue(Set<String> annotatedCacheNames) {
        Collection<String> cacheNames = new HashSet<>();
        for (final String cacheName : annotatedCacheNames) {
            String[] cacheParams = cacheName.split(SEPARATOR);
            // 截取名称获取真实的value值
            String realCacheName = cacheParams[0];
            cacheNames.add(realCacheName);
        }
        return cacheNames;
    }

}
