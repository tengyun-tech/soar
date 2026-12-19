package com.soar.kernel.core.app;

import com.soar.kernel.common.app.SoarModuleDescriptor;

import java.util.Comparator;
import java.util.List;

public class SoarModuleCatalog {
    private final List<SoarModuleDescriptor> modules;

    public SoarModuleCatalog(List<SoarModuleDescriptor> modules) {
        this.modules = modules == null
                ? List.of()
                : modules.stream()
                        .sorted(Comparator.comparing(SoarModuleDescriptor::getId))
                        .toList();
    }

    public List<SoarModuleDescriptor> getModules() {
        return modules;
    }
}
