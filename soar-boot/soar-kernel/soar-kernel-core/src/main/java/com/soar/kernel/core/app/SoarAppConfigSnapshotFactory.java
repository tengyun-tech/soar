package com.soar.kernel.core.app;

import com.soar.core.config.ProjectConfig;
import com.soar.kernel.common.app.SoarAppConfigSnapshot;
import org.springframework.core.env.Environment;

import java.util.Arrays;
import java.util.List;

public class SoarAppConfigSnapshotFactory {
    private final Environment environment;
    private final SoarAppProperties properties;

    public SoarAppConfigSnapshotFactory(Environment environment, SoarAppProperties properties) {
        this.environment = environment;
        this.properties = properties;
    }

    public SoarAppConfigSnapshot create() {
        return new SoarAppConfigSnapshot(
                properties.getName(),
                properties.getDisplayName(),
                properties.getOwner(),
                ProjectConfig.getMode(),
                Arrays.asList(environment.getActiveProfiles()),
                environment.getProperty("spring.cloud.nacos.config.enabled", Boolean.class, false),
                environment.getProperty("spring.cloud.nacos.discovery.enabled", Boolean.class, false),
                parseCsv(environment.getProperty("management.endpoints.web.exposure.include", ""))
        );
    }

    private List<String> parseCsv(String csv) {
        if (csv == null || csv.isBlank()) {
            return List.of();
        }
        return Arrays.stream(csv.split(","))
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .toList();
    }
}
