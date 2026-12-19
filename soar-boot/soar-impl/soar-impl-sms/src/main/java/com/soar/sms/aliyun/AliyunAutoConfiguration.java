package com.soar.sms.aliyun;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.Configuration;

/**
 * 云片网 (YunpianAutoConfiguration) 的实现类
 *
 * @author apple
 * @date 2022/7/2 14:28
 */
@Configuration
@ConditionalOnClass({AliyunConfig.class})
@EnableConfigurationProperties(AliyunConfig.class)
@Slf4j
@AllArgsConstructor
@Conditional(AliyunConditional.class)
public class AliyunAutoConfiguration {
}
