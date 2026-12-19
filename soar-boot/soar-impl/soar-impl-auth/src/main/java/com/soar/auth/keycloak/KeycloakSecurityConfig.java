package com.soar.auth.keycloak;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import java.util.List;

@Configuration
@Slf4j
@ConditionalOnProperty(name = "spring.security.oauth2.resourceserver.jwt.issuers")
public class KeycloakSecurityConfig {

    @Value("${spring.security.oauth2.resourceserver.jwt.issuers}")
    private List<String> issuers;

    @Value("${spring.security.oauth2.resourceserver.jwt.jwk-set-uri}")
    private String jwkSetUri;

    @Bean
    JwtDecoder jwtDecoder() {
        log.info("jwk-set-uri: {}", jwkSetUri);
        if (issuers == null || issuers.isEmpty()) {
            throw new RuntimeException("issuers cannot be empty");
        }
        log.info("issuers: ");
        for(String issuer : issuers) {
            log.info(issuer);
        }

        NimbusJwtDecoder decoder = NimbusJwtDecoder
                .withJwkSetUri(jwkSetUri)
                .build();

        // 自定义 issuer 校验器：支持多个
        OAuth2TokenValidator<Jwt> issuerValidator = jwt -> {
            String issuer = jwt.getIssuer().toString();
            if (issuers!=null && issuers.contains(issuer)) {
                return OAuth2TokenValidatorResult.success();
            } else {
                return OAuth2TokenValidatorResult.failure(
                        new OAuth2Error("invalid_token", "Invalid issuer: " + issuer, null)
                );
            }
        };

        // 组合默认校验（时间、签名等） + 我们的多iss校验
        OAuth2TokenValidator<Jwt> validator = new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefault(),  // 默认校验（包括时间戳等）
                issuerValidator
        );

        decoder.setJwtValidator(validator);
        return decoder;
    }
}
