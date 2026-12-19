package com.soar.starter.observability;

import com.soar.kernel.common.audit.SoarAuditRecord;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.UUID;

public class SoarTraceIdFilter extends OncePerRequestFilter {

    static final String TRACE_ID_MDC_KEY = "traceId";

    private final SoarObservabilityProperties properties;

    private final SoarHttpAuditRecorder auditRecorder;

    private final ObjectProvider<MeterRegistry> meterRegistryProvider;

    public SoarTraceIdFilter(
            SoarObservabilityProperties properties,
            SoarHttpAuditRecorder auditRecorder,
            ObjectProvider<MeterRegistry> meterRegistryProvider
    ) {
        this.properties = properties;
        this.auditRecorder = auditRecorder;
        this.meterRegistryProvider = meterRegistryProvider;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        long startTime = System.currentTimeMillis();
        String traceId = resolveTraceId(request);
        MDC.put(TRACE_ID_MDC_KEY, traceId);
        response.setHeader(properties.getResponseTraceIdHeader(), traceId);

        try {
            filterChain.doFilter(request, response);
        } finally {
            long durationMs = Math.max(0L, System.currentTimeMillis() - startTime);
            auditRecorder.record(new SoarAuditRecord(
                    traceId,
                    request.getMethod(),
                    request.getRequestURI(),
                    response.getStatus(),
                    durationMs,
                    resolveClientIp(request),
                    Instant.now().toString()
            ));
            incrementRequestCounter(request, response);
            MDC.remove(TRACE_ID_MDC_KEY);
        }
    }

    private String resolveTraceId(HttpServletRequest request) {
        String traceId = request.getHeader(properties.getTraceIdHeader());
        return StringUtils.hasText(traceId) ? traceId : UUID.randomUUID().toString();
    }

    private void incrementRequestCounter(HttpServletRequest request, HttpServletResponse response) {
        MeterRegistry meterRegistry = meterRegistryProvider.getIfAvailable();
        if (meterRegistry == null) {
            return;
        }

        Counter.builder(properties.getRequestMetricName())
                .tag("method", request.getMethod())
                .tag("status", Integer.toString(response.getStatus()))
                .register(meterRegistry)
                .increment();
    }

    private String resolveClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (StringUtils.hasText(forwarded)) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
