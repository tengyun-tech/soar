package com.soar.kernel.core.app;

import com.soar.kernel.common.app.SoarStarterDescriptor;

import java.util.Comparator;
import java.util.List;

public class SoarStarterCatalog {
    private final List<SoarStarterDescriptor> starters;

    public SoarStarterCatalog(List<SoarStarterDescriptor> starters) {
        this.starters = starters == null
                ? List.of()
                : starters.stream()
                        .sorted(Comparator.comparing(SoarStarterDescriptor::getId))
                        .toList();
    }

    public List<SoarStarterDescriptor> getStarters() {
        return starters;
    }
}
