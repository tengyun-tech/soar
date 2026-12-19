package com.soar.starter.db;

import com.soar.db.configuration.DruidConfiguration;
import com.soar.db.configuration.MyBatisConfiguration;
import com.soar.db.configuration.MyBatisPrimaryKeyInterceptor;
import com.soar.db.encrypt.IbatisHandlerConfiguration;
import com.soar.kernel.common.app.SoarStarterDescriptor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

@AutoConfiguration
@Import({
        DruidConfiguration.class,
        MyBatisConfiguration.class,
        MyBatisPrimaryKeyInterceptor.class,
        IbatisHandlerConfiguration.class
})
public class SoarDbAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(name = "soarDbStarterDescriptor")
    public SoarStarterDescriptor soarDbStarterDescriptor() {
        return new SoarStarterDescriptor(
                "soar-starter-db",
                "DB Starter",
                "Datasource, MyBatis and SQL crypto integration support"
        );
    }
}
