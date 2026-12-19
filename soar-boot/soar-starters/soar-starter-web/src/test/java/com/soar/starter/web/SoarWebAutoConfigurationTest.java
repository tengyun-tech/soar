package com.soar.starter.web;

import com.soar.kernel.core.app.SoarAppDescriptorFactory;
import com.soar.kernel.core.app.SoarAppConfigSnapshotFactory;
import com.soar.kernel.core.app.SoarAppProperties;
import com.soar.kernel.core.app.SoarCapabilityCatalogFactory;
import com.soar.kernel.common.app.SoarAppDescriptor;
import com.soar.kernel.common.app.SoarAppConfigSnapshot;
import com.soar.kernel.common.app.SoarModuleDescriptor;
import com.soar.kernel.common.app.SoarStarterDescriptor;
import com.soar.socket.WebSocketHandler;
import com.soar.web.configuration.CorsProperties;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.CorsFilter;

import static org.assertj.core.api.Assertions.assertThat;

class SoarWebAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(SoarWebAutoConfiguration.class))
            .withUserConfiguration(TestModuleConfiguration.class)
            .withPropertyValues(
                    "spring.mvc.cors.allowed-origins[0]=https://example.com",
                    "spring.mvc.cors.allow-credentials=true",
                    "spring.cloud.nacos.config.enabled=true",
                    "spring.cloud.nacos.discovery.enabled=false",
                    "management.endpoints.web.exposure.include=health,info,prometheus",
                    "soar.app.starters[0]=soar-starter-web",
                    "soar.app.modules[0]=soar-module-system",
                    "soar.app.display-name=Soar Test App",
                    "soar.app.owner=framework-team"
            );

    @Test
    void registersWebSupportBeansWithoutComponentScan() {
        contextRunner.run((context) -> {
            assertThat(context).hasNotFailed();
            assertThat(context).hasSingleBean(CorsProperties.class);
            assertThat(context).hasSingleBean(SoarAppProperties.class);
            assertThat(context).hasSingleBean(SoarFederationProperties.class);
            assertThat(context).hasSingleBean(SoarFederationController.class);
            assertThat(context).hasSingleBean(SoarAppDescriptorFactory.class);
            assertThat(context).hasSingleBean(SoarAppConfigSnapshotFactory.class);
            assertThat(context).hasSingleBean(SoarCapabilityCatalogFactory.class);
            assertThat(context).hasSingleBean(CorsFilter.class);
            assertThat(context).hasSingleBean(WebSocketHandler.class);
            assertThat(context).hasBean("xssFilterRegistrationBean");
            SoarAppDescriptor descriptor = context.getBean(SoarAppDescriptorFactory.class).create();
            SoarAppConfigSnapshot snapshot = context.getBean(SoarAppConfigSnapshotFactory.class).create();
            assertThat(descriptor.getStarters()).containsExactly("soar-starter-web");
            assertThat(descriptor.getModules()).containsExactly("soar-module-system");
            assertThat(descriptor.getResolvedStarters())
                    .extracting(SoarStarterDescriptor::getId)
                    .contains("soar-starter-web", "soar-starter-auth");
            assertThat(descriptor.getResolvedModules())
                    .extracting(SoarModuleDescriptor::getId)
                    .containsExactly("soar-module-system");
            assertThat(snapshot.getDisplayName()).isEqualTo("Soar Test App");
            assertThat(snapshot.getOwner()).isEqualTo("framework-team");
            assertThat(snapshot.isConfigCenterEnabled()).isTrue();
            assertThat(snapshot.isServiceDiscoveryEnabled()).isFalse();
            assertThat(snapshot.getManagementEndpoints()).containsExactly("health", "info", "prometheus");
        });
    }

    @Test
    void canDisableFederationEndpoint() {
        contextRunner.withPropertyValues("soar.federation.enabled=false").run((context) -> {
            assertThat(context).hasSingleBean(SoarFederationProperties.class);
            assertThat(context).doesNotHaveBean(SoarFederationController.class);
        });
    }

    @Configuration(proxyBeanMethods = false)
    static class TestModuleConfiguration {

        @Bean
        SoarStarterDescriptor soarAuthStarterDescriptor() {
            return new SoarStarterDescriptor(
                    "soar-starter-auth",
                    "Auth Starter",
                    "Authentication support"
            );
        }

        @Bean
        SoarModuleDescriptor soarSystemModuleDescriptor() {
            return new SoarModuleDescriptor(
                    "soar-module-system",
                    "System Module",
                    "System domain capability",
                    "soar-impl-system"
            );
        }
    }
}
