package com.soar.starter.auth;

import com.soar.auth.SecurityConfiguration;
import com.soar.auth.filter.JwtFilter;
import com.soar.auth.keycloak.KeycloakBearerTokenResolver;
import com.soar.auth.keycloak.KeycloakJwtAuthenticationConverter;
import com.soar.auth.model.JwtProperties;
import com.soar.auth.security.CustomPermissionEvaluator;
import com.soar.auth.service.TokenService;
import com.soar.auth.service.UserService;
import com.soar.cache.redis.ICacheService;
import com.soar.kernel.common.app.SoarStarterDescriptor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

@AutoConfiguration
@Import(SecurityConfiguration.class)
public class SoarAuthAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public JwtProperties jwtProperties() {
        return new JwtProperties();
    }

    @Bean
    @ConditionalOnMissingBean
    public TokenService tokenService(ICacheService cacheService, JwtProperties properties) {
        return new TokenService(cacheService, properties);
    }

    @Bean
    @ConditionalOnMissingBean
    public CustomPermissionEvaluator customPermissionEvaluator() {
        return new CustomPermissionEvaluator();
    }

    @Bean
    @ConditionalOnMissingBean
    public KeycloakBearerTokenResolver keycloakBearerTokenResolver() {
        return new KeycloakBearerTokenResolver();
    }

    @Bean
    @ConditionalOnBean(UserService.class)
    @ConditionalOnMissingBean
    public KeycloakJwtAuthenticationConverter keycloakJwtAuthenticationConverter(UserService userService) {
        return new KeycloakJwtAuthenticationConverter(userService);
    }

    @Bean
    @ConditionalOnMissingBean(JwtFilter.class)
    public JwtFilter jwtFilter(TokenService tokenService) {
        return new JwtFilter(tokenService);
    }

    @Bean
    @ConditionalOnMissingBean(name = "soarAuthStarterDescriptor")
    public SoarStarterDescriptor soarAuthStarterDescriptor() {
        return new SoarStarterDescriptor(
                "soar-starter-auth",
                "Auth Starter",
                "Authentication, authorization and security filter chain support"
        );
    }
}
