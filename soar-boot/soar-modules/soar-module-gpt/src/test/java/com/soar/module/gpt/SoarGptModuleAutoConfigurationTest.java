package com.soar.module.gpt;

import com.soar.kernel.common.app.SoarModuleDescriptor;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class SoarGptModuleAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(SoarGptModuleAutoConfiguration.class));

    @Test
    void registersGptModuleDescriptor() {
        contextRunner.run((context) -> {
            assertThat(context).hasSingleBean(SoarModuleDescriptor.class);
            SoarModuleDescriptor descriptor = context.getBean(SoarModuleDescriptor.class);
            assertThat(descriptor.getId()).isEqualTo("soar-module-gpt");
            assertThat(descriptor.getLegacyModule()).isEqualTo("soar-impl-gpt");
        });
    }
}
