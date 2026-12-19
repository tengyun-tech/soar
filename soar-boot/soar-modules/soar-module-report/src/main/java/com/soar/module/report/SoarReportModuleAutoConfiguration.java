package com.soar.module.report;

import com.soar.kernel.common.app.SoarModuleDescriptor;
import com.soar.report.service.IReportService;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@ConditionalOnClass(IReportService.class)
public class SoarReportModuleAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(name = "soarReportModuleDescriptor")
    public SoarModuleDescriptor soarReportModuleDescriptor() {
        return new SoarModuleDescriptor(
                "soar-module-report",
                "Report Module",
                "JasperReport and UReport based reporting capabilities",
                "soar-impl-report"
        );
    }
}
