package com.soar.module.report;

import com.soar.kernel.common.app.SoarModuleDescriptor;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class SoarReportModuleAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(SoarReportModuleAutoConfiguration.class));

    @Test
    void registersReportModuleDescriptor() {
        contextRunner.run((context) -> {
            assertThat(context).hasSingleBean(SoarModuleDescriptor.class);
            SoarModuleDescriptor descriptor = context.getBean(SoarModuleDescriptor.class);
            assertThat(descriptor.getId()).isEqualTo("soar-module-report");
            assertThat(descriptor.getLegacyModule()).isEqualTo("soar-impl-report");
        });
    }
}
