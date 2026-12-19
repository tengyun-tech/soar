package com.soar.fstore.minio;


import com.soar.fstore.FStoreType;
import org.springframework.context.annotation.Condition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.core.type.AnnotatedTypeMetadata;

/**
 * Minio 注入控制
 *
 * @author apple
 * @date 2022/03/23
 */
public class MinioConditional implements Condition {
    @Override
    public boolean matches(ConditionContext context, AnnotatedTypeMetadata metadata) {
        FStoreType type = context.getEnvironment().getProperty("fstore.store-type", FStoreType.class);
        return FStoreType.MINIO.equals(type);
    }
}
