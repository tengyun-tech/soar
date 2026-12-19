package com.soar.fstore.disk;


import com.soar.util.Convert;
import com.soar.util.StringUtils;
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
public class DiskConditional implements Condition {
    @Override
    public boolean matches(ConditionContext context, AnnotatedTypeMetadata metadata) {
        String isEnable = context.getEnvironment().getProperty("fstore.enable");
        if (StringUtils.isEmpty(isEnable) || !Convert.toBool(isEnable)) {
            return true;
        }
        FStoreType type = context.getEnvironment().getProperty("fstore.store-type", FStoreType.class);
        return FStoreType.DISK.equals(type);
    }
}
