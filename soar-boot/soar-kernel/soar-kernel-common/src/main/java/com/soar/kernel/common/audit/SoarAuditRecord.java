package com.soar.kernel.common.audit;

public record SoarAuditRecord(
        String traceId,
        String method,
        String path,
        int status,
        long durationMs,
        String clientIp,
        String occurredAt
) {
}
