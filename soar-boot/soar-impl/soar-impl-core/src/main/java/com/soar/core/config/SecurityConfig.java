package com.soar.core.config;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component("securityConfig")
@ConfigurationProperties(prefix = SecurityConfig.PREFIX)
public class SecurityConfig {
    public static final String PREFIX = "security";
    private String supercode;
    private Integer limitPhoneLogin = 30;
}

