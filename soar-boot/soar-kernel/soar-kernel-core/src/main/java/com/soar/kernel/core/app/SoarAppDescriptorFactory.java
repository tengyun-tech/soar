package com.soar.kernel.core.app;

import com.soar.core.config.ProjectConfig;
import com.soar.kernel.common.app.SoarAppDescriptor;
import com.soar.kernel.common.app.SoarModuleDescriptor;
import com.soar.kernel.common.app.SoarStarterDescriptor;
import org.springframework.core.env.Environment;

import java.util.Arrays;
import java.util.List;

public class SoarAppDescriptorFactory {
    private final Environment environment;
    private final SoarAppProperties properties;
    private final SoarStarterCatalog starterCatalog;
    private final SoarModuleCatalog moduleCatalog;

    public SoarAppDescriptorFactory(
            Environment environment,
            SoarAppProperties properties,
            List<SoarStarterDescriptor> starterDescriptors,
            List<SoarModuleDescriptor> moduleDescriptors
    ) {
        this.environment = environment;
        this.properties = properties;
        this.starterCatalog = new SoarStarterCatalog(starterDescriptors);
        this.moduleCatalog = new SoarModuleCatalog(moduleDescriptors);
    }

    public SoarAppDescriptor create() {
        return new SoarAppDescriptor(
                properties.getName(),
                properties.getStatus(),
                Arrays.asList(environment.getActiveProfiles()),
                ProjectConfig.getMode(),
                properties.getStarters(),
                properties.getModules(),
                starterCatalog.getStarters(),
                moduleCatalog.getModules()
        );
    }
}
