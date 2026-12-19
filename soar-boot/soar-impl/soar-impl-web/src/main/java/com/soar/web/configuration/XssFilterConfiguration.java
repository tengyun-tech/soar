package com.soar.web.configuration;

import com.soar.web.xss.XssFilter;
import jakarta.servlet.DispatcherType;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

/**
 * xss 过滤动装配
 *
 * @author apple
 * @date 2022/03/23
 */
@Configuration
@EnableConfigurationProperties(XssFilterProperties.class)
public class XssFilterConfiguration {
    private XssFilterProperties XssFilterProperties;

    public XssFilterConfiguration(XssFilterProperties XssFilterProperties) {
        this.XssFilterProperties = XssFilterProperties;
    }

    @Bean
    public FilterRegistrationBean<XssFilter> xssFilterRegistrationBean() {
        FilterRegistrationBean<XssFilter> registration = new FilterRegistrationBean<>();
        registration.setDispatcherTypes(DispatcherType.REQUEST);
        registration.setFilter(new XssFilter());
        if(XssFilterProperties.getUrlPatterns()!=null) {
            registration.addUrlPatterns(XssFilterProperties.getUrlPatterns().split(","));
        }
        registration.setName("XssFilter");
        registration.setOrder(Integer.MAX_VALUE);
        Map<String, String> initParameters = new HashMap<>(4);
        initParameters.put("excludes", null== XssFilterProperties.getExcludes()?"": XssFilterProperties.getExcludes());
        initParameters.put("includes", null== XssFilterProperties.getIncludes()?"": XssFilterProperties.getIncludes());
        initParameters.put("enabled", Boolean.toString(XssFilterProperties.isEnabled()));
        initParameters.put("encoding", null== XssFilterProperties.getEncoding()?"": XssFilterProperties.getEncoding());
        registration.setInitParameters(initParameters);
        return registration;
    }

}
