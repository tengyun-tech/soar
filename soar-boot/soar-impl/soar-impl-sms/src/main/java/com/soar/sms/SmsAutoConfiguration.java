package com.soar.sms;

import com.soar.sms.aliyun.AliyunService;
import com.soar.sms.yunpian.YunpianService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 文件服务自动注入
 *
 * @author apple
 * @date 2022/03/23
 */
@Configuration
@EnableConfigurationProperties(SmsConfig.class)
@Slf4j
public class SmsAutoConfiguration {
    private final SmsConfig smsConfig;
    private final DefaultSmsService defaultSmsService;
    private final AliyunService aliyunService;
    private final YunpianService yunpianService;

    public SmsAutoConfiguration(SmsConfig smsConfig, DefaultSmsService defaultSmsService, AliyunService aliyunService, YunpianService yunpianService) {
        this.smsConfig = smsConfig;
        this.defaultSmsService = defaultSmsService;
        this.aliyunService = aliyunService;
        this.yunpianService = yunpianService;
        log.info("SmsService 初始化...");
    }

    @Bean("smsService")
    public ISmsService iSmsServiceFactory() {
        if (!smsConfig.isEnable()) {
            return defaultSmsService;
        }
        if (smsConfig.getSmsType() == SmsType.ALIYUN) {
            return aliyunService;
        } else if (smsConfig.getSmsType() == SmsType.YUNPIAN) {
            return yunpianService;
        }
        throw new RuntimeException("不支持的消息类型");
    }

}
