package com.soar.starter.file;

import com.soar.fstore.IFStoreService;
import com.soar.fstore.disk.DiskConfig;
import com.soar.fstore.disk.DiskStoreService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(
        classes = SoarFileStarterIT.TestApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = {
                "fstore.disk.base-path=target/test-fstore-it",
                "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration",
                "spring.cloud.discovery.enabled=false",
                "spring.cloud.nacos.config.enabled=false",
                "spring.cloud.nacos.discovery.enabled=false"
        }
)
class SoarFileStarterIT {

    @Autowired
    private ApplicationContext applicationContext;

    @Test
    void startsDiskStoreInfrastructureWithStarterBeans() {
        assertThat(applicationContext.getBeansOfType(IFStoreService.class)).hasSize(1);
        assertThat(applicationContext.getBeansOfType(DiskStoreService.class)).hasSize(1);
        assertThat(applicationContext.getBeansOfType(DiskConfig.class)).hasSize(1);
        assertThat(applicationContext.getBean(DiskConfig.class).getBasePath()).isEqualTo("target/test-fstore-it");
    }

    @SpringBootApplication(proxyBeanMethods = false)
    @ImportAutoConfiguration(SoarFileAutoConfiguration.class)
    static class TestApplication {
    }
}
