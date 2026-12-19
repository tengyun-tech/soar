package com.soar.starter.web;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@ConfigurationProperties(prefix = "soar.federation")
public class SoarFederationProperties {

    private boolean enabled = true;
    private List<RemoteDefinition> remotes = new ArrayList<>();

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public List<RemoteDefinition> getRemotes() {
        return remotes;
    }

    public void setRemotes(List<RemoteDefinition> remotes) {
        this.remotes = remotes;
    }

    public static class RemoteDefinition {
        private String name;
        private Integer port;
        private String entry;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Integer getPort() {
            return port;
        }

        public void setPort(Integer port) {
            this.port = port;
        }

        public String getEntry() {
            return entry;
        }

        public void setEntry(String entry) {
            this.entry = entry;
        }
    }
}
