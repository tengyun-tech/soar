package com.soar.framework.example.web;

import com.soar.kernel.common.api.SoarApiResponse;
import com.soar.kernel.common.api.SoarFrameworkEndpoint;
import com.soar.kernel.common.api.SoarPageQuery;
import com.soar.kernel.common.api.SoarPageResult;
import com.soar.kernel.common.audit.SoarAuditQuery;
import com.soar.kernel.common.audit.SoarAuditRecord;
import com.soar.kernel.common.app.SoarAppDescriptor;
import com.soar.kernel.common.app.SoarAppConfigSnapshot;
import com.soar.kernel.common.app.SoarCapabilityDescriptor;
import com.soar.kernel.common.telemetry.SoarFrontendTelemetryEvent;
import com.soar.kernel.common.telemetry.SoarFrontendTelemetryQuery;
import com.soar.kernel.core.app.SoarAppConfigSnapshotFactory;
import com.soar.kernel.core.app.SoarAppDescriptorFactory;
import com.soar.kernel.core.app.SoarCapabilityCatalogFactory;
import com.soar.starter.observability.SoarAuditCatalogFactory;
import com.soar.starter.observability.SoarFrontendTelemetryCatalogFactory;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@SoarFrameworkEndpoint
@RequestMapping("/framework/example")
public class SoarExampleAppController {

    private final SoarAppDescriptorFactory descriptorFactory;
    private final SoarAppConfigSnapshotFactory configSnapshotFactory;
    private final SoarCapabilityCatalogFactory capabilityCatalogFactory;
    private final SoarAuditCatalogFactory auditCatalogFactory;
    private final SoarFrontendTelemetryCatalogFactory frontendTelemetryCatalogFactory;

    public SoarExampleAppController(
            SoarAppDescriptorFactory descriptorFactory,
            SoarAppConfigSnapshotFactory configSnapshotFactory,
            SoarCapabilityCatalogFactory capabilityCatalogFactory,
            SoarAuditCatalogFactory auditCatalogFactory,
            SoarFrontendTelemetryCatalogFactory frontendTelemetryCatalogFactory
    ) {
        this.descriptorFactory = descriptorFactory;
        this.configSnapshotFactory = configSnapshotFactory;
        this.capabilityCatalogFactory = capabilityCatalogFactory;
        this.auditCatalogFactory = auditCatalogFactory;
        this.frontendTelemetryCatalogFactory = frontendTelemetryCatalogFactory;
    }

    @GetMapping("/health")
    public SoarApiResponse<SoarAppDescriptor> health() {
        return SoarApiResponse.success(descriptorFactory.create());
    }

    @GetMapping("/config")
    public SoarApiResponse<SoarAppConfigSnapshot> config() {
        return SoarApiResponse.success(configSnapshotFactory.create());
    }

    @GetMapping("/capabilities")
    public SoarApiResponse<SoarPageResult<SoarCapabilityDescriptor>> capabilities(
            @Valid SoarPageQuery query,
            @RequestParam(defaultValue = "all") String type
    ) {
        return SoarApiResponse.success(capabilityCatalogFactory.page(query, type));
    }

    @GetMapping("/audits")
    public SoarApiResponse<SoarPageResult<SoarAuditRecord>> audits(@Valid SoarAuditQuery query) {
        return SoarApiResponse.success(auditCatalogFactory.page(query));
    }

    @GetMapping("/telemetry")
    public SoarApiResponse<SoarPageResult<SoarFrontendTelemetryEvent>> telemetry(
            @Valid SoarFrontendTelemetryQuery query
    ) {
        return SoarApiResponse.success(frontendTelemetryCatalogFactory.page(query));
    }
}
