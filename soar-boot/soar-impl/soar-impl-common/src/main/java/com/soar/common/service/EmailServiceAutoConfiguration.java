package com.soar.common.service;

import com.soar.cache.redis.ICacheService;
import com.soar.common.service.impl.DefaultEmailService;
import com.soar.common.service.impl.EmailService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSenderImpl;

@Configuration
public class EmailServiceAutoConfiguration {
    @Bean
    @ConditionalOnProperty(
            prefix = "spring.mail",
            name = {"host"}
    )
    public EmailService emailService(JavaMailSenderImpl mailSender, ICacheService cacheService) {
        return new EmailService(mailSender, cacheService);
    }

    @Bean
    @ConditionalOnMissingBean(EmailService.class)
    public IEmailService defaultEmailService() {
        return new DefaultEmailService();
    }
}
