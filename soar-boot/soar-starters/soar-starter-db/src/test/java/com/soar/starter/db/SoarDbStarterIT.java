package com.soar.starter.db;

import com.soar.db.encrypt.IbatisHandlerConfiguration;
import com.soar.kernel.common.app.SoarStarterDescriptor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(
        classes = SoarDbStarterIT.TestApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = {
                "mybatis.encrypt.enable=true",
                "mybatis.encrypt.sm4.access-key=access-key-12345",
                "mybatis.encrypt.sm4.secret-key=secret-key-12345",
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
class SoarDbStarterIT {

    @Autowired
    private ApplicationContext applicationContext;

    @Test
    void startsDbStarterBeansAndEncryptionInfrastructure() {
        assertThat(applicationContext.getBeansOfType(SoarStarterDescriptor.class)).hasSize(1);
        assertThat(applicationContext.getBeansOfType(IbatisHandlerConfiguration.class)).hasSize(1);

        SoarStarterDescriptor descriptor = applicationContext.getBean(SoarStarterDescriptor.class);
        assertThat(descriptor.getId()).isEqualTo("soar-starter-db");
        assertThat(descriptor.getName()).isEqualTo("DB Starter");
        assertThat(descriptor.getDescription()).contains("Datasource");
        assertThat(System.getProperty("druid.mysql.usePingMethod")).isEqualTo("false");
    }

    @SpringBootApplication(proxyBeanMethods = false)
    @ImportAutoConfiguration(SoarDbAutoConfiguration.class)
    static class TestApplication {
    }
}
