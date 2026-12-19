package com.soar.kernel.common.app;

import java.util.Collections;
import java.util.List;

public class SoarAppConfigSnapshot {
    private final String app;
    private final String displayName;
    private final String owner;
    private final String projectMode;
    private final List<String> activeProfiles;
    private final boolean configCenterEnabled;
    private final boolean serviceDiscoveryEnabled;
    private final List<String> managementEndpoints;

    public SoarAppConfigSnapshot(
            String app,
            String displayName,
            String owner,
            String projectMode,
            List<String> activeProfiles,
            boolean configCenterEnabled,
            boolean serviceDiscoveryEnabled,
            List<String> managementEndpoints
    ) {
        this.app = app;
        this.displayName = displayName;
        this.owner = owner;
        this.projectMode = projectMode;
        this.activeProfiles = activeProfiles == null ? List.of() : List.copyOf(activeProfiles);
        this.configCenterEnabled = configCenterEnabled;
        this.serviceDiscoveryEnabled = serviceDiscoveryEnabled;
        this.managementEndpoints = managementEndpoints == null ? List.of() : List.copyOf(managementEndpoints);
    }

    public String getApp() {
        return app;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getOwner() {
        return owner;
    }

    public String getProjectMode() {
        return projectMode;
    }

    public List<String> getActiveProfiles() {
        return Collections.unmodifiableList(activeProfiles);
    }

    public boolean isConfigCenterEnabled() {
        return configCenterEnabled;
    }

    public boolean isServiceDiscoveryEnabled() {
        return serviceDiscoveryEnabled;
    }

    public List<String> getManagementEndpoints() {
        return Collections.unmodifiableList(managementEndpoints);
    }
}
