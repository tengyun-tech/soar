package com.soar.module.job;

import com.soar.kernel.common.app.SoarModuleDescriptor;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class SoarJobModuleAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(SoarJobModuleAutoConfiguration.class));

    @Test
    void registersJobModuleDescriptor() {
        contextRunner.run((context) -> {
            assertThat(context).hasSingleBean(SoarModuleDescriptor.class);
            SoarModuleDescriptor descriptor = context.getBean(SoarModuleDescriptor.class);
            assertThat(descriptor.getId()).isEqualTo("soar-module-job");
            assertThat(descriptor.getLegacyModule()).isEqualTo("soar-impl-job");
        });
    }
}
