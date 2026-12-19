package com.soar.web.configuration;

import com.soar.util.StringUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.Collections;
import java.util.List;

/**
 * 跨域请求过滤器
 *
 * @author apple
 * @date 2022/03/23
 */
@Configuration
@RequiredArgsConstructor
public class CorsFilterConfiguration {
    private final CorsProperties corsProperties;

    private boolean isEmpty(List<String> arr) {
        if (arr == null || arr.size() == 0) {
            return true;
        }
        return false;
    }

    @Bean
    public CorsFilter corsFilter() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        CorsConfiguration corsConfiguration = new CorsConfiguration();
        corsConfiguration.setAllowCredentials(corsProperties.isAllowCredentials());
        corsConfiguration.setAllowedOrigins(corsProperties.getAllowedOrigins());
        corsConfiguration.setAllowedOriginPatterns(corsProperties.getAllowedOriginPatterns());
        corsConfiguration.setAllowedHeaders(isEmpty(corsProperties.getAllowedHeaders()) ? Collections.singletonList(CorsConfiguration.ALL) : corsProperties.getAllowedHeaders());
        corsConfiguration.setAllowedMethods(isEmpty(corsProperties.getAllowedMethods()) ? Collections.singletonList(CorsConfiguration.ALL) : corsProperties.getAllowedMethods());
        corsConfiguration.setExposedHeaders(isEmpty(corsProperties.getExposedHeaders()) ? Collections.singletonList(CorsConfiguration.ALL) : corsProperties.getExposedHeaders());
        corsConfiguration.setMaxAge(corsProperties.getMaxAge());
        source.registerCorsConfiguration(StringUtils.isEmpty(corsProperties.getMapping()) ? "/**" : corsProperties.getMapping(), corsConfiguration);
        //FilterRegistrationBean<CorsFilter> bean = new FilterRegistrationBean<>(new CorsFilter(source));
        //bean.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return new CorsFilter(source);
    }
}
