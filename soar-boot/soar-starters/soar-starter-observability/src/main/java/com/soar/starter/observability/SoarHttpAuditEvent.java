package com.soar.starter.observability;

import com.soar.kernel.common.audit.SoarAuditRecord;

@Deprecated(forRemoval = false)
public record SoarHttpAuditEvent(
        String traceId,
        String method,
        String path,
        int status,
        long durationMs,
        String clientIp
) {
    public SoarAuditRecord toAuditRecord(String occurredAt) {
        return new SoarAuditRecord(traceId, method, path, status, durationMs, clientIp, occurredAt);
    }
}
