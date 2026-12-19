package com.soar.fstore.oss;


import com.soar.fstore.FStoreType;
import org.springframework.context.annotation.Condition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.core.type.AnnotatedTypeMetadata;

/**
 * oss 注入控制
 *
 * @author apple
 * @date 2022/03/23
 */
public class OssConditional implements Condition {
    @Override
    public boolean matches(ConditionContext context, AnnotatedTypeMetadata metadata) {
        FStoreType type = context.getEnvironment().getProperty("fstore.store-type", FStoreType.class);
        return FStoreType.OSS.equals(type);
    }
}
