package com.soar.starter.web;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class SoarFederationControllerTest {

    @Test
    void returnsConfiguredRemotesRegardlessOfModeParameter() {
        SoarFederationProperties.RemoteDefinition remote = new SoarFederationProperties.RemoteDefinition();
        remote.setName("system");
        remote.setPort(8080);
        remote.setEntry("http://localhost:8080");

        SoarFederationProperties properties = new SoarFederationProperties();
        properties.setRemotes(List.of(remote));

        SoarFederationController controller = new SoarFederationController(properties);

        assertThat(controller.remotes("prod").getCode()).isZero();
        assertThat(controller.remotes("prod").getData())
                .singleElement()
                .satisfies(item -> {
                    assertThat(item.getName()).isEqualTo("system");
                    assertThat(item.getPort()).isEqualTo(8080);
                    assertThat(item.getEntry()).isEqualTo("http://localhost:8080");
                });
    }
}
