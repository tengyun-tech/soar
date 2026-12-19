package com.soar.starter.observability;

import com.soar.kernel.common.audit.SoarAuditRecord;

public interface SoarHttpAuditRecorder {

    void record(SoarAuditRecord event);
}
