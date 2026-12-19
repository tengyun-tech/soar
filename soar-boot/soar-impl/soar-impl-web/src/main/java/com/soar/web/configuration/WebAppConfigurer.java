package com.soar.web.configuration;

import lombok.RequiredArgsConstructor;
import org.springframework.core.convert.converter.Converter;
import org.springframework.format.FormatterRegistry;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 通用配置
 *
 * @author apple
 * @date 2022/03/23
 */
@Configuration
@RequiredArgsConstructor
public class WebAppConfigurer implements WebMvcConfigurer {

    
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverter(new StringToDateConverter());
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        //文件上传路径
        // registry.addResourceHandler("/resources/**").addResourceLocations("file:" + projectConfig.getProfile());

        //swagger配置
        //registry.addResourceHandler("swagger-ui.html").addResourceLocations("classpath:/META-INF/resources/");
        //registry.addResourceHandler("/webjars/**").addResourceLocations("classpath:/META-INF/resources/webjars/");
    }
    static class StringToDateConverter implements Converter<String, Date> {

        private static final String[] PATTERNS = {
                "yyyy-MM-dd HH:mm:ss",
                "yyyy-MM-dd"
        };

        
        public Date convert(String source) {
            if (source == null) {
                return null;
            }
            String value = source.trim();
            if (value.isEmpty()) {
                return null;
            }
            for (String pattern : PATTERNS) {
                Date parsed = tryParse(value, pattern);
                if (parsed != null) {
                    return parsed;
                }
            }
            throw new IllegalArgumentException("Invalid date value: " + source);
        }

        private Date tryParse(String value, String pattern) {
            try {
                SimpleDateFormat format = new SimpleDateFormat(pattern);
                format.setLenient(false);
                return format.parse(value);
            } catch (ParseException ex) {
                return null;
            }
        }
    }
}
