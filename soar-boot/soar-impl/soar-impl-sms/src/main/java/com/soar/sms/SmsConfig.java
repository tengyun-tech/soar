package com.soar.sms;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 短信服务配置 (SmsConfig) 的实现类
 *
 * @author apple
 * @date 2022/7/2 13:49
 */
@ConfigurationProperties(prefix = SmsConfig.PREFIX)
@Data
public class SmsConfig {
    public static final String PREFIX = "sms";
    private boolean enable = false;
    private SmsType smsType;
}
