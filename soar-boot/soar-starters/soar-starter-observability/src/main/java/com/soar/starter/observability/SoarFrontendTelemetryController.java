package com.soar.starter.observability;

import com.soar.kernel.common.api.SoarApiResponse;
import com.soar.kernel.common.telemetry.SoarFrontendTelemetryEvent;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.MDC;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/telemetry/events")
public class SoarFrontendTelemetryController {

    private final SoarFrontendTelemetryRecorder recorder;

    private final SoarObservabilityProperties properties;

    private final ObjectProvider<MeterRegistry> meterRegistryProvider;

    public SoarFrontendTelemetryController(
            SoarFrontendTelemetryRecorder recorder,
            SoarObservabilityProperties properties,
            ObjectProvider<MeterRegistry> meterRegistryProvider
    ) {
        this.recorder = recorder;
        this.properties = properties;
        this.meterRegistryProvider = meterRegistryProvider;
    }

    @PostMapping
    public SoarApiResponse<Map<String, Object>> ingest(
            @Valid @RequestBody SoarFrontendTelemetryEvent event,
            HttpServletRequest request
    ) {
        recorder.record(event);
        incrementTelemetryCounter(event);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("accepted", true);
        data.put("traceId", resolveTraceId(request));
        return SoarApiResponse.success(data);
    }

    private void incrementTelemetryCounter(SoarFrontendTelemetryEvent event) {
        MeterRegistry meterRegistry = meterRegistryProvider.getIfAvailable();
        if (meterRegistry == null) {
            return;
        }

        Counter.builder(properties.getFrontendTelemetryMetricName())
                .tag("kind", event.getKind())
                .tag("appName", event.getAppName())
                .register(meterRegistry)
                .increment();
    }

    private String resolveTraceId(HttpServletRequest request) {
        String traceId = MDC.get(SoarTraceIdFilter.TRACE_ID_MDC_KEY);
        if (traceId != null && !traceId.isBlank()) {
            return traceId;
        }
        return request.getHeader(properties.getTraceIdHeader());
    }
}
