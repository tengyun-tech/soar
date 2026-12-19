package com.soar.starter.auth;

import com.soar.auth.filter.JwtFilter;
import com.soar.auth.model.JwtProperties;
import com.soar.auth.model.LoginUser;
import com.soar.auth.model.MyGrantedAuthority;
import com.soar.auth.service.TokenService;
import com.soar.auth.service.UserService;
import com.soar.cache.redis.ICacheService;
import com.soar.kernel.common.app.SoarStarterDescriptor;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class SoarAuthAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(SoarAuthAutoConfiguration.class))
            .withUserConfiguration(AuthTestConfiguration.class);

    @Test
    void registersJwtFilterAndAuthStarterDescriptorWithoutComponentScan() {
        contextRunner.run((context) -> {
            assertThat(context).hasSingleBean(JwtFilter.class);
            assertThat(context).hasSingleBean(TokenService.class);
            assertThat(context).hasSingleBean(JwtProperties.class);
            assertThat(context).hasSingleBean(SoarStarterDescriptor.class);
            SoarStarterDescriptor descriptor = context.getBean(SoarStarterDescriptor.class);
            assertThat(descriptor.getId()).isEqualTo("soar-starter-auth");
        });
    }

    @Test
    void usesHostProvidedJwtFilter() {
        JwtFilter filter = new JwtFilter(new StubTokenService());
        contextRunner.withBean("customJwtFilter", JwtFilter.class, () -> filter)
                .run(context -> {
                    assertThat(context).hasSingleBean(JwtFilter.class);
                    assertThat(context.getBean(JwtFilter.class)).isSameAs(filter);
                });
    }

    @Configuration(proxyBeanMethods = false)
    static class AuthTestConfiguration {

        @Bean
        ICacheService cacheService() {
            return mock(ICacheService.class);
        }

        @Bean
        UserService userService() {
            return new TestUserService();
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
