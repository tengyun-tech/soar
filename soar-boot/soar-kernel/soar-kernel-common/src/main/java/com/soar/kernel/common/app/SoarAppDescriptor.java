package com.soar.kernel.common.app;

import java.util.Collections;
import java.util.List;

public class SoarAppDescriptor {
    private final String app;
    private final String status;
    private final List<String> activeProfiles;
    private final String projectMode;
    private final List<String> starters;
    private final List<String> modules;
    private final List<SoarStarterDescriptor> resolvedStarters;
    private final List<SoarModuleDescriptor> resolvedModules;

    public SoarAppDescriptor(
            String app,
            String status,
            List<String> activeProfiles,
            String projectMode,
            List<String> starters,
            List<String> modules,
            List<SoarStarterDescriptor> resolvedStarters,
            List<SoarModuleDescriptor> resolvedModules
    ) {
        this.app = app;
        this.status = status;
        this.activeProfiles = activeProfiles == null ? List.of() : List.copyOf(activeProfiles);
        this.projectMode = projectMode;
        this.starters = starters == null ? List.of() : List.copyOf(starters);
        this.modules = modules == null ? List.of() : List.copyOf(modules);
        this.resolvedStarters = resolvedStarters == null ? List.of() : List.copyOf(resolvedStarters);
        this.resolvedModules = resolvedModules == null ? List.of() : List.copyOf(resolvedModules);
    }

    public String getApp() {
        return app;
    }

    public String getStatus() {
        return status;
    }

    public List<String> getActiveProfiles() {
        return Collections.unmodifiableList(activeProfiles);
    }

    public String getProjectMode() {
        return projectMode;
    }

    public List<String> getStarters() {
        return Collections.unmodifiableList(starters);
    }

    public List<String> getModules() {
        return Collections.unmodifiableList(modules);
    }

    public List<SoarStarterDescriptor> getResolvedStarters() {
        return Collections.unmodifiableList(resolvedStarters);
    }

    public List<SoarModuleDescriptor> getResolvedModules() {
        return Collections.unmodifiableList(resolvedModules);
    }
}
