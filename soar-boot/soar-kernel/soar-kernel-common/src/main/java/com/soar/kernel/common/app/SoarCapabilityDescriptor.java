package com.soar.kernel.common.app;

public class SoarCapabilityDescriptor {
    private final String kind;
    private final String id;
    private final String name;
    private final String description;
    private final String legacyModule;

    public SoarCapabilityDescriptor(String kind, String id, String name, String description, String legacyModule) {
        this.kind = kind;
        this.id = id;
        this.name = name;
        this.description = description;
        this.legacyModule = legacyModule;
    }

    public String getKind() {
        return kind;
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
