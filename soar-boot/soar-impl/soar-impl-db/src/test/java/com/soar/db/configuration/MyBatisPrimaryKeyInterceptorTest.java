package com.soar.db.configuration;

import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlCommandType;
import org.apache.ibatis.plugin.Invocation;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MyBatisPrimaryKeyInterceptorTest {

    private final MyBatisPrimaryKeyInterceptor interceptor = new MyBatisPrimaryKeyInterceptor();

    @Test
    void insertAssignsIdWhenEntityIdIsNull() throws Throwable {
        SampleEntity entity = new SampleEntity();
        Invocation invocation = invocation(SqlCommandType.INSERT, entity, 1);

        Object result = interceptor.intercept(invocation);

        assertThat(result).isEqualTo(1);
        assertThat(entity.getId()).isNotNull();
    }

    @Test
    void insertKeepsExistingId() throws Throwable {
        SampleEntity entity = new SampleEntity();
        entity.setId(99L);
        Invocation invocation = invocation(SqlCommandType.INSERT, entity, 1);

        interceptor.intercept(invocation);

        assertThat(entity.getId()).isEqualTo(99L);
    }

    @Test
    void insertAssignsIdInsideParameterMap() throws Throwable {
        SampleEntity entity = new SampleEntity();
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("param1", entity);
        parameters.put("ew", "ignored");
        Invocation invocation = invocation(SqlCommandType.INSERT, parameters, 1);

        interceptor.intercept(invocation);

        assertThat(entity.getId()).isNotNull();
    }

    @Test
    void nonInsertLeavesIdUntouched() throws Throwable {
        SampleEntity entity = new SampleEntity();
        Invocation invocation = invocation(SqlCommandType.UPDATE, entity, 1);

        interceptor.intercept(invocation);

        assertThat(entity.getId()).isNull();
    }

    private Invocation invocation(SqlCommandType sqlCommandType, Object parameter, Object proceedResult) throws Exception {
        MappedStatement mappedStatement = mock(MappedStatement.class);
        when(mappedStatement.getSqlCommandType()).thenReturn(sqlCommandType);

        Executor executor = mock(Executor.class);
        Method method = Executor.class.getMethod("update", MappedStatement.class, Object.class);
        when(executor.update(mappedStatement, parameter)).thenReturn((Integer) proceedResult);
        return new Invocation(executor, method, new Object[]{mappedStatement, parameter});
    }

    static class SampleEntity {
        private Long id;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }
    }
}
