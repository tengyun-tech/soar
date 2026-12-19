package com.soar.admin.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.soar.auth.filter.JwtFilter;
import com.soar.auth.keycloak.KeycloakBearerTokenResolver;
import com.soar.auth.keycloak.KeycloakJwtAuthenticationConverter;
import com.soar.auth.model.JwtProperties;
import com.soar.auth.model.LoginUser;
import com.soar.auth.model.MyGrantedAuthority;
import com.soar.auth.security.CustomPermissionEvaluator;
import com.soar.auth.service.TokenService;
import com.soar.auth.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(
        classes = SoarAdminAppControllerIT.TestApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "server.port=0",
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
class SoarAdminAppControllerIT {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private StubTokenService tokenService;

    @Autowired
    private StubUserService userService;

    @BeforeEach
    void setUpSecurityStubs() {
        tokenService.setLoginUser(loginUser());
        userService.setUserDetails(
                User.withUsername("framework-admin")
                        .password("{noop}secret")
                        .authorities("ROLE_ADMIN")
                        .build()
        );
    }

    @Test
    void exposesFrameworkContractEndpoints() throws Exception {
        ResponseEntity<String> healthResponse = response("/framework/admin/health");
        JsonNode health = body(healthResponse);
        assertThat(healthResponse.getHeaders().getFirst("X-Trace-Id")).isNotBlank();
        assertThat(health.path("code").asInt()).isZero();
        assertThat(health.path("data").path("app").asText()).isEqualTo("soar-admin-app");
        assertThat(health.path("data").path("starters")).anyMatch(node -> node.asText().equals("soar-starter-web"));
        assertThat(health.path("data").path("modules")).anyMatch(node -> node.asText().equals("soar-module-job"));

        JsonNode config = body("/framework/admin/config");
        assertThat(config.path("code").asInt()).isZero();
        assertThat(config.path("data").path("displayName").asText()).isEqualTo("Soar Admin App");
        assertThat(config.path("data").path("owner").asText()).isEqualTo("framework-team");
        assertThat(config.path("data").path("configCenterEnabled").asBoolean()).isFalse();

        JsonNode capabilities = body("/framework/admin/capabilities?pageNum=1&pageSize=5&type=all");
        assertThat(capabilities.path("code").asInt()).isZero();
        assertThat(capabilities.path("data").path("items").isArray()).isTrue();
        assertThat(capabilities.path("data").path("items")).anyMatch(node -> node.path("kind").asText().equals("starter"));
        assertThat(capabilities.path("data").path("items")).anyMatch(node -> node.path("kind").asText().equals("module"));
        assertThat(capabilities.path("data").path("total").asLong()).isGreaterThan(0L);

        JsonNode audits = body("/framework/admin/audits?pageNum=1&pageSize=20&method=GET");
        assertThat(audits.path("code").asInt()).isZero();
        assertThat(audits.path("data").path("items").isArray()).isTrue();
        assertThat(audits.path("data").path("items")).anyMatch(node ->
                node.path("path").asText().equals("/framework/admin/health")
                        && node.path("method").asText().equals("GET")
                        && node.path("status").asInt() == 200
        );

        ResponseEntity<String> telemetryIngestResponse = restTemplate.postForEntity(
                url("/telemetry/events"),
                telemetryPayload("Soar Admin App", "/framework/admin/health"),
                String.class
        );
        assertThat(telemetryIngestResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(telemetryIngestResponse.getHeaders().getFirst("X-Trace-Id")).isNotBlank();

        JsonNode telemetry = body("/framework/admin/telemetry?pageNum=1&pageSize=20&kind=page_view");
        assertThat(telemetry.path("code").asInt()).isZero();
        assertThat(telemetry.path("data").path("items").isArray()).isTrue();
        assertThat(telemetry.path("data").path("items")).anyMatch(node ->
                node.path("kind").asText().equals("page_view")
                        && node.path("appName").asText().equals("Soar Admin App")
                        && node.path("page").path("path").asText().equals("/framework/admin/health")
        );

        JsonNode federationRemotes = body("/federation/remotes?mode=dev");
        assertThat(federationRemotes.path("code").asInt()).isZero();
        assertThat(federationRemotes.path("data").isArray()).isTrue();
        assertThat(federationRemotes.path("data")).isEmpty();
    }

    @Test
    void returnsTypedFrameworkErrorsForInvalidRequests() throws Exception {
        ResponseEntity<String> capabilitiesResponse = response("/framework/admin/capabilities?pageNum=0&pageSize=5&type=all");
        assertThat(capabilitiesResponse.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(capabilitiesResponse.getHeaders().getFirst("X-Trace-Id")).isNotBlank();
        JsonNode capabilities = body(capabilitiesResponse);
        assertThat(capabilities.path("code").asInt()).isEqualTo(400);
        assertThat(capabilities.path("msg").asText()).contains("pageNum");
        assertThat(capabilities.path("data").isNull()).isTrue();

        ResponseEntity<String> auditsResponse = response("/framework/admin/audits?pageNum=1&pageSize=20&method=TRACE");
        assertThat(auditsResponse.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(auditsResponse.getHeaders().getFirst("X-Trace-Id")).isNotBlank();
        JsonNode audits = body(auditsResponse);
        assertThat(audits.path("code").asInt()).isEqualTo(400);
        assertThat(audits.path("msg").asText()).contains("method");
        assertThat(audits.path("data").isNull()).isTrue();

        ResponseEntity<String> telemetryResponse = response(
                "/framework/admin/telemetry?pageNum=1&pageSize=20&kind=runtime"
        );
        assertThat(telemetryResponse.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(telemetryResponse.getHeaders().getFirst("X-Trace-Id")).isNotBlank();
        JsonNode telemetry = body(telemetryResponse);
        assertThat(telemetry.path("code").asInt()).isEqualTo(400);
        assertThat(telemetry.path("msg").asText()).contains("kind");
        assertThat(telemetry.path("data").isNull()).isTrue();
    }

    private Map<String, Object> telemetryPayload(String appName, String path) {
        Map<String, Object> page = new LinkedHashMap<>();
        page.put("path", path);
        page.put("href", "http://localhost:" + port + path);
        page.put("title", "Health");
        page.put("routeName", "health");

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("source", "navigation");
        payload.put("referrer", "http://localhost:" + port + "/");

        Map<String, Object> event = new LinkedHashMap<>();
        event.put("kind", "page_view");
        event.put("appName", appName);
        event.put("timestamp", "2026-07-02T12:00:00Z");
        event.put("page", page);
        event.put("payload", payload);
        return event;
    }

    private JsonNode body(String path) throws Exception {
        ResponseEntity<String> response = response(path);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        return body(response);
    }

    private JsonNode body(ResponseEntity<String> response) throws Exception {
        return objectMapper.readTree(response.getBody());
    }

    private ResponseEntity<String> response(String path) {
        return restTemplate.getForEntity(url(path), String.class);
    }

    private String url(String path) {
        return "http://localhost:" + port + path;
    }

    private LoginUser loginUser() {
        LoginUser loginUser = new LoginUser();
        loginUser.setUserName("framework-admin");
        loginUser.setAuthorities(List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
        return loginUser;
    }

    @SpringBootApplication(proxyBeanMethods = false)
    @ImportAutoConfiguration({
            com.soar.starter.web.SoarWebAutoConfiguration.class,
            com.soar.starter.auth.SoarAuthAutoConfiguration.class,
            com.soar.starter.cache.SoarCacheAutoConfiguration.class,
            com.soar.starter.observability.SoarObservabilityAutoConfiguration.class,
            com.soar.module.system.SoarSystemModuleAutoConfiguration.class,
            com.soar.module.job.SoarJobModuleAutoConfiguration.class
    })
    @Import({SoarAdminAppController.class, AuthTestConfiguration.class})
    static class TestApplication {
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class AuthTestConfiguration {

        @Bean
        JwtFilter jwtFilter(TokenService tokenService) {
            return new JwtFilter(tokenService);
        }

        @Bean
        TokenService tokenService() {
            return new StubTokenService();
        }

        @Bean
        JwtProperties jwtProperties() {
            return new JwtProperties();
        }

        @Bean
        UserService userService() {
            return new StubUserService();
        }

        @Bean
        CustomPermissionEvaluator customPermissionEvaluator() {
            return new CustomPermissionEvaluator();
        }

        @Bean
        KeycloakJwtAuthenticationConverter keycloakJwtAuthenticationConverter(UserService userService) {
            return new KeycloakJwtAuthenticationConverter(userService);
        }

        @Bean
        KeycloakBearerTokenResolver keycloakBearerTokenResolver() {
            return new KeycloakBearerTokenResolver();
        }
    }

    static class StubUserService implements UserService {

        private UserDetails userDetails = User.withUsername("framework-admin")
                .password("{noop}secret")
                .authorities("ROLE_ADMIN")
                .build();

        void setUserDetails(UserDetails userDetails) {
            this.userDetails = userDetails;
        }

        @Override
        public UserDetails loadUserByUsername(String username) {
            return userDetails;
        }

        @Override
        public UserDetails loadOrCreateUser(String externalId, String username, String name, String email) {
            return userDetails;
        }

        @Override
        public List<MyGrantedAuthority> getAuthorities(Long userId, boolean isAdmin) {
            return List.of();
        }
    }

    static class StubTokenService extends TokenService {

        private LoginUser loginUser;

        StubTokenService() {
            super(null, new JwtProperties());
        }

        void setLoginUser(LoginUser loginUser) {
            this.loginUser = loginUser;
        }

        @Override
        public LoginUser getLoginUser(HttpServletRequest request) {
            return loginUser;
        }
    }
}
