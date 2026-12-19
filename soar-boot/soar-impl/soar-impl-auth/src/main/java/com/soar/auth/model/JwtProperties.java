package com.soar.auth.model;


import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * token配置类
 *
 * @author apple
 * @date 2022/03/23
 */
@ConfigurationProperties(prefix = "token")
@Component
@Data
public class JwtProperties {
    /**
     * token过期时间，单位分钟
     */
    Long tokenExpireTime = 60L;
    /**
     * 记住密码时token的过期时间，单位分钟<br/>
     * 默认15天
     */
    Long rememberMeTokenExpireTime = 60 * 24 * 15L;
    /**
     * 刷新Token过期时间，单位分钟
     */
    Long refreshTokenExpireTime = 30L;
    /**
     * 最大空闲时间
     *
     * @author Tengyun Tech
     * @date 2024/7/17 10:36
     */
    Long maxIdleTime = 30L;
    /**
     * token加密密钥
     */
    String secretKey;
    /**
     * 白名单
     */
    String whiteList;
}