package com.soar.web.configuration;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * xss 配置
 *
 * @author apple
 * @date 2022/03/23
 */
@ConfigurationProperties(prefix = XssFilterProperties.XSS_PREFIX)
@Data
public class XssFilterProperties {
    public static final String XSS_PREFIX = "xss";
    /**
     * 是否打开
     */
    private boolean enabled;
    /**
     * 排除链接
     */
    private String excludes;
    /**
     * 包含链接
     */
    private String includes;
    /**
     * 过滤链接
     */
    private String urlPatterns;
    /**
     * 字符串编码
     */
    private String encoding;
}
