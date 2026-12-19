package com.soar.starter.web;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class SoarFederationPropertiesTest {

    @Test
    void exposesDefaults() {
        SoarFederationProperties properties = new SoarFederationProperties();

        assertThat(properties.isEnabled()).isTrue();
        assertThat(properties.getRemotes()).isEmpty();
    }

    @Test
    void storesConfiguredRemoteDefinitions() {
        SoarFederationProperties.RemoteDefinition remote = new SoarFederationProperties.RemoteDefinition();
        remote.setName("reporting");
        remote.setPort(9090);
        remote.setEntry("/reporting");

        SoarFederationProperties properties = new SoarFederationProperties();
        properties.setEnabled(false);
        properties.setRemotes(List.of(remote));

        assertThat(properties.isEnabled()).isFalse();
        assertThat(properties.getRemotes())
                .singleElement()
                .satisfies(item -> {
                    assertThat(item.getName()).isEqualTo("reporting");
                    assertThat(item.getPort()).isEqualTo(9090);
                    assertThat(item.getEntry()).isEqualTo("/reporting");
                });
    }
}
