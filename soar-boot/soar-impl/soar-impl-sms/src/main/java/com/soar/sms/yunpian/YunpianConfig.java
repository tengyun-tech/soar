package com.soar.sms.yunpian;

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
@ConfigurationProperties(prefix = YunpianConfig.PREFIX)
@Component
public class YunpianConfig {
    public static final String PREFIX = SmsConfig.PREFIX +".yunpian";

    private String apikey;
    private String signName;
    /**
     * 验证码短信模版code
     */
    private String tmpValidCode;

}
