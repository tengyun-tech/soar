package com.soar.cache.redis;

import com.soar.cache.refresh.RefreshRedisCacheManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.beans.factory.support.AbstractBeanDefinition;
import org.springframework.boot.autoconfigure.cache.CacheProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.CacheOperation;
import org.springframework.cache.interceptor.CacheOperationSource;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheWriter;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.util.ClassUtils;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ReflectionUtils;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/**
 * redis配置, 暂时废弃不用
 *
 * @author apple
 * @date 2022/03/23
 */
@EnableConfigurationProperties(value = CacheProperties.class)//允许将配置属性配置类放入spring容器中
@Configuration
@EnableCaching
public class RedisConfiguration implements ApplicationContextAware {
    private static final Logger log = LoggerFactory.getLogger(RedisConfiguration.class);

    private Set<String> cacheNames = new HashSet<>();

    @Value("${spring.cache.redis.refresh.expire:0}")
    private long expire;

    @Value("${spring.cache.redis.refresh.preload:60}")
    private long preload;

    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        //创建RedisTemplate对象
        RedisTemplate<String, Object> redisTemplate = new RedisTemplate<>();
        //设置连接工厂
        redisTemplate.setConnectionFactory(connectionFactory);
        //设置Key的序列化
        redisTemplate.setKeySerializer(new StringRedisSerializer());

        //创建Json序列化工具
        //设置Value的序列化
        //json序列化，不存储password字段，导致登录无法验证用户的token，导致无法登录
        //redisTemplate.setValueSerializer(new GenericJackson2JsonRedisSerializer());

        return redisTemplate;
    }

    @Bean
    public RedisCacheConfiguration redisCacheConfiguration(ObjectProvider<CacheProperties> cacheProperties, @Qualifier("redisTemplate") RedisTemplate redisTemplate) {
        RedisCacheConfiguration config = RedisCacheConfiguration.defaultCacheConfig()
                .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(redisTemplate.getKeySerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(redisTemplate.getValueSerializer()))
                .computePrefixWith(name -> name + ":");
        CacheProperties ifAvailable = cacheProperties.getIfAvailable();
        if (ifAvailable != null) {
            CacheProperties.Redis redisProperties = ifAvailable.getRedis();
            if (redisProperties.getTimeToLive() != null) {
                config = config.entryTtl(redisProperties.getTimeToLive());
            }
            if (redisProperties.getKeyPrefix() != null) {
                config = config.computePrefixWith(name -> redisProperties.getKeyPrefix() + ":" + name + ":");
            }
            if (!redisProperties.isCacheNullValues()) {
                config = config.disableCachingNullValues();
            }
            if (!redisProperties.isUseKeyPrefix()) {
                config = config.disableKeyPrefix();
            }
        }
        return config;
    }

    @Bean
    public CacheManager cacheManager(RedisCacheConfiguration redisCacheConfiguration, RedisConnectionFactory factory, @Qualifier("redisTemplate") RedisTemplate redisTemplate) {
        RedisCacheWriter writer = RedisCacheWriter.lockingRedisCacheWriter(factory);
        // 以锁写入的方式创建RedisCacheWriter对象
        /*
        RedisCacheManager.RedisCacheManagerBuilder builder = RedisCacheManager.builder(writer);
        builder.cacheDefaults(redisCacheConfiguration).initialCacheNames(cacheNames);
        return builder.build();*/
        RefreshRedisCacheManager cacheManager = new RefreshRedisCacheManager(writer, redisCacheConfiguration, redisTemplate, cacheNames.toArray(new String[]{}));
        cacheManager.setDefaultExpiration(expire);
        cacheManager.setDefaultPreload(preload);
        return cacheManager;
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        if (!(applicationContext instanceof ConfigurableApplicationContext)) {
            return;
        }
        ConfigurableApplicationContext context = (ConfigurableApplicationContext) applicationContext;
        //CacheOperationSource 可以被提前实例化，是spring cache提供的工具类
        CacheOperationSource cacheOperationSource = context.getBean(CacheOperationSource.class);
        ConfigurableListableBeanFactory beanFactory = context.getBeanFactory();
        for (String beanName : beanFactory.getBeanDefinitionNames()) {
            AbstractBeanDefinition beanDefinition = (AbstractBeanDefinition) beanFactory.getBeanDefinition(beanName);
            try {
                Class beanClass = beanDefinition.resolveBeanClass(ClassUtils.getDefaultClassLoader());
                if (beanClass != null) {
                    ReflectionUtils.doWithMethods(beanClass, m -> {
                                Collection<CacheOperation> cacheOperations = cacheOperationSource.getCacheOperations(m, beanClass);
                                if (!CollectionUtils.isEmpty(cacheOperations)) {
                                    for (CacheOperation operation : cacheOperations) {
                                        cacheNames.addAll(operation.getCacheNames());
                                    }
                                }
                            }
                    );
                }
            } catch (ClassNotFoundException e) {
                log.warn("解析缓存 Bean 类型失败: beanName={}", beanName, e);
            }
        }
    }
}
