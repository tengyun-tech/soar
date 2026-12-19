package com.soar.module.job;

import com.soar.job.service.SysJobService;
import com.soar.kernel.common.app.SoarModuleDescriptor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@ConditionalOnClass(SysJobService.class)
public class SoarJobModuleAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(name = "soarJobModuleDescriptor")
    public SoarModuleDescriptor soarJobModuleDescriptor() {
        return new SoarModuleDescriptor(
                "soar-module-job",
                "Job Module",
                "Quartz job scheduling and execution capabilities",
                "soar-impl-job"
        );
    }
}
