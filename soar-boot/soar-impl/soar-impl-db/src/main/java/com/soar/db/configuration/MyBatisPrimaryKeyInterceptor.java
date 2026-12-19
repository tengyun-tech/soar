package com.soar.db.configuration;

import com.soar.util.DataUtil;
import com.soar.util.IdUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlCommandType;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Plugin;
import org.apache.ibatis.plugin.Signature;
import org.springframework.stereotype.Component;

import java.io.DataInput;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.Properties;

/**
 * Assign bigint ids in application code because the V8 schema no longer uses identity columns.
 */
@Slf4j
@Component
@Intercepts({
    @Signature(type = Executor.class, method = "update", args = {MappedStatement.class, Object.class})
})
public class MyBatisPrimaryKeyInterceptor implements Interceptor {
    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        Object[] args = invocation.getArgs();
        MappedStatement statement = (MappedStatement) args[0];
        if (statement.getSqlCommandType() == SqlCommandType.INSERT) {
            assignId(args[1]);
        }
        return invocation.proceed();
    }

    private void assignId(Object parameterObject) {
        if (parameterObject == null) {
            return;
        }
        if (parameterObject instanceof Map<?, ?> map) {
            for (Object value : map.values()) {
                assignId(value);
            }
            return;
        }
        Object value = DataUtil.get(parameterObject, "id");
        if (value != null) {
            return;
        }
        DataUtil.set(parameterObject, "id", IdUtils.nextId());
    }

    @Override
    public Object plugin(Object target) {
        return Plugin.wrap(target, this);
    }

    @Override
    public void setProperties(Properties properties) {
    }
}
