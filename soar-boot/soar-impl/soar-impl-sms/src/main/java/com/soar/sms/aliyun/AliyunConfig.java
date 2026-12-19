package com.soar.sms.aliyun;

import com.soar.sms.SmsConfig;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * yunpian 配置
 *
 * @author apple
 * @date 2022/03/23
 */
@Data
@ConfigurationProperties(prefix = AliyunConfig.PREFIX)
@Component
public class AliyunConfig {
    public static final String PREFIX = SmsConfig.PREFIX +".aliyun";
    private String signName;
    private String region;
    private String accessKey;
    private String secret;
    /**
     * 验证码短信模版code
     */
    private String tmpValidCode;

}
