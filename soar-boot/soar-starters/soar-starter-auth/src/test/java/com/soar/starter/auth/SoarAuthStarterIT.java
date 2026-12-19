package com.soar.starter.auth;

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
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(
        classes = SoarAuthStarterIT.TestApplication.class,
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
class SoarAuthStarterIT {

    @LocalServerPort
    private int port;

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void startsSecurityInfrastructureAndProtectsRoutes() {
        ResponseEntity<String> response =
                restTemplate.getForEntity("http://localhost:" + port + "/secured/ping", String.class);

        assertThat(port).isPositive();
        assertThat(response.getStatusCode().is4xxClientError()).isTrue();
        assertThat(response.getStatusCode()).isIn(HttpStatus.UNAUTHORIZED, HttpStatus.FORBIDDEN);
        assertThat(applicationContext.getBeansOfType(SecurityFilterChain.class)).hasSize(1);
        assertThat(applicationContext.getBeansOfType(JwtFilter.class)).hasSize(1);
        assertThat(applicationContext.getBeansOfType(PasswordEncoder.class)).hasSize(1);
        assertThat(applicationContext.containsBean("authenticationProvider")).isTrue();
    }

    @SpringBootApplication(proxyBeanMethods = false)
    @ImportAutoConfiguration(SoarAuthAutoConfiguration.class)
    @Import({ProtectedController.class, AuthTestConfiguration.class})
    static class TestApplication {
    }

    @RestController
    static class ProtectedController {

        @GetMapping("/secured/ping")
        String ping() {
            return "pong";
        }
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class AuthTestConfiguration {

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
            return new TestUserService();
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

    static class TestUserService implements UserService {

        @Override
        public UserDetails loadUserByUsername(String username) {
            return User.withUsername(username)
                    .password("{noop}secret")
                    .authorities("ROLE_USER")
                    .build();
        }

        @Override
        public UserDetails loadOrCreateUser(String externalId, String username, String name, String email) {
            return loadUserByUsername(username == null ? externalId : username);
        }

        @Override
        public List<MyGrantedAuthority> getAuthorities(Long userId, boolean isAdmin) {
            return List.of();
        }
    }

    static class StubTokenService extends TokenService {

        StubTokenService() {
            super(null, new JwtProperties());
        }

        @Override
        public LoginUser getLoginUser(HttpServletRequest request) {
            return null;
        }
    }
}
