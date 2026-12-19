package com.soar.module.system;

import com.soar.kernel.common.app.SoarModuleDescriptor;
import com.soar.system.service.UserDetailsService;
import org.apache.ibatis.annotations.Mapper;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

@AutoConfiguration
@ConditionalOnClass(UserDetailsService.class)
@ComponentScan("com.soar.system")
@MapperScan(basePackages = "com.soar.system.mapper", annotationClass = Mapper.class)
public class SoarSystemModuleAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(name = "soarSystemModuleDescriptor")
    public SoarModuleDescriptor soarSystemModuleDescriptor() {
        return new SoarModuleDescriptor(
                "soar-module-system",
                "System Module",
                "System management, dictionary, notice and profile capabilities",
                "soar-impl-system"
        );
    }
}
