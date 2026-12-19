package com.soar.starter.web;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class SoarWebInvalidPropertiesTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(SoarWebAutoConfiguration.class))
            .withPropertyValues(
                    "spring.mvc.cors.allowed-origins[0]=https://example.com",
                    "spring.mvc.cors.allow-credentials=true",
                    "soar.app.name=Soar_Invalid"
            );

    @Test
    void failsWhenAppNameDoesNotMatchSchema() {
        contextRunner.run((context) -> {
            assertThat(context).hasFailed();
            assertThat(context.getStartupFailure())
                    .hasRootCauseInstanceOf(org.springframework.boot.context.properties.bind.validation.BindValidationException.class)
                    .rootCause()
                    .hasMessageContaining("soar.app.name")
                    .hasMessageContaining("lowercase letters, numbers and hyphen");
        });
    }
}
