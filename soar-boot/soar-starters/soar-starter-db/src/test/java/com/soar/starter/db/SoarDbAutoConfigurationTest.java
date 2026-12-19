package com.soar.starter.db;

import com.soar.db.encrypt.IbatisHandlerConfiguration;
import com.soar.db.configuration.MyBatisPrimaryKeyInterceptor;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class SoarDbAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(SoarDbAutoConfiguration.class));

    @Test
    void createsEncryptHandlerConfigurationWhenEnabled() {
        contextRunner
                .withPropertyValues(
                        "mybatis.encrypt.enable=true",
                        "mybatis.encrypt.sm4.access-key=access-key-12345",
                        "mybatis.encrypt.sm4.secret-key=secret-key-12345"
                )
                .run((context) -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context).hasSingleBean(IbatisHandlerConfiguration.class);
                });
    }

    @Test
    void skipsEncryptHandlerConfigurationWhenDisabled() {
        contextRunner.run((context) ->
                assertThat(context).doesNotHaveBean(IbatisHandlerConfiguration.class));
    }

    @Test
    void registersPrimaryKeyInterceptor() {
        contextRunner.run((context) -> {
            assertThat(context).hasNotFailed();
            assertThat(context).hasSingleBean(MyBatisPrimaryKeyInterceptor.class);
        });
    }
}
