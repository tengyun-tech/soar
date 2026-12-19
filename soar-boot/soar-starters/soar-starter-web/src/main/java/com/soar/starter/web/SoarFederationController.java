package com.soar.starter.web;

import com.soar.common.model.TypedResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/federation")
public class SoarFederationController {

    private final SoarFederationProperties federationProperties;

    public SoarFederationController(SoarFederationProperties federationProperties) {
        this.federationProperties = federationProperties;
    }

    @GetMapping("/remotes")
    public TypedResult<List<SoarFederationProperties.RemoteDefinition>> remotes(
            @RequestParam(required = false) String mode
    ) {
        return TypedResult.success(federationProperties.getRemotes());
    }
}
