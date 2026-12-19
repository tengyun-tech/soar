package com.soar.starter.file;

import com.soar.fstore.IFStoreService;
import com.soar.fstore.disk.DiskStoreService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class SoarFileAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(SoarFileAutoConfiguration.class))
            .withPropertyValues("fstore.disk.base-path=target/test-fstore");

    @Test
    void fallsBackToDiskStoreWhenNoExternalStoreIsEnabled() {
        contextRunner.run((context) -> {
            assertThat(context).hasNotFailed();
            assertThat(context).hasSingleBean(IFStoreService.class);
            assertThat(context).hasSingleBean(DiskStoreService.class);
        });
    }
}
