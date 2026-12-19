package com.soar.kernel.common.app;

public class SoarModuleDescriptor {
    private final String id;
    private final String name;
    private final String description;
    private final String legacyModule;

    public SoarModuleDescriptor(String id, String name, String description, String legacyModule) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.legacyModule = legacyModule;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getLegacyModule() {
        return legacyModule;
    }
}
