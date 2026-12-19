package com.soar.starter.cache;

import com.soar.cache.config.CacheConfig;
import com.soar.cache.redis.RedisConfiguration;
import com.soar.cache.redis.ICacheService;
import com.soar.cache.redis.impl.RedisServiceImpl;
import com.soar.kernel.common.app.SoarStarterDescriptor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.connection.RedisConnectionFactory;

@AutoConfiguration
@Import({
        CacheConfig.class,
        RedisConfiguration.class
})
public class SoarCacheAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(StringRedisTemplate.class)
    public StringRedisTemplate stringRedisTemplate(RedisConnectionFactory connectionFactory) {
        return new StringRedisTemplate(connectionFactory);
    }

    @Bean
    @ConditionalOnMissingBean(ICacheService.class)
    public RedisServiceImpl redisServiceImpl(@Qualifier("redisTemplate") RedisTemplate<?, ?> redisTemplate,
                                             @Qualifier("stringRedisTemplate") StringRedisTemplate stringRedisTemplate) {
        return new RedisServiceImpl(redisTemplate, stringRedisTemplate);
    }

    @Bean
    @ConditionalOnMissingBean(name = "soarCacheStarterDescriptor")
    public SoarStarterDescriptor soarCacheStarterDescriptor() {
        return new SoarStarterDescriptor(
                "soar-starter-cache",
                "Cache Starter",
                "Redis and Spring Cache integration support"
        );
    }
}
