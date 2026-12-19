package com.soar.starter.file;

import com.soar.fstore.IFStoreService;
import com.soar.fstore.minio.MinioConfig;
import com.soar.fstore.minio.MinioStoreService;
import io.minio.MinioClient;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest(
        classes = SoarFileMinioStarterIT.TestApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = {
                "fstore.enable=true",
                "fstore.store-type=MINIO",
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
class SoarFileMinioStarterIT {

    private static final String DEFAULT_MINIO_IMAGE = "minio/minio:latest";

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
    static final GenericContainer<?> MINIO =
            new GenericContainer<>(resolveImage(
                    "SOAR_TESTCONTAINERS_MINIO_IMAGE",
                    "soar.testcontainers.minio.image",
                    DEFAULT_MINIO_IMAGE
            ).asCompatibleSubstituteFor("minio/minio"))
                    .withEnv("MINIO_ROOT_USER", "minioadmin")
                    .withEnv("MINIO_ROOT_PASSWORD", "minioadmin")
                    .withCommand("server", "/data")
                    .withExposedPorts(9000);

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private IFStoreService storeService;

    @Test
    void startsMinioStorageInfrastructureWithStarterBeans() throws Exception {
        assertThat(applicationContext.getBeansOfType(IFStoreService.class)).hasSize(1);
        assertThat(applicationContext.getBeansOfType(MinioClient.class)).hasSize(1);
        assertThat(applicationContext.getBeansOfType(MinioConfig.class)).hasSize(1);
        assertThat(storeService).isInstanceOf(MinioStoreService.class);

        assertThat(storeService.uploadContent("framework-minio-ok", "framework/minio/health.txt")).isTrue();
        assertThat(storeService.readString("framework/minio/health.txt")).isEqualTo("framework-minio-ok");
        assertThat(storeService.getFileUrl("framework/minio/health.txt")).contains("/framework-it/framework/minio/health.txt");
        assertThat(storeService.delete("framework/minio/health.txt")).isTrue();
    }

    @SpringBootApplication(proxyBeanMethods = false)
    @ImportAutoConfiguration(SoarFileAutoConfiguration.class)
    static class TestApplication {
    }

    @DynamicPropertySource
    static void registerMinioProperties(DynamicPropertyRegistry registry) {
        registry.add("fstore.minio.url", MINIO::getHost);
        registry.add("fstore.minio.port", () -> MINIO.getMappedPort(9000));
        registry.add("fstore.minio.access-key", () -> "minioadmin");
        registry.add("fstore.minio.secret-key", () -> "minioadmin");
        registry.add("fstore.minio.secure", () -> false);
        registry.add("fstore.minio.bucket-name", () -> "framework-it");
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
