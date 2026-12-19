package com.soar.starter.web;

import com.soar.kernel.core.app.SoarAppDescriptorFactory;
import com.soar.kernel.core.app.SoarAppConfigSnapshotFactory;
import com.soar.kernel.core.app.SoarAppProperties;
import com.soar.kernel.core.app.SoarCapabilityCatalogFactory;
import com.soar.kernel.common.app.SoarModuleDescriptor;
import com.soar.kernel.common.app.SoarStarterDescriptor;
import com.soar.socket.WebSocketHandler;
import com.soar.socket.autoconfigure.WebSocketConfig;
import com.soar.web.configuration.CorsFilterConfiguration;
import com.soar.web.configuration.CorsProperties;
import com.soar.web.configuration.WebAppConfigurer;
import com.soar.web.configuration.XssFilterConfiguration;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.core.env.Environment;

@AutoConfiguration
@EnableConfigurationProperties({SoarAppProperties.class, SoarFederationProperties.class})
@Import({
        CorsProperties.class,
        CorsFilterConfiguration.class,
        WebSocketHandler.class,
        WebAppConfigurer.class,
        WebSocketConfig.class,
        XssFilterConfiguration.class
})
public class SoarWebAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = "soar.federation", name = "enabled", havingValue = "true", matchIfMissing = true)
    public SoarFederationController soarFederationController(SoarFederationProperties federationProperties) {
        return new SoarFederationController(federationProperties);
    }

    @Bean
    @ConditionalOnMissingBean
    public SoarAppDescriptorFactory soarAppDescriptorFactory(
            Environment environment,
            SoarAppProperties properties,
            ObjectProvider<SoarStarterDescriptor> starterDescriptors,
            ObjectProvider<SoarModuleDescriptor> moduleDescriptors
    ) {
        return new SoarAppDescriptorFactory(
                environment,
                properties,
                starterDescriptors.orderedStream().toList(),
                moduleDescriptors.orderedStream().toList()
        );
    }

    @Bean
    @ConditionalOnMissingBean
    public SoarAppConfigSnapshotFactory soarAppConfigSnapshotFactory(
            Environment environment,
            SoarAppProperties properties
    ) {
        return new SoarAppConfigSnapshotFactory(environment, properties);
    }

    @Bean
    @ConditionalOnMissingBean
    public SoarCapabilityCatalogFactory soarCapabilityCatalogFactory(
            ObjectProvider<SoarStarterDescriptor> starterDescriptors,
            ObjectProvider<SoarModuleDescriptor> moduleDescriptors
    ) {
        return new SoarCapabilityCatalogFactory(
                starterDescriptors.orderedStream().toList(),
                moduleDescriptors.orderedStream().toList()
        );
    }

    @Bean
    @ConditionalOnMissingBean(name = "soarWebStarterDescriptor")
    public SoarStarterDescriptor soarWebStarterDescriptor() {
        return new SoarStarterDescriptor(
                "soar-starter-web",
                "Web Starter",
                "Web MVC, CORS, websocket and request hardening support"
        );
    }
}
