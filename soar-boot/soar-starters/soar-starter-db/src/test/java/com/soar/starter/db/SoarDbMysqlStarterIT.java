package com.soar.starter.db;

import com.soar.db.encrypt.IbatisHandlerConfiguration;
import com.soar.kernel.common.app.SoarStarterDescriptor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import javax.sql.DataSource;
import java.sql.Connection;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest(
        classes = SoarDbMysqlStarterIT.TestApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = {
                "mybatis.encrypt.enable=true",
                "mybatis.encrypt.sm4.access-key=access-key-12345",
                "mybatis.encrypt.sm4.secret-key=secret-key-12345",
                "spring.cloud.discovery.enabled=false",
                "spring.cloud.nacos.config.enabled=false",
                "spring.cloud.nacos.discovery.enabled=false"
        }
)
class SoarDbMysqlStarterIT {

    private static final String DEFAULT_MYSQL_IMAGE = "mysql:8.4.2";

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
    static final MySQLContainer<?> MYSQL =
            new MySQLContainer<>(resolveImage(
                    "SOAR_TESTCONTAINERS_MYSQL_IMAGE",
                    "soar.testcontainers.mysql.image",
                    DEFAULT_MYSQL_IMAGE
            ).asCompatibleSubstituteFor("mysql"))
                    .withDatabaseName("framework_it")
                    .withUsername("framework")
                    .withPassword("framework");

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private DataSource dataSource;

    @Test
    void startsDatabaseInfrastructureAgainstMysqlContainer() throws Exception {
        assertThat(applicationContext.getBeansOfType(SoarStarterDescriptor.class)).hasSize(1);
        assertThat(applicationContext.getBeansOfType(IbatisHandlerConfiguration.class)).hasSize(1);
        assertThat(applicationContext.getBeansOfType(DataSource.class)).hasSize(1);

        SoarStarterDescriptor descriptor = applicationContext.getBean(SoarStarterDescriptor.class);
        assertThat(descriptor.getId()).isEqualTo("soar-starter-db");
        assertThat(descriptor.getDescription()).contains("Datasource");

        try (Connection connection = dataSource.getConnection()) {
            assertThat(connection.isValid(2)).isTrue();
            assertThat(connection.getMetaData().getDatabaseProductName()).containsIgnoringCase("mysql");
            assertThat(connection.getMetaData().getURL()).contains("framework_it");
            assertThat(connection.createStatement().executeQuery("SELECT 1")).isNotNull();
        }
    }

    @SpringBootApplication(proxyBeanMethods = false)
    @ImportAutoConfiguration(SoarDbAutoConfiguration.class)
    static class TestApplication {
    }

    @DynamicPropertySource
    static void registerMysqlProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", MYSQL::getJdbcUrl);
        registry.add("spring.datasource.username", MYSQL::getUsername);
        registry.add("spring.datasource.password", MYSQL::getPassword);
        registry.add("spring.datasource.driver-class-name", MYSQL::getDriverClassName);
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
