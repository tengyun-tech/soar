package com.soar.starter.web;

import com.soar.socket.WebSocketHandler;
import com.soar.web.configuration.CorsProperties;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.ApplicationContext;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.filter.CorsFilter;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(
        classes = SoarWebStarterIT.TestApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "server.port=0",
                "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration",
                "spring.cloud.discovery.enabled=false",
                "spring.cloud.nacos.config.enabled=false",
                "spring.cloud.nacos.discovery.enabled=false",
                "spring.mvc.cors.allowed-origins[0]=https://example.com",
                "spring.mvc.cors.allow-credentials=true"
        }
)
class SoarWebStarterIT {

    @LocalServerPort
    private int port;

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void startsEmbeddedWebApplicationWithStarterBeans() {
        ResponseEntity<String> response = restTemplate.getForEntity("http://localhost:" + port + "/", String.class);

        assertThat(port).isPositive();
        assertThat(response.getStatusCode().is2xxSuccessful() || response.getStatusCode() == HttpStatus.NOT_FOUND).isTrue();
        assertThat(applicationContext.getBeansOfType(CorsProperties.class)).hasSize(1);
        assertThat(applicationContext.getBeansOfType(CorsFilter.class)).hasSize(1);
        assertThat(applicationContext.getBeansOfType(WebSocketHandler.class)).hasSize(1);
        assertThat(applicationContext.getBeansOfType(SoarFederationController.class)).hasSize(1);
        assertThat(applicationContext.getBean(SoarFederationController.class).remotes("dev").getCode()).isZero();
        assertThat(applicationContext.getBean(SoarFederationController.class).remotes("dev").getData()).isEmpty();
        assertThat(applicationContext.containsBean("xssFilterRegistrationBean")).isTrue();
    }

    @SpringBootApplication(proxyBeanMethods = false)
    @ImportAutoConfiguration(SoarWebAutoConfiguration.class)
    static class TestApplication {
    }
}
