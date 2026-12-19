package com.soar.starter.cache;

import com.soar.cache.redis.ICacheService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.cache.interceptor.KeyGenerator;
import org.springframework.context.ApplicationContext;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest(
        classes = SoarCacheStarterIT.TestApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = {
                "spring.autoconfigure.exclude="
                        + "org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration,"
                        + "org.springframework.boot.autoconfigure.jdbc.DataSourceTransactionManagerAutoConfiguration,"
                        + "org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration,"
                        + "com.alibaba.druid.spring.boot3.autoconfigure.DruidDataSourceAutoConfigure",
                "spring.cloud.discovery.enabled=false",
                "spring.cloud.nacos.config.enabled=false",
                "spring.cloud.nacos.discovery.enabled=false"
        }
)
class SoarCacheStarterIT {

    private static final String DEFAULT_REDIS_IMAGE = "redis:7.4-alpine";

    static {
        configureTestcontainersProperty(
                "ryuk.container.image",
                "SOAR_TESTCONTAINERS_RYUK_IMAGE",
                "soar.testcontainers.ryuk.image",
                null
        );
        configureTestcontainersProperty(
                "ryuk.disabled",
                "SOAR_TESTCONTAINERS_RYUK_DISABLED",
                "soar.testcontainers.ryuk.disabled",
                "true"
        );
        configureTestcontainersProperty(
                "pull.pause.timeout",
                "SOAR_TESTCONTAINERS_PULL_PAUSE_TIMEOUT",
                "soar.testcontainers.pull.pause.timeout",
                "180"
        );
    }

    @Container
    static final GenericContainer<?> REDIS =
            new GenericContainer<>(resolveImage(
                    "SOAR_TESTCONTAINERS_REDIS_IMAGE",
                    "soar.testcontainers.redis.image",
                    DEFAULT_REDIS_IMAGE
            ).asCompatibleSubstituteFor(DEFAULT_REDIS_IMAGE))
                    .withExposedPorts(6379);

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private ICacheService cacheService;

    @Test
    void startsCacheInfrastructureWithStarterBeans() {
        assertThat(applicationContext.getBeansOfType(KeyGenerator.class)).hasSize(1);
        assertThat(applicationContext.getBeansOfType(RedisTemplate.class)).isNotEmpty();
        assertThat(applicationContext.getBeansOfType(CacheManager.class)).isNotEmpty();
        assertThat(applicationContext.getBeansOfType(RedisConnectionFactory.class)).isNotEmpty();
        assertThat(applicationContext.containsBean("customKeyGenerator")).isTrue();
        assertThat(applicationContext.containsBean("redisTemplate")).isTrue();
        assertThat(applicationContext.containsBean("cacheManager")).isTrue();

        assertThat(cacheService.set("framework:cache:health", "ok")).isTrue();
        assertThat(cacheService.exists("framework:cache:health")).isTrue();
        String cachedValue = cacheService.get("framework:cache:health");
        assertThat(cachedValue).isEqualTo("ok");
        assertThat(redisTemplate.opsForValue().get("framework:cache:health")).isEqualTo("ok");
        assertThat(cacheService.remove("framework:cache:health")).isTrue();
        assertThat(cacheService.exists("framework:cache:health")).isFalse();
    }

    @SpringBootApplication(proxyBeanMethods = false)
    @ImportAutoConfiguration(SoarCacheAutoConfiguration.class)
    static class TestApplication {
    }

    @DynamicPropertySource
    static void registerRedisProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.data.redis.host", REDIS::getHost);
        registry.add("spring.data.redis.port", REDIS::getFirstMappedPort);
    }

    private static DockerImageName resolveImage(String envKey, String propertyKey, String defaultImage) {
        String configuredImage = resolveProperty(propertyKey, envKey);
        return DockerImageName.parse(
                configuredImage == null || configuredImage.isBlank() ? defaultImage : configuredImage
        );
    }

    private static void configureTestcontainersProperty(
            String testcontainersKey,
            String envKey,
            String propertyKey,
            String defaultValue
    ) {
        if (System.getProperty(testcontainersKey) != null) {
            return;
        }
        String configuredValue = resolveProperty(propertyKey, envKey);
        if ((configuredValue == null || configuredValue.isBlank()) && defaultValue != null) {
            configuredValue = defaultValue;
        }
        if (configuredValue != null && !configuredValue.isBlank()) {
            System.setProperty(testcontainersKey, configuredValue);
        }
    }

    private static String resolveProperty(String propertyKey, String envKey) {
        String configuredValue = System.getProperty(propertyKey);
        if (configuredValue == null || configuredValue.isBlank()) {
            configuredValue = System.getenv(envKey);
        }
        return configuredValue;
    }
}
