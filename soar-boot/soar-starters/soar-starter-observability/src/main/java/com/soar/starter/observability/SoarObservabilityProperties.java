package com.soar.starter.observability;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "soar.observability")
public class SoarObservabilityProperties {

    private String traceIdHeader = "X-Trace-Id";

    private String responseTraceIdHeader = "X-Trace-Id";

    private String requestMetricName = "soar.http.requests";

    private String frontendTelemetryMetricName = "soar.frontend.telemetry.events";

    private int filterOrder = Integer.MIN_VALUE + 100;

    private int auditBufferSize = 200;

    private int frontendTelemetryBufferSize = 200;
}
