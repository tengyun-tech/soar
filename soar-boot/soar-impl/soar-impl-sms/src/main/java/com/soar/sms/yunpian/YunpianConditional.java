package com.soar.sms.yunpian;

import com.soar.sms.SmsType;
import org.springframework.context.annotation.Condition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.core.type.AnnotatedTypeMetadata;

/**
 * Yunpian 注入控制
 *
 * @author apple
 * @date 2022/03/23
 */
public class YunpianConditional implements Condition {
    @Override
    public boolean matches(ConditionContext context, AnnotatedTypeMetadata metadata) {
        SmsType type = context.getEnvironment().getProperty("sms.sms-type", SmsType.class);
        return SmsType.YUNPIAN.equals(type);
    }
}
