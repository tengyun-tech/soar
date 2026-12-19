package com.soar.kernel.core.app;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.ArrayList;
import java.util.List;

@Validated
@ConfigurationProperties(prefix = "soar.app")
public class SoarAppProperties {
    @NotBlank
    @Pattern(regexp = "^[a-z0-9-]+$", message = "soar.app.name must use lowercase letters, numbers and hyphen")
    private String name = "soar-app";

    @NotBlank
    private String displayName = "Soar App";

    @NotBlank
    private String owner = "framework";

    private String status = "ok";
    private final List<String> starters = new ArrayList<>();
    private final List<String> modules = new ArrayList<>();

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getOwner() {
        return owner;
    }

    public void setOwner(String owner) {
        this.owner = owner;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<String> getStarters() {
        return starters;
    }

    public List<String> getModules() {
        return modules;
    }
}
